package com.example.droplit.core.domain

import com.example.droplit.core.model.DrinkEntry
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkIntakeSummary
import com.example.droplit.core.model.HydrationDaySummary
import com.example.droplit.core.model.OnboardingDraft
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface HydrationRepository {
    fun observeOnboardingCompleted(): Flow<Boolean>

    fun observeDailyGoal(): Flow<Int>

    fun observeConsumedAmount(date: LocalDate): Flow<Int>

    fun observeGoalReached(date: LocalDate): Flow<Boolean>

    fun observeDrinkBreakdown(date: LocalDate): Flow<List<DrinkIntakeSummary>>

    fun observeHistory(endDate: LocalDate, days: Int): Flow<List<HydrationDaySummary>>

    suspend fun addWater(
        amountMl: Int,
        date: LocalDate,
        drink: DrinkEntry = DrinkCatalog.water,
    )

    suspend fun resetDay(date: LocalDate)

    suspend fun updateDailyGoal(goalMl: Int)

    suspend fun markGoalReached(date: LocalDate)

    suspend fun completeOnboarding(draft: OnboardingDraft)
}
