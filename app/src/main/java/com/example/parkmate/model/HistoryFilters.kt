package com.example.parkmate.model

data class HistoryFilters(
    val name: String? = null,
    val plate: String? = null,
    val vehicleType: VehicleType? = null,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val parkingType: ParkingType? = null,
    val hasNotes: Boolean = false,
    val hasImages: Boolean = false
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (!name.isNullOrBlank()) count++
            if (!plate.isNullOrBlank()) count++
            if (vehicleType != null) count++
            if (startDate != null) count++
            if (endDate != null) count++
            if (parkingType != null) count++
            if (hasNotes) count++
            if (hasImages) count++
            return count
        }
}