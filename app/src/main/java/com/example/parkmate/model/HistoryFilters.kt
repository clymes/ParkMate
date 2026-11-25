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
)