package com.example.parkmate.ui.view.history

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.model.Parking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class HistoryItem(
    val parking: Parking,
    val vehicleName: String,
    val locationAddress: String
)

class HistoryViewModel : ViewModel() {
    fun getHistoryItems(context: Context): Flow<List<HistoryItem>> {
        val database = AppDatabase.getInstance(context)
        val parkingDao = database.parkingDao()
        val vehicleDao = database.vehicleDao()
        val locationDao = database.locationDao()

        return combine(
            parkingDao.getAllParkings(),
            vehicleDao.getAllVehicles(),
            locationDao.getAllLocations()
        ) { parkings, vehicles, locations ->
            val vehicleMap = vehicles.associateBy { it.id }
            val locationMap = locations.associateBy { it.id }

            parkings.map { parking ->
                HistoryItem(
                    parking = parking,
                    vehicleName = vehicleMap[parking.vehicleId]?.name ?: "Veicolo eliminato",
                    locationAddress = locationMap[parking.locationId]?.address ?: "Indirizzo non disponibile"
                )
            }.sortedByDescending { it.parking.startTimestamp }
        }
    }

    fun getHistoryItemById(context: Context, parkingId: Int): Flow<HistoryItem?> {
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

            HistoryItem(
                parking = parking,
                vehicleName = vehicle?.let { "${it.name} - ${it.plate}" } ?: "Veicolo eliminato",
                locationAddress = location?.address ?: "Indirizzo non disponibile"
            )
        }
    }
}
