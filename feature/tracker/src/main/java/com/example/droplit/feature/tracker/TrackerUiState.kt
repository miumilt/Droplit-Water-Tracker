package com.example.droplit.feature.tracker

import androidx.compose.runtime.Immutable
import com.example.droplit.core.model.DrinkIntakeSummary
import com.example.droplit.core.model.HydrationDaySummary
import java.time.LocalDate
import kotlin.math.roundToInt

@Immutable
data class TrackerUiState(
    val currentDate: LocalDate = LocalDate.now(),
    val todayAmountMl: Int = 0,
    val dailyGoalMl: Int = 2_400,
    val goalReachedToday: Boolean = false,
    val drinkBreakdown: List<DrinkIntakeSummary> = emptyList(),
    val weeklyHistory: List<HydrationDaySummary> = emptyList(),
) {
    val progress: Float
        get() = if (dailyGoalMl == 0) 0f else todayAmountMl.toFloat() / dailyGoalMl.toFloat()

    val progressClamped: Float
        get() = progress.coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressClamped * 100).roundToInt()

    val remainingAmountMl: Int
        get() = (dailyGoalMl - todayAmountMl).coerceAtLeast(0)

    val weeklyAverageMl: Int
        get() = if (weeklyHistory.isEmpty()) 0 else weeklyHistory.sumOf { it.totalAmountMl } / weeklyHistory.size

    val bestDay: HydrationDaySummary?
        get() = weeklyHistory.maxByOrNull { it.totalAmountMl }

    val topDrink: DrinkIntakeSummary?
        get() = drinkBreakdown.maxByOrNull { it.amountMl }
}
