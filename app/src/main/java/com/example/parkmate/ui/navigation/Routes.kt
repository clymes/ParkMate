package com.example.parkmate.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute
@Serializable
object HistoryListRoute
@Serializable
data class HistoryDetailRoute(val parkingId: Int)

//VEICOLI
@Serializable
object VehicleListRoute
@Serializable
object VehicleAddRoute
@Serializable
data class VehicleDetailRoute(val vehicleId: Int)

//POSIZIONI
@Serializable
object LocationListRoute
@Serializable
object LocationAddRoute
@Serializable
object LocationAddTempRoute
@Serializable
data class LocationDetailRoute(val locationId: Int)

//DATI
@Serializable
object DataListRoute
@Serializable
object HeatmapRoute
@Serializable
object BarchartRoute

//PARCHEGGIO
@Serializable
data class ActiveParkingsRoute(val initialPage: Int = 0)
@Serializable
object ParkingLocationRoute
@Serializable
object ParkingVehicleRoute
@Serializable
object ParkingTypeRoute
@Serializable
data class ParkingInfoRoute(val parkingType: String)
@Serializable
object ParkingSummaryRoute