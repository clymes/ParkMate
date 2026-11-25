package com.example.parkmate.ui.view.history

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.model.Parking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

import com.example.parkmate.model.VehicleType

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.parkmate.model.ParkingType
import com.example.parkmate.utils.HistoryFilters

data class HistoryItem(
    val parking: Parking,
    val vehicleName: String,
    val vehiclePlate: String,
    val vehicleType: VehicleType?,
    val locationAddress: String
)

class HistoryViewModel : ViewModel() {

    private val _filterName = MutableStateFlow<String?>(null)
    private val _filterPlate = MutableStateFlow<String?>(null)
    private val _filterVehicleType = MutableStateFlow<VehicleType?>(null)
    private val _filterStartDate = MutableStateFlow<Long?>(null)
    private val _filterEndDate = MutableStateFlow<Long?>(null)
    private val _filterParkingType = MutableStateFlow<ParkingType?>(null)
    private val _filterHasNotes = MutableStateFlow(false)
    private val _filterHasImages = MutableStateFlow(false)

    val filterName: StateFlow<String?> = _filterName.asStateFlow()
    val filterPlate: StateFlow<String?> = _filterPlate.asStateFlow()
    val filterVehicleType: StateFlow<VehicleType?> = _filterVehicleType.asStateFlow()
    val filterStartDate: StateFlow<Long?> = _filterStartDate.asStateFlow()
    val filterEndDate: StateFlow<Long?> = _filterEndDate.asStateFlow()
    val filterParkingType: StateFlow<ParkingType?> = _filterParkingType.asStateFlow()
    val filterHasNotes: StateFlow<Boolean> = _filterHasNotes.asStateFlow()
    val filterHasImages: StateFlow<Boolean> = _filterHasImages.asStateFlow()

    fun setFilters(
        name: String?,
        plate: String?,
        vehicleType: VehicleType?,
        startDate: Long?,
        endDate: Long?,
        parkingType: ParkingType?,
        hasNotes: Boolean,
        hasImages: Boolean
    ) {
        _filterName.value = name
        _filterPlate.value = plate
        _filterVehicleType.value = vehicleType
        _filterStartDate.value = startDate
        _filterEndDate.value = endDate
        _filterParkingType.value = parkingType
        _filterHasNotes.value = hasNotes
        _filterHasImages.value = hasImages
    }

    fun getHistoryItems(context: Context): Flow<List<HistoryItem>> {
        val database = AppDatabase.getInstance(context)
        val parkingDao = database.parkingDao()
        val vehicleDao = database.vehicleDao()
        val locationDao = database.locationDao()

        return combine(
            parkingDao.getAllParkings(),
            vehicleDao.getAllVehicles(),
            locationDao.getAllLocations(),
            _filterName,
            _filterPlate,
            _filterVehicleType,
            _filterStartDate,
            _filterEndDate,
            _filterParkingType,
            _filterHasNotes,
            _filterHasImages
        ) { args ->
            val parkings = args[0] as List<Parking>
            val vehicles = args[1] as List<com.example.parkmate.model.Vehicle>
            val locations = args[2] as List<com.example.parkmate.model.Location>
            val name = args[3] as String?
            val plate = args[4] as String?
            val vehicleType = args[5] as VehicleType?
            val startDate = args[6] as Long?
            val endDate = args[7] as Long?
            val parkingType = args[8] as ParkingType?
            val hasNotes = args[9] as Boolean
            val hasImages = args[10] as Boolean

            val vehicleMap = vehicles.associateBy { it.id }
            val locationMap = locations.associateBy { it.id }

            val items = parkings.map { parking ->
                val vehicle = vehicleMap[parking.vehicleId]
                HistoryItem(
                    parking = parking,
                    vehicleName = vehicle?.name ?: "Veicolo eliminato",
                    vehiclePlate = vehicle?.plate ?: "",
                    vehicleType = vehicle?.type?.let { VehicleType.fromString(it) },
                    locationAddress = locationMap[parking.locationId]?.address ?: "Indirizzo non disponibile"
                )
            }.sortedByDescending { it.parking.startTimestamp }

            HistoryFilters.applyAllFilters(
                items = items,
                name = name,
                plate = plate,
                vehicleType = vehicleType,
                startDateMillis = startDate,
                endDateMillis = endDate,
                parkingType = parkingType,
                hasNotes = hasNotes,
                hasImages = hasImages
            )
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
                vehiclePlate = vehicle?.plate ?: "",
                vehicleType = vehicle?.type?.let { VehicleType.fromString(it) },
                locationAddress = location?.address ?: "Indirizzo non disponibile"
            )
        }
    }
}
