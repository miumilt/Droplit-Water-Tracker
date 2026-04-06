package com.example.droplit.data.hydration.local

import androidx.room.ColumnInfo

data class HydrationDrinkTotalEntity(
    @ColumnInfo(name = "drink_key")
    val drinkKey: String,
    @ColumnInfo(name = "drink_label")
    val drinkLabel: String,
    @ColumnInfo(name = "drink_color_hex")
    val drinkColorHex: String,
    @ColumnInfo(name = "drink_emoji")
    val drinkEmoji: String,
    @ColumnInfo(name = "total_amount_ml")
    val totalAmountMl: Int,
)
