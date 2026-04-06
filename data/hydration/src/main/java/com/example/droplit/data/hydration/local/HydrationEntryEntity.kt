package com.example.droplit.data.hydration.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hydration_entries")
data class HydrationEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "amount_ml")
    val amountMl: Int,
    @ColumnInfo(name = "drink_key")
    val drinkKey: String = "WATER",
    @ColumnInfo(name = "drink_label")
    val drinkLabel: String = "Water",
    @ColumnInfo(name = "drink_color_hex")
    val drinkColorHex: String = "#3BA8FF",
    @ColumnInfo(name = "drink_emoji")
    val drinkEmoji: String = "💧",
    @ColumnInfo(name = "epoch_day")
    val epochDay: Long,
    @ColumnInfo(name = "logged_at")
    val loggedAt: Long,
)
