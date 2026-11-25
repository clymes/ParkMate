package com.example.parkmate.model

data class History(
    val parking: Parking,
    val vehicleName: String,
    val vehiclePlate: String,
    val vehicleType: VehicleType?,
    val locationAddress: String
)
