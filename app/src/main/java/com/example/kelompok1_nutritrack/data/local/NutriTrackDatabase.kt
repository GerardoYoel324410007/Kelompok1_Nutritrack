package com.example.kelompok1_nutritrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FoodRecordEntity::class], version = 3, exportSchema = false)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun foodRecordDao(): FoodRecordDao

    companion object {
        @Volatile
        private var INSTANCE: NutriTrackDatabase? = null

        fun getDatabase(context: Context): NutriTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NutriTrackDatabase::class.java,
                    "nutritrack_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * Mengambil instance FoodRecordDao yang terjamin aktif di SQLite lokal perangkat.
         * Menggunakan Room jika codegen tersedia, atau SqliteFoodRecordDao (SQLiteOpenHelper)
         * sehingga 100% persisten di disk tanpa bergantung pada koneksi internet maupun KSP.
         */
        fun getActiveDao(context: Context): FoodRecordDao {
            return try {
                getDatabase(context).foodRecordDao()
            } catch (_: Throwable) {
                SqliteFoodRecordDao.getInstance(context)
            }
        }
    }
}
