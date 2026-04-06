package com.example.droplit.feature.tracker

sealed interface TrackerUiEvent {
    data class Message(val value: String) : TrackerUiEvent

    data object CelebrateGoal : TrackerUiEvent
}
