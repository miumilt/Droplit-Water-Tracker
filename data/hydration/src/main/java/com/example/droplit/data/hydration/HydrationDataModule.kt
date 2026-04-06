package com.example.droplit.data.hydration

import android.content.Context
import androidx.room.Room
import com.example.droplit.core.domain.HydrationRepository
import com.example.droplit.data.hydration.local.HydrationDatabase
import com.example.droplit.data.hydration.local.HydrationPreferencesDataSource

object HydrationDataModule {
    fun createRepository(context: Context): HydrationRepository {
        val database = Room.databaseBuilder(
            context,
            HydrationDatabase::class.java,
            "hydration.db",
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

        return HydrationRepositoryImpl(
            hydrationDao = database.hydrationDao(),
            preferencesDataSource = HydrationPreferencesDataSource(context),
        )
    }
}
