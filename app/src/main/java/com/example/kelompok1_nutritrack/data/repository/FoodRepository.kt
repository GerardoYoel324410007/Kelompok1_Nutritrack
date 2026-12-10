package com.example.kelompok1_nutritrack.data.repository

import android.util.Log
import com.example.kelompok1_nutritrack.data.local.FoodRecordEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class FoodRepository {

    companion object {
        private const val TAG = "FoodRepository"
    }

    private val inMemoryRecords = MutableStateFlow<List<FoodRecordEntity>>(emptyList())

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance().apply {
                try {
                    firestoreSettings = FirebaseFirestoreSettings.Builder()
                        .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                        .build()
                } catch (_: IllegalStateException) {
                    // Settings sudah dikonfigurasi sebelumnya
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Firestore tidak tersedia, menggunakan fallback lokal", e)
            null
        }
    }

    private fun userRecordsCollection(db: FirebaseFirestore, userId: String) =
        db.collection("users").document(userId).collection("food_records")

    fun getAllRecordsByUser(userId: String): Flow<List<FoodRecordEntity>> {
        val db = firestore
        if (db != null) {
            return callbackFlow {
                val listener = userRecordsCollection(db, userId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e(TAG, "Gagal membaca data Firestore untuk user=$userId", error)
                            return@addSnapshotListener
                        }
                        val records = snapshot?.documents?.mapNotNull { doc ->
                            try {
                                val id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: return@mapNotNull null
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
                                Log.e(TAG, "Gagal parse dokumen ${doc.id}", e)
                                null
                            }
                        } ?: emptyList()

                        inMemoryRecords.value = records
                        trySend(records)
                    }
                awaitClose { listener.remove() }
            }
        }

        return inMemoryRecords.map { list -> list.filter { it.userId == userId } }
    }

    fun getRecordsByDate(userId: String, date: String): Flow<List<FoodRecordEntity>> =
        getAllRecordsByUser(userId).map { list -> list.filter { it.date == date } }

    suspend fun getRecordById(id: Long, userId: String): FoodRecordEntity? {
        inMemoryRecords.value.find { it.id == id && it.userId == userId }?.let { return it }

        val db = firestore
        if (db != null) {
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
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Gagal mengambil dokumen $id", e)
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }

        return null
    }

    suspend fun insertRecord(record: FoodRecordEntity): Long {
        val newId = if (record.id > 0L) record.id else System.currentTimeMillis()
        val entity = record.copy(id = newId)

        val db = firestore
        if (db != null) {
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
                    Log.e(TAG, "Gagal menyimpan catatan ke Firestore", e)
                }
            return newId
        }

        inMemoryRecords.value = listOf(entity) + inMemoryRecords.value
        return newId
    }

    suspend fun updateRecord(record: FoodRecordEntity) {
        val db = firestore
        if (db != null) {
            val payload = hashMapOf(
                "id" to record.id,
                "userId" to record.userId,
                "date" to record.date,
                "mealTime" to record.mealTime,
                "foodName" to record.foodName,
                "foodGroup" to record.foodGroup,
                "portion" to record.portion,
                "portionUnit" to record.portionUnit,
                "notes" to record.notes,
                "createdAt" to record.createdAt
            )
            userRecordsCollection(db, record.userId)
                .document(record.id.toString())
                .set(payload)
                .addOnFailureListener { e ->
                    Log.e(TAG, "Gagal memperbarui catatan di Firestore", e)
                }
            return
        }

        inMemoryRecords.value = inMemoryRecords.value.map { if (it.id == record.id) record else it }
    }

    suspend fun deleteRecord(record: FoodRecordEntity) {
        deleteRecordById(record.id, record.userId)
    }

    suspend fun deleteRecordById(id: Long, userId: String) {
        val db = firestore
        if (db != null) {
            userRecordsCollection(db, userId)
                .document(id.toString())
                .delete()
                .addOnFailureListener { e ->
                    Log.e(TAG, "Gagal menghapus catatan $id di Firestore", e)
                }
            return
        }

        inMemoryRecords.value = inMemoryRecords.value.filterNot { it.id == id && it.userId == userId }
    }
}
