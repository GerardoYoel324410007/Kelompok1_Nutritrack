package com.example.kelompok1_nutritrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodRecordDao {
    @Query("SELECT * FROM food_records WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllRecordsByUser(userId: String): Flow<List<FoodRecordEntity>>

    @Query("SELECT * FROM food_records WHERE userId = :userId AND date = :date ORDER BY createdAt DESC")
    fun getRecordsByDate(userId: String, date: String): Flow<List<FoodRecordEntity>>

    @Query("SELECT * FROM food_records WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getRecordById(id: Long, userId: String): FoodRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FoodRecordEntity): Long

    @Update
    suspend fun updateRecord(record: FoodRecordEntity)

    @Delete
    suspend fun deleteRecord(record: FoodRecordEntity)

    @Query("DELETE FROM food_records WHERE id = :id AND userId = :userId")
    suspend fun deleteRecordById(id: Long, userId: String)
}
