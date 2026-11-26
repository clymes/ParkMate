package com.example.parkmate.model

data class History(
    val parking: Parking,
    val vehicle: Vehicle?,
    val location: Location?
)
