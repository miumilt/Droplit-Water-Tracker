package com.example.droplit

import android.app.Application
import com.example.droplit.core.domain.HydrationRepository
import com.example.droplit.data.hydration.HydrationDataModule

class DroplitApp : Application() {
    val hydrationRepository: HydrationRepository by lazy {
        HydrationDataModule.createRepository(this)
    }
}
