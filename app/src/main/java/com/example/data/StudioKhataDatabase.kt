package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CustomerEntity::class, PaymentEntity::class],
    version = 2,
    exportSchema = false
)
abstract class StudioKhataDatabase : RoomDatabase() {
    abstract fun khataDao(): StudioKhataDao

    companion object {
        @Volatile
        private var INSTANCE: StudioKhataDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN serialNo INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN address TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE customers ADD COLUMN isMixingComplete INTEGER NOT NULL DEFAULT 0")
                // Assign clean sequential serial numbers to any pre-existing v1 rows
                db.execSQL(
                    """
                    UPDATE customers
                    SET serialNo = (
                        SELECT COUNT(*)
                        FROM customers AS c2
                        WHERE c2.id <= customers.id
                    )
                    WHERE serialNo = 0
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): StudioKhataDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioKhataDatabase::class.java,
                    "studio_khata_book.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
