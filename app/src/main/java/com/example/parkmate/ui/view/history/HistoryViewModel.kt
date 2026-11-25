package com.example.parkmate.ui.view.history

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.model.History
import com.example.parkmate.model.HistoryFilters
import com.example.parkmate.model.VehicleType
import com.example.parkmate.utils.HistoryFilterUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class HistoryViewModel : ViewModel() {

    private val _filters = MutableStateFlow(HistoryFilters())
    val filters: StateFlow<HistoryFilters> = _filters.asStateFlow()

    fun setFilters(filters: HistoryFilters) {
        _filters.value = filters
    }

    fun getHistoryItems(context: Context): Flow<List<History>> {
        val database = AppDatabase.getInstance(context)
        val parkingDao = database.parkingDao()
        val vehicleDao = database.vehicleDao()
        val locationDao = database.locationDao()

        return combine(
            parkingDao.getAllParkings(),
            vehicleDao.getAllVehicles(),
            locationDao.getAllLocations(),
            _filters
        ) { parkings, vehicles, locations, filters ->
            val vehicleMap = vehicles.associateBy { it.id }
            val locationMap = locations.associateBy { it.id }

            val items = parkings.map { parking ->
                val vehicle = vehicleMap[parking.vehicleId]
                History(
                    parking = parking,
                    vehicleName = vehicle?.name ?: "Veicolo eliminato",
                    vehiclePlate = vehicle?.plate ?: "",
                    vehicleType = vehicle?.type?.let { VehicleType.fromString(it) },
                    locationAddress = locationMap[parking.locationId]?.address ?: "Indirizzo non disponibile"
                )
            }.sortedByDescending { it.parking.startTimestamp }

            HistoryFilterUtils.applyAllFilters(
                items = items,
                filters = filters
            )
        }
    }

    fun getHistoryItemById(context: Context, parkingId: Int): Flow<History?> {
        val database = AppDatabase.getInstance(context)
        val parkingDao = database.parkingDao()
        val vehicleDao = database.vehicleDao()
        val locationDao = database.locationDao()

        return combine(
            parkingDao.getParkingById(parkingId),
            vehicleDao.getAllVehicles(),
            locationDao.getAllLocations()
        ) { parking, vehicles, locations ->
            if (parking == null) return@combine null

            val vehicle = vehicles.find { it.id == parking.vehicleId }
            val location = locations.find { it.id == parking.locationId }

            History(
                parking = parking,
                vehicleName = vehicle?.let { "${it.name} - ${it.plate}" } ?: "Veicolo eliminato",
                vehiclePlate = vehicle?.plate ?: "",
                vehicleType = vehicle?.type?.let { VehicleType.fromString(it) },
                locationAddress = location?.address ?: "Indirizzo non disponibile"
            )
        }
    }
}
