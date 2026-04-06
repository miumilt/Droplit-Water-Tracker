package com.example.droplit.data.hydration.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [HydrationEntryEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class HydrationDatabase : RoomDatabase() {
    abstract fun hydrationDao(): HydrationDao
}
