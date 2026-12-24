package com.omnilink.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DeviceCategoryEntity::class,
        DeviceEntity::class,
        DeviceCapabilityEntity::class,
        ConnectionMethodEntity::class,
        ConnectionSessionEntity::class,
        DiscoveryHistoryEntity::class,
        SecurityEventEntity::class,
        DesktopPairEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class OmniLinkDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun discoveryDao(): DiscoveryDao
    abstract fun sessionDao(): SessionDao
    abstract fun securityEventDao(): SecurityEventDao
    abstract fun desktopPairDao(): DesktopPairDao

    companion object {
        const val DATABASE_NAME = "omnilink_database.db"

        /**
         * Explicit forward-migration scaffold for schema evolution from v1 to v2.
         * Never rely on destructive fallback migrations in production.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE devices ADD COLUMN firmwareVersion TEXT")
            }
        }

        @Volatile
        private var INSTANCE: OmniLinkDatabase? = null

        fun getInstance(context: Context): OmniLinkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OmniLinkDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
