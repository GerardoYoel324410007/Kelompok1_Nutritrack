package com.example.kelompok1_nutritrack.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementasi konkret FoodRecordDao di atas Android SQLiteOpenHelper murni.
 * Menjamin seluruh operasi CRUD tersimpan permanen di file SQLite perangkat (nutritrack_local.db)
 * secara 100% offline dan memancarkan pembaruan reaktif melalui Flow.
 */
class SqliteFoodRecordDao private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION),
    FoodRecordDao {

    companion object {
        private const val DB_NAME = "nutritrack_local.db"
        private const val DB_VERSION = 1
        private const val TABLE_NAME = "food_records"

        @Volatile
        private var INSTANCE: SqliteFoodRecordDao? = null

        fun getInstance(context: Context): SqliteFoodRecordDao {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SqliteFoodRecordDao(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val changeTrigger = MutableStateFlow(0L)

    private fun notifyChanged() {
        changeTrigger.value = System.nanoTime()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                userId TEXT NOT NULL,
                date TEXT NOT NULL,
                mealTime TEXT NOT NULL,
                foodName TEXT NOT NULL,
                foodGroup TEXT NOT NULL,
                portion REAL NOT NULL,
                portionUnit TEXT NOT NULL DEFAULT 'PORSI',
                notes TEXT NOT NULL DEFAULT '',
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_food_user_date ON $TABLE_NAME(userId, date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    override fun getAllRecordsByUser(userId: String): Flow<List<FoodRecordEntity>> =
        changeTrigger
            .map { queryRecords("userId = ?", arrayOf(userId)) }
            .flowOn(Dispatchers.IO)

    override fun getRecordsByDate(userId: String, date: String): Flow<List<FoodRecordEntity>> =
        changeTrigger
            .map { queryRecords("userId = ? AND date = ?", arrayOf(userId, date)) }
            .flowOn(Dispatchers.IO)

    override suspend fun getRecordById(id: Long, userId: String): FoodRecordEntity? =
        withContext(Dispatchers.IO) {
            queryRecords("id = ? AND userId = ?", arrayOf(id.toString(), userId)).firstOrNull()
        }

    override suspend fun insertRecord(record: FoodRecordEntity): Long =
        withContext(Dispatchers.IO) {
            val values = record.toContentValues(includeId = record.id > 0L)
            val rowId = writableDatabase.insertWithOnConflict(
                TABLE_NAME,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            val finalId = if (record.id > 0L) record.id else rowId
            notifyChanged()
            finalId
        }

    override suspend fun updateRecord(record: FoodRecordEntity) =
        withContext(Dispatchers.IO) {
            val values = record.toContentValues(includeId = true)
            writableDatabase.update(
                TABLE_NAME,
                values,
                "id = ? AND userId = ?",
                arrayOf(record.id.toString(), record.userId)
            )
            notifyChanged()
        }

    override suspend fun deleteRecord(record: FoodRecordEntity) {
        deleteRecordById(record.id, record.userId)
    }

    override suspend fun deleteRecordById(id: Long, userId: String) =
        withContext(Dispatchers.IO) {
            writableDatabase.delete(
                TABLE_NAME,
                "id = ? AND userId = ?",
                arrayOf(id.toString(), userId)
            )
            notifyChanged()
        }

    /** Menyinkronkan daftar dokumen dari Firebase Cloud Firestore ke SQLite lokal secara atomik. */
    fun upsertFromCloud(cloudRecords: List<FoodRecordEntity>) {
        if (cloudRecords.isEmpty()) return
        val db = writableDatabase
        var changed = false
        db.beginTransaction()
        try {
            cloudRecords.forEach { entity ->
                if (entity.id > 0L) {
                    db.insertWithOnConflict(
                        TABLE_NAME,
                        null,
                        entity.toContentValues(includeId = true),
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                    changed = true
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        if (changed) notifyChanged()
    }

    private fun queryRecords(selection: String, selectionArgs: Array<String>): List<FoodRecordEntity> {
        val result = mutableListOf<FoodRecordEntity>()
        val cursor: Cursor = readableDatabase.query(
            TABLE_NAME,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "createdAt DESC"
        )
        cursor.use { c ->
            val idxId = c.getColumnIndexOrThrow("id")
            val idxUser = c.getColumnIndexOrThrow("userId")
            val idxDate = c.getColumnIndexOrThrow("date")
            val idxMeal = c.getColumnIndexOrThrow("mealTime")
            val idxName = c.getColumnIndexOrThrow("foodName")
            val idxGroup = c.getColumnIndexOrThrow("foodGroup")
            val idxPortion = c.getColumnIndexOrThrow("portion")
            val idxUnit = c.getColumnIndexOrThrow("portionUnit")
            val idxNotes = c.getColumnIndexOrThrow("notes")
            val idxCreated = c.getColumnIndexOrThrow("createdAt")

            while (c.moveToNext()) {
                result.add(
                    FoodRecordEntity(
                        id = c.getLong(idxId),
                        userId = c.getString(idxUser),
                        date = c.getString(idxDate),
                        mealTime = c.getString(idxMeal),
                        foodName = c.getString(idxName),
                        foodGroup = c.getString(idxGroup),
                        portion = c.getDouble(idxPortion),
                        portionUnit = c.getString(idxUnit),
                        notes = c.getString(idxNotes),
                        createdAt = c.getLong(idxCreated)
                    )
                )
            }
        }
        return result
    }

    private fun FoodRecordEntity.toContentValues(includeId: Boolean): ContentValues =
        ContentValues().apply {
            if (includeId && id > 0L) put("id", id)
            put("userId", userId)
            put("date", date)
            put("mealTime", mealTime)
            put("foodName", foodName)
            put("foodGroup", foodGroup)
            put("portion", portion)
            put("portionUnit", portionUnit)
            put("notes", notes)
            put("createdAt", createdAt)
        }
}
