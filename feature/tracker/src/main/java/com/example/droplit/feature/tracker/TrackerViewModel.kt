package com.example.droplit.feature.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.droplit.core.domain.HydrationRepository
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkEntry
import com.example.droplit.core.model.OnboardingDraft
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackerViewModel(
    private val repository: HydrationRepository,
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())
    private val _events = MutableSharedFlow<TrackerUiEvent>()
    val events = _events.asSharedFlow()

    val onboardingCompleted: StateFlow<Boolean> = repository.observeOnboardingCompleted()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val uiState: StateFlow<TrackerUiState> = currentDate
        .flatMapLatest { date ->
            combine(
                repository.observeConsumedAmount(date),
                repository.observeDailyGoal(),
                repository.observeGoalReached(date),
                repository.observeDrinkBreakdown(date),
                repository.observeHistory(endDate = date, days = 7),
            ) { todayAmount, dailyGoal, goalReached, drinkBreakdown, history ->
                TrackerUiState(
                    currentDate = date,
                    todayAmountMl = todayAmount,
                    dailyGoalMl = dailyGoal,
                    goalReachedToday = goalReached,
                    drinkBreakdown = drinkBreakdown,
                    weeklyHistory = history,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrackerUiState(),
        )

    fun onResume() {
        val today = LocalDate.now()
        if (currentDate.value != today) {
            currentDate.value = today
        }
    }

    fun addWater(
        amountMl: Int,
        drink: DrinkEntry = DrinkCatalog.water,
    ) {
        val snapshot = uiState.value
        val sanitizedAmount = amountMl.coerceIn(50, 2_000)
        val hitsGoal =
            !snapshot.goalReachedToday &&
                snapshot.todayAmountMl < snapshot.dailyGoalMl &&
                snapshot.todayAmountMl + sanitizedAmount >= snapshot.dailyGoalMl

        viewModelScope.launch {
            runCatching {
                repository.addWater(
                    amountMl = sanitizedAmount,
                    date = snapshot.currentDate,
                    drink = drink,
                )
                if (hitsGoal) {
                    repository.markGoalReached(snapshot.currentDate)
                }
            }.onSuccess {
                if (hitsGoal) {
                    _events.emit(TrackerUiEvent.CelebrateGoal)
                } else if (sanitizedAmount >= 700) {
                    _events.emit(TrackerUiEvent.Message("Большой объём записан."))
                }
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Что-то пошло не так. Попробуй ещё раз."))
            }
        }
    }

    fun resetToday() {
        val snapshot = uiState.value
        viewModelScope.launch {
            runCatching {
                repository.resetDay(snapshot.currentDate)
            }.onSuccess {
                _events.emit(TrackerUiEvent.Message("Сегодняшний день сброшен."))
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Что-то пошло не так. Попробуй ещё раз."))
            }
        }
    }

    fun updateDailyGoal(goalMl: Int) {
        val sanitizedGoal = goalMl.coerceIn(1_000, 6_000)
        viewModelScope.launch {
            runCatching {
                repository.updateDailyGoal(sanitizedGoal)
            }.onSuccess {
                _events.emit(TrackerUiEvent.Message("Дневная цель обновлена."))
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Что-то пошло не так. Попробуй ещё раз."))
            }
        }
    }

    fun completeOnboarding(
        age: Int,
        goalMl: Int,
        usedSuggestion: Boolean,
    ) {
        val safeAge = age.coerceIn(12, 90)
        val safeGoal = goalMl.coerceIn(1_000, 6_000)
        viewModelScope.launch {
            runCatching {
                repository.updateDailyGoal(safeGoal)
                repository.completeOnboarding(
                    OnboardingDraft(
                        age = safeAge,
                        goalMl = safeGoal,
                        usedSuggestion = usedSuggestion,
                    ),
                )
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Не удалось завершить onboarding. Попробуй ещё раз."))
            }
        }
    }

    class Factory(
        private val repository: HydrationRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TrackerViewModel::class.java)) {
                return TrackerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
