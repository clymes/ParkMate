package com.example.parkmate.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale
import kotlin.math.round

object ParkingHelper {

    // TEMPO

    fun calculateRemainingMillis(endTimestamp: Long?, currentTime: Long = System.currentTimeMillis()): Long {
        if (endTimestamp == null) return 0L
        val remaining = endTimestamp - currentTime
        return if (remaining > 0L) remaining else 0L
    }

    fun formatRemainingTime(remainingMillis: Long): String {
        if (remainingMillis <= 0L) return "Finito"

        val totalSeconds = remainingMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun getFixedRemainingTime(startTimestamp: Long, endTimestamp: Long?): String {
        if (endTimestamp == null || endTimestamp <= 0L) {
            return "N/A"
        }
        val durationMillis = endTimestamp - startTimestamp
        return formatRemainingTime(durationMillis)
    }

    //calcolo per il real-time
    fun getRemainingTime(
        @Suppress("UNUSED_PARAMETER") startTimestamp: Long,
        endTimestamp: Long?
    ): Flow<String> = flow {
        while (true) {
            val remaining = calculateRemainingMillis(endTimestamp)
            emit(formatRemainingTime(remaining))

            if (remaining <= 0L) break
            delay(1000L)
        }
    }

    // COSTI

    fun calculateCost(
        startTimestamp: Long,
        endTimestamp: Long?,
        hourlyRate: Float,
        currentTime: Long = System.currentTimeMillis()
    ): Double {
        if (hourlyRate <= 0f) return 0.0

        val end = endTimestamp ?: currentTime
        val elapsedMillis = end - startTimestamp
        
        if (elapsedMillis <= 0L) return 0.0

        val hoursPassed = elapsedMillis.toDouble() / (1000.0 * 60.0 * 60.0)
        val rawCost = hoursPassed * hourlyRate

        return round(rawCost * 100.0) / 100.0
    }

    fun getFixedCost(startTimestamp: Long, endTimestamp: Long?, hourlyRate: Float): String {
        if (endTimestamp == null || endTimestamp <= 0L) {
            return String.format(Locale.ITALIAN, "%.2f€/h", hourlyRate)
        }
        val cost = calculateCost(startTimestamp, endTimestamp, hourlyRate)
        return String.format(Locale.ITALIAN, "%.2f€", cost)
    }

    //calcolo x il real time
    fun getDynamicCost(
        startTimestamp: Long,
        endTimestamp: Long?,
        hourlyRate: Float
    ): Flow<Double> = flow {
        while (true) {
            emit(calculateCost(startTimestamp, endTimestamp, hourlyRate))
            
            if (endTimestamp != null) break
            delay(1000L)
        }
    }

    // COMPOSE x le visualizzazioni

    @Composable
    fun getRemainingTimeCompose(
        startTimestamp: Long,
        endTimestamp: Long?
    ): String {
        val flow = remember(startTimestamp, endTimestamp) { 
            getRemainingTime(startTimestamp, endTimestamp) 
        }
        return flow.collectAsState(
            initial = formatRemainingTime(calculateRemainingMillis(endTimestamp))
        ).value
    }

    @Composable
    fun getCostCompose(
        startTimestamp: Long,
        endTimestamp: Long?,
        hourlyRate: Float
    ): Double {
        val flow = remember(startTimestamp, endTimestamp, hourlyRate) {
            getDynamicCost(startTimestamp, endTimestamp, hourlyRate)
        }
        return flow.collectAsState(
            initial = calculateCost(startTimestamp, endTimestamp, hourlyRate)
        ).value
    }
}