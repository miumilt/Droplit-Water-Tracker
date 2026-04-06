package com.example.droplit.data.hydration.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {
    @Insert
    suspend fun insert(entry: HydrationEntryEntity)

    @Query(
        """
        SELECT COALESCE(SUM(amount_ml), 0)
        FROM hydration_entries
        WHERE epoch_day = :epochDay
        """,
    )
    fun observeConsumedAmount(epochDay: Long): Flow<Int>

    @Query(
        """
        SELECT
            drink_key,
            drink_label,
            drink_color_hex,
            drink_emoji,
            COALESCE(SUM(amount_ml), 0) AS total_amount_ml
        FROM hydration_entries
        WHERE epoch_day = :epochDay
        GROUP BY drink_key, drink_label, drink_color_hex, drink_emoji
        ORDER BY total_amount_ml DESC
        """,
    )
    fun observeDrinkBreakdown(epochDay: Long): Flow<List<HydrationDrinkTotalEntity>>

    @Query(
        """
        SELECT epoch_day, COALESCE(SUM(amount_ml), 0) AS total_amount_ml
        FROM hydration_entries
        WHERE epoch_day BETWEEN :startEpochDay AND :endEpochDay
        GROUP BY epoch_day
        ORDER BY epoch_day ASC
        """,
    )
    fun observeHistory(
        startEpochDay: Long,
        endEpochDay: Long,
    ): Flow<List<HydrationDayTotalEntity>>

    @Query("DELETE FROM hydration_entries WHERE epoch_day = :epochDay")
    suspend fun clearDay(epochDay: Long)
}
