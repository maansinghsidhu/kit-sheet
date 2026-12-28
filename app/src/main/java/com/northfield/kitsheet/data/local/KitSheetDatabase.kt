package com.northfield.kitsheet.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PelicanCaseEntity::class,
        GearItemEntity::class,
        ShootCallSheetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class KitSheetDatabase : RoomDatabase() {
    abstract fun dao(): KitSheetDao

    companion object {
        @Volatile
        private var instance: KitSheetDatabase? = null

        fun getInstance(context: Context): KitSheetDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KitSheetDatabase::class.java,
                    "kitsheet.db",
                ).build().also { instance = it }
            }
        }
    }
}
