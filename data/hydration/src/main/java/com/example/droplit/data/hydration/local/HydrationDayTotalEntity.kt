package com.example.droplit.data.hydration.local

import androidx.room.ColumnInfo

data class HydrationDayTotalEntity(
    @ColumnInfo(name = "epoch_day")
    val epochDay: Long,
    @ColumnInfo(name = "total_amount_ml")
    val totalAmountMl: Int,
)
