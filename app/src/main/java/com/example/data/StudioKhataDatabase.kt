package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CustomerEntity::class, PaymentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StudioKhataDatabase : RoomDatabase() {
    abstract fun khataDao(): StudioKhataDao

    companion object {
        @Volatile
        private var INSTANCE: StudioKhataDatabase? = null

        fun getInstance(context: Context): StudioKhataDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioKhataDatabase::class.java,
                    "studio_khata_book.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
