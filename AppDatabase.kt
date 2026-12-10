package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ClientEntity::class,
        PaymentRecordEntity::class,
        BodyMeasurementEntity::class,
        WhatsAppReminderEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cobranzasDao(): CobranzasDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_measurements` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clientId` INTEGER NOT NULL,
                        `date` INTEGER NOT NULL,
                        `weight` REAL,
                        `shoulders` REAL,
                        `chest` REAL,
                        `abdomen` REAL,
                        `waist` REAL,
                        `arm` REAL,
                        `glutes` REAL,
                        `thigh` REAL,
                        `calf` REAL,
                        `leg` REAL,
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`clientId`) REFERENCES `clients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_body_measurements_clientId` ON `body_measurements` (`clientId`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_measurements_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clientId` INTEGER NOT NULL,
                        `date` INTEGER NOT NULL,
                        `weight` REAL,
                        `shoulders` REAL,
                        `chest` REAL,
                        `abdomen` REAL,
                        `waist` REAL,
                        `arm` REAL,
                        `glutes` REAL,
                        `thigh` REAL,
                        `calf` REAL,
                        `leg` REAL,
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`clientId`) REFERENCES `clients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                try {
                    db.execSQL(
                        """
                        INSERT INTO `body_measurements_new` 
                        (`id`, `clientId`, `date`, `weight`, `shoulders`, `chest`, `abdomen`, `waist`, `arm`, `glutes`, `thigh`, `calf`, `leg`, `notes`)
                        SELECT 
                            `id`, `clientId`, `date`, `weight`, `shoulders`, `chest`, `abdomen`, `waist`,
                            COALESCE(`rightArm`, `leftArm`, NULL),
                            `glutes`,
                            COALESCE(`rightThigh`, `leftThigh`, NULL),
                            COALESCE(`rightCalf`, `leftCalf`, NULL),
                            NULL,
                            `notes`
                        FROM `body_measurements`
                        """.trimIndent()
                    )
                    db.execSQL("DROP TABLE `body_measurements`")
                } catch (ignored: Exception) {
                    // In case columns were already matching or table was empty
                }
                db.execSQL("ALTER TABLE `body_measurements_new` RENAME TO `body_measurements`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_body_measurements_clientId` ON `body_measurements` (`clientId`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_measurements_v5` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clientId` INTEGER NOT NULL,
                        `date` INTEGER NOT NULL,
                        `weight` REAL,
                        `chest` REAL,
                        `arm1` REAL,
                        `arm2` REAL,
                        `abdomen` REAL,
                        `glutes` REAL,
                        `leg1` REAL,
                        `leg2` REAL,
                        `thigh1` REAL,
                        `thigh2` REAL,
                        `calf1` REAL,
                        `calf2` REAL,
                        `notes` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`clientId`) REFERENCES `clients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                try {
                    db.execSQL(
                        """
                        INSERT INTO `body_measurements_v5` 
                        (`id`, `clientId`, `date`, `weight`, `chest`, `arm1`, `arm2`, `abdomen`, `glutes`, `leg1`, `leg2`, `thigh1`, `thigh2`, `calf1`, `calf2`, `notes`)
                        SELECT 
                            `id`, `clientId`, `date`, `weight`, `chest`, `arm`, NULL, `abdomen`, `glutes`, `leg`, NULL, `thigh`, NULL, `calf`, NULL, `notes`
                        FROM `body_measurements`
                        """.trimIndent()
                    )
                    db.execSQL("DROP TABLE `body_measurements`")
                } catch (ignored: Exception) {
                }
                db.execSQL("ALTER TABLE `body_measurements_v5` RENAME TO `body_measurements`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_body_measurements_clientId` ON `body_measurements` (`clientId`)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `strength` REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `mondayPlan` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `tuesdayPlan` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `wednesdayPlan` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `thursdayPlan` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `fridayPlan` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `saturdayPlan` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `clients` ADD COLUMN `remindersEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `whatsapp_reminders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clientId` INTEGER NOT NULL,
                        `clientName` TEXT NOT NULL,
                        `clientPhone` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `dueDateMillis` INTEGER NOT NULL,
                        `dueDateKey` INTEGER NOT NULL,
                        `paymentId` INTEGER NOT NULL DEFAULT 0,
                        `paymentDateMillis` INTEGER NOT NULL DEFAULT 0,
                        `nextDueDateMillis` INTEGER NOT NULL DEFAULT 0,
                        `pendingOffline` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL,
                        `openedAt` INTEGER NOT NULL DEFAULT 0,
                        `confirmedSentAt` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_whatsapp_reminders_clientId` ON `whatsapp_reminders` (`clientId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_whatsapp_reminders_dueDateKey` ON `whatsapp_reminders` (`dueDateKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_whatsapp_reminders_status` ON `whatsapp_reminders` (`status`)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `clients` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `payments` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `body_measurements` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `whatsapp_reminders` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cobranzas_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_7_8, MIGRATION_8_9)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

