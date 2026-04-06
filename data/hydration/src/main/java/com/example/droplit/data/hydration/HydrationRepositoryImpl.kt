package com.example.droplit.data.hydration

import com.example.droplit.core.domain.HydrationRepository
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkEntry
import com.example.droplit.core.model.DrinkIntakeSummary
import com.example.droplit.core.model.HydrationDaySummary
import com.example.droplit.core.model.OnboardingDraft
import com.example.droplit.data.hydration.local.HydrationDao
import com.example.droplit.data.hydration.local.HydrationEntryEntity
import com.example.droplit.data.hydration.local.HydrationPreferencesDataSource
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HydrationRepositoryImpl(
    private val hydrationDao: HydrationDao,
    private val preferencesDataSource: HydrationPreferencesDataSource,
    private val clock: Clock = Clock.systemDefaultZone(),
) : HydrationRepository {

    override fun observeOnboardingCompleted(): Flow<Boolean> =
        preferencesDataSource.onboardingCompleted

    override fun observeDailyGoal(): Flow<Int> = preferencesDataSource.dailyGoal

    override fun observeConsumedAmount(date: LocalDate): Flow<Int> =
        hydrationDao.observeConsumedAmount(date.toEpochDay())

    override fun observeGoalReached(date: LocalDate): Flow<Boolean> =
        preferencesDataSource.observeGoalReached(date.toEpochDay())

    override fun observeDrinkBreakdown(date: LocalDate): Flow<List<DrinkIntakeSummary>> =
        hydrationDao.observeDrinkBreakdown(date.toEpochDay()).map { totals ->
            totals.map { entity ->
                DrinkIntakeSummary(
                    drink = DrinkCatalog.fromStorage(
                        key = entity.drinkKey,
                        label = entity.drinkLabel,
                        colorHex = entity.drinkColorHex,
                        emoji = entity.drinkEmoji,
                    ),
                    amountMl = entity.totalAmountMl,
                )
            }
        }

    override fun observeHistory(
        endDate: LocalDate,
        days: Int,
    ): Flow<List<HydrationDaySummary>> {
        val normalizedDays = days.coerceAtLeast(1)
        val startDate = endDate.minusDays((normalizedDays - 1).toLong())

        return hydrationDao.observeHistory(
            startEpochDay = startDate.toEpochDay(),
            endEpochDay = endDate.toEpochDay(),
        ).map { totals ->
            val totalsByDay = totals.associateBy { it.epochDay }
            List(normalizedDays) { index ->
                val date = startDate.plusDays(index.toLong())
                val total = totalsByDay[date.toEpochDay()]?.totalAmountMl ?: 0
                HydrationDaySummary(
                    date = date,
                    totalAmountMl = total,
                )
            }
        }
    }

    override suspend fun addWater(
        amountMl: Int,
        date: LocalDate,
        drink: DrinkEntry,
    ) {
        hydrationDao.insert(
            HydrationEntryEntity(
                amountMl = amountMl,
                drinkKey = drink.key,
                drinkLabel = drink.label,
                drinkColorHex = drink.colorHex,
                drinkEmoji = drink.emoji,
                epochDay = date.toEpochDay(),
                loggedAt = clock.millis(),
            ),
        )
    }

    override suspend fun resetDay(date: LocalDate) {
        val epochDay = date.toEpochDay()
        hydrationDao.clearDay(epochDay)
        preferencesDataSource.clearGoalReached(epochDay)
    }

    override suspend fun updateDailyGoal(goalMl: Int) {
        preferencesDataSource.updateDailyGoal(goalMl)
    }

    override suspend fun markGoalReached(date: LocalDate) {
        preferencesDataSource.markGoalReached(date.toEpochDay())
    }

    override suspend fun completeOnboarding(draft: OnboardingDraft) {
        preferencesDataSource.completeOnboarding(
            age = draft.age,
            goalMl = draft.goalMl,
            usedSuggestion = draft.usedSuggestion,
        )
    }
}
