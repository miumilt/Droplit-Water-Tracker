package com.example.droplit.core.model

import java.time.LocalDate

data class HydrationDaySummary(
    val date: LocalDate,
    val totalAmountMl: Int,
)
