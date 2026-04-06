package com.example.droplit.core.model

data class DrinkEntry(
    val key: String,
    val label: String,
    val colorHex: String,
    val emoji: String,
)

object DrinkCatalog {
    val water = DrinkEntry(
        key = "WATER",
        label = "Water",
        colorHex = "#3BA8FF",
        emoji = "💧",
    )

    val presets: List<DrinkEntry> = listOf(
        water,
        DrinkEntry(
            key = "COFFEE",
            label = "Coffee",
            colorHex = "#9C694C",
            emoji = "☕",
        ),
        DrinkEntry(
            key = "GREEN_TEA",
            label = "Green tea",
            colorHex = "#7ABB43",
            emoji = "🍵",
        ),
        DrinkEntry(
            key = "JUICE",
            label = "Juice",
            colorHex = "#FF8A54",
            emoji = "🧃",
        ),
        DrinkEntry(
            key = "SODA",
            label = "Soda",
            colorHex = "#E26CFF",
            emoji = "🥤",
        ),
        DrinkEntry(
            key = "MILK",
            label = "Milk",
            colorHex = "#C9D5EA",
            emoji = "🥛",
        ),
    )

    fun fromStorage(
        key: String,
        label: String,
        colorHex: String,
        emoji: String,
    ): DrinkEntry {
        val preset = presets.firstOrNull { it.key == key }
        if (preset != null) return preset

        return DrinkEntry(
            key = key,
            label = label.ifBlank { "Custom" },
            colorHex = colorHex.ifBlank { "#3BA8FF" },
            emoji = emoji.ifBlank { "🥤" },
        )
    }
}
