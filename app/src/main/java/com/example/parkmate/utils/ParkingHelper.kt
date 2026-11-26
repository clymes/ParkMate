package com.example.parkmate.utils

import com.example.parkmate.model.Parking
import java.util.Locale

object ParkingHelper {

    fun calculateHourlyCost(
        parking: Parking,
        currentTime: Long = System.currentTimeMillis()
    ): Float {
        val rate = parking.hourlyRate?.toFloat() ?: 0f
        return calculateHourlyCost(
            startTimestamp = parking.startTimestamp,
            endTimestamp = parking.endTimestamp,
            hourlyRate = rate,
            currentTime = currentTime
        )
    }

    fun calculateHourlyCost(
        startTimestamp: Long,
        endTimestamp: Long?,
        hourlyRate: Float,
        currentTime: Long = System.currentTimeMillis()
    ): Float {
        if (hourlyRate <= 0f) return 0f
        val end = endTimestamp ?: currentTime
        val elapsedMillis = end - startTimestamp
        if (elapsedMillis <= 0L) return 0f

        val hoursPassed = elapsedMillis.toDouble() / (1000.0 * 60.0 * 60.0)
        return (hoursPassed * hourlyRate).toFloat()
    }

    fun calculateRemainingTime(
        parking: Parking,
        currentTime: Long = System.currentTimeMillis()
    ): Long {
        return calculateRemainingTime(
            startTime = parking.startTimestamp,
            endTimestamp = parking.endTimestamp,
            currentTime = currentTime
        )
    }

    fun calculateRemainingTime(
        @Suppress("UNUSED_PARAMETER") startTime: Long,
        endTimestamp: Long?,
        currentTime: Long = System.currentTimeMillis()
    ): Long {
        if (endTimestamp == null) return 0L
        val remainingMillis = endTimestamp - currentTime
        return if (remainingMillis > 0L) remainingMillis else 0L
    }

    fun formatRemainingTime(remainingMillis: Long): String {
        if (remainingMillis <= 0L) return "Scaduto"
        val totalSeconds = remainingMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return when {
            hours > 0 -> String.format(Locale.getDefault(), "%dh %02dm", hours, minutes)
            minutes > 0 -> String.format(Locale.getDefault(), "%dm %02ds", minutes, seconds)
            else -> String.format(Locale.getDefault(), "%ds", seconds)
        }
    }
}
