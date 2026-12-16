package com.example.kelompok1_nutritrack.data.repository

import android.util.Log
import com.example.kelompok1_nutritrack.data.local.FoodRecordDao
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.example.kelompok1_nutritrack.data.local.SqliteFoodRecordDao
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

/**
 * Repository Hybrid Offline-First:
 * 1. SQLite Lokal (FoodRecordDao / SqliteFoodRecordDao) menjadi Single Source of Truth
 *    sehingga aplikasi 100% berjalan tanpa internet dan data tetap tersimpan permanen.
 * 2. Firebase Cloud Firestore bertugas menyinkronkan data ke cloud secara real-time
 *    ketika perangkat online / pengguna masuk dengan akun Google.
 */
class FoodRepository(private val localDao: FoodRecordDao) {

    companion object {
        private const val TAG = "FoodRepository"
    }

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentlyDeletedIds = ConcurrentHashMap.newKeySet<Long>()
    private val activeListeners = ConcurrentHashMap<String, ListenerRegistration>()

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance().apply {
                try {
                    firestoreSettings = FirebaseFirestoreSettings.Builder()
                        .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                        .build()
                } catch (_: IllegalStateException) {
                    // Settings sudah pernah diinisialisasi
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Firestore tidak tersedia, berjalan penuh pada SQLite lokal", e)
            null
        }
    }

    private fun userRecordsCollection(db: FirebaseFirestore, userId: String) =
        db.collection("users").document(userId).collection("food_records")

    /** Memastikan listener sinkronisasi Cloud -> SQLite aktif untuk userId terkait. */
    private fun ensureCloudSyncListener(userId: String) {
        val db = firestore ?: return
        if (activeListeners.containsKey(userId)) return

        val registration = userRecordsCollection(db, userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Sinkronisasi Firestore tertunda (mode offline aktif) untuk user=$userId: ${error.message}")
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents ?: return@addSnapshotListener
                val cloudRecords = docs.mapNotNull { doc ->
                    try {
                        val id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: return@mapNotNull null
                        if (id in recentlyDeletedIds) return@mapNotNull null
                        FoodRecordEntity(
                            id = id,
                            userId = doc.getString("userId") ?: userId,
                            date = doc.getString("date") ?: "",
                            mealTime = doc.getString("mealTime") ?: "SARAPAN",
                            foodName = doc.getString("foodName") ?: "",
                            foodGroup = doc.getString("foodGroup") ?: "KARBOHIDRAT",
                            portion = doc.getDouble("portion") ?: 1.0,
                            portionUnit = doc.getString("portionUnit") ?: "PORSI",
                            notes = doc.getString("notes") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Gagal membaca dokumen cloud ${doc.id}", e)
                        null
                    }
                }

                if (cloudRecords.isNotEmpty()) {
                    syncScope.launch {
                        val sqliteDao = localDao as? SqliteFoodRecordDao
                        if (sqliteDao != null) {
                            sqliteDao.upsertFromCloud(cloudRecords)
                        } else {
                            cloudRecords.forEach { localDao.insertRecord(it) }
                        }
                    }
                }
            }
        activeListeners[userId] = registration
    }

    fun getAllRecordsByUser(userId: String): Flow<List<FoodRecordEntity>> =
        localDao.getAllRecordsByUser(userId).onStart {
            ensureCloudSyncListener(userId)
        }

    fun getRecordsByDate(userId: String, date: String): Flow<List<FoodRecordEntity>> =
        localDao.getRecordsByDate(userId, date).onStart {
            ensureCloudSyncListener(userId)
        }

    suspend fun getRecordById(id: Long, userId: String): FoodRecordEntity? {
        // 1. Baca langsung dari SQLite lokal terlebih dahulu (instan & offline)
        localDao.getRecordById(id, userId)?.let { return it }

        // 2. Fallback ke Firestore jika belum tersinkron ke lokal
        val db = firestore ?: return null
        return suspendCancellableCoroutine { cont ->
            userRecordsCollection(db, userId)
                .document(id.toString())
                .get()
                .addOnSuccessListener { doc ->
                    val entity = if (doc.exists()) {
                        FoodRecordEntity(
                            id = doc.getLong("id") ?: id,
                            userId = doc.getString("userId") ?: userId,
                            date = doc.getString("date") ?: "",
                            mealTime = doc.getString("mealTime") ?: "SARAPAN",
                            foodName = doc.getString("foodName") ?: "",
                            foodGroup = doc.getString("foodGroup") ?: "KARBOHIDRAT",
                            portion = doc.getDouble("portion") ?: 1.0,
                            portionUnit = doc.getString("portionUnit") ?: "PORSI",
                            notes = doc.getString("notes") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    } else null
                    if (cont.isActive) cont.resume(entity)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }
    }

    suspend fun insertRecord(record: FoodRecordEntity): Long {
        val newId = if (record.id > 0L) record.id else System.currentTimeMillis()
        recentlyDeletedIds.remove(newId)
        val entity = record.copy(id = newId)

        // 1. Simpan permanen ke SQLite lokal terlebih dahulu
        val savedId = localDao.insertRecord(entity)

        // 2. Sinkronkan ke Firebase Cloud Firestore di background
        pushToCloud(entity.copy(id = savedId))
        return savedId
    }

    suspend fun updateRecord(record: FoodRecordEntity) {
        // 1. Perbarui SQLite lokal terlebih dahulu
        localDao.updateRecord(record)

        // 2. Sinkronkan pembaruan ke Firebase Cloud Firestore
        pushToCloud(record)
    }

    suspend fun deleteRecord(record: FoodRecordEntity) {
        deleteRecordById(record.id, record.userId)
    }

    suspend fun deleteRecordById(id: Long, userId: String) {
        recentlyDeletedIds.add(id)

        // 1. Hapus dari SQLite lokal terlebih dahulu
        localDao.deleteRecordById(id, userId)

        // 2. Hapus dari Firebase Cloud Firestore di background
        firestore?.let { db ->
            userRecordsCollection(db, userId)
                .document(id.toString())
                .delete()
                .addOnFailureListener { e ->
                    Log.w(TAG, "Hapus cloud tertunda untuk id=$id: ${e.message}")
                }
        }
    }

    private fun pushToCloud(entity: FoodRecordEntity) {
        val db = firestore ?: return
        val payload = hashMapOf(
            "id" to entity.id,
            "userId" to entity.userId,
            "date" to entity.date,
            "mealTime" to entity.mealTime,
            "foodName" to entity.foodName,
            "foodGroup" to entity.foodGroup,
            "portion" to entity.portion,
            "portionUnit" to entity.portionUnit,
            "notes" to entity.notes,
            "createdAt" to entity.createdAt
        )
        userRecordsCollection(db, entity.userId)
            .document(entity.id.toString())
            .set(payload)
            .addOnFailureListener { e ->
                Log.w(TAG, "Simpan cloud tertunda untuk id=${entity.id}: ${e.message}")
            }
    }
}
