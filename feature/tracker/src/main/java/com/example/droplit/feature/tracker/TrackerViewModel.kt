package com.example.droplit.feature.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.droplit.core.domain.HydrationRepository
import com.example.droplit.core.model.DrinkCatalog
import com.example.droplit.core.model.DrinkEntry
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrackerViewModel(
    private val repository: HydrationRepository,
) : ViewModel() {

    private val currentDate = MutableStateFlow(LocalDate.now())
    private val _events = MutableSharedFlow<TrackerUiEvent>()
    private val _onboardingCompleted = MutableStateFlow(false)
    private val _showEntrySurvey = MutableStateFlow(false)
    private val _sessionGoalMl = MutableStateFlow(2_400)

    val events = _events.asSharedFlow()
    val onboardingCompleted = _onboardingCompleted.asStateFlow()
    val showEntrySurvey = _showEntrySurvey.asStateFlow()

    val uiState: StateFlow<TrackerUiState> = currentDate
        .flatMapLatest { date ->
            combine(
                repository.observeConsumedAmount(date),
                _sessionGoalMl,
                repository.observeDrinkBreakdown(date),
                repository.observeHistory(endDate = date, days = 7),
            ) { todayAmount, dailyGoal, drinkBreakdown, history ->
                TrackerUiState(
                    currentDate = date,
                    todayAmountMl = todayAmount,
                    dailyGoalMl = dailyGoal,
                    goalReachedToday = todayAmount >= dailyGoal,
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
                _sessionGoalMl.value = sanitizedGoal
            }.onSuccess {
                _events.emit(TrackerUiEvent.Message("Дневная цель обновлена."))
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Что-то пошло не так. Попробуй ещё раз."))
            }
        }
    }

    fun completeOnboarding(goalMl: Int) {
        val safeGoal = goalMl.coerceIn(1_000, 6_000)
        viewModelScope.launch {
            runCatching {
                _sessionGoalMl.value = safeGoal
                _onboardingCompleted.value = true
                _showEntrySurvey.value = true
            }.onSuccess {
                _events.emit(TrackerUiEvent.Message("Тестовый вход активирован."))
            }.onFailure {
                _events.emit(TrackerUiEvent.Message("Не удалось завершить onboarding. Попробуй ещё раз."))
            }
        }
    }

    fun dismissEntrySurvey() {
        _showEntrySurvey.value = false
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
