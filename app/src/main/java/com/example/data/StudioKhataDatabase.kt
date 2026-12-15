package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CustomerEntity::class, PaymentEntity::class, AdvanceTransactionEntity::class],
    version = 5,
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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `advance_transactions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerKey` TEXT NOT NULL,
                        `customerDisplayName` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `type` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `linkedCustomerId` INTEGER,
                        `linkedSerialNo` INTEGER,
                        `transactionDateMillis` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_advance_transactions_customerKey` ON `advance_transactions` (`customerKey`)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN isDelivered INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN deliveredAtMillis INTEGER")
                db.execSQL("ALTER TABLE customers ADD COLUMN deliveryMedium TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN mixingCompletedAtMillis INTEGER")
            }
        }

        fun getInstance(context: Context): StudioKhataDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioKhataDatabase::class.java,
                    "studio_khata_book.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
