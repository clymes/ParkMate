package com.example.parkmate.utils

import com.example.parkmate.model.ParkingType
import com.example.parkmate.model.VehicleType
import com.example.parkmate.model.History

object HistoryFilters {
    fun filterByName(items: List<History>, name: String?): List<History> {
        if (name.isNullOrBlank()) return items
        return items.filter { it.vehicleName.contains(name, ignoreCase = true) }
    }

    fun filterByPlate(items: List<History>, plate: String?): List<History> {
        if (plate.isNullOrBlank()) return items
        return items.filter { it.vehiclePlate.contains(plate, ignoreCase = true) }
    }

    fun filterByVehicleType(items: List<History>, vehicleType: VehicleType?): List<History> {
        if (vehicleType == null) return items
        return items.filter { it.vehicleType == vehicleType }
    }

    fun filterByStartDate(items: List<History>, startDateMillis: Long?): List<History> {
        if (startDateMillis == null) return items
        return items.filter { it.parking.startTimestamp >= startDateMillis }
    }

    fun filterByEndDate(items: List<History>, endDateMillis: Long?): List<History> {
        if (endDateMillis == null) return items
        return items.filter { 
            val end = it.parking.endTimestamp ?: Long.MAX_VALUE
            end <= endDateMillis + 86400000 // serve x tutto il gg
        }
    }

    fun filterByParkingType(items: List<History>, parkingType: ParkingType?): List<History> {
        if (parkingType == null) return items
        return items.filter { it.parking.parkingType.equals(parkingType.displayName, ignoreCase = true) }
    }

    fun filterByHasNotes(items: List<History>, hasNotes: Boolean): List<History> {
        if (!hasNotes) return items
        return items.filter { it.parking.notes.isNotBlank() }
    }

    fun filterByHasImages(items: List<History>, hasImages: Boolean): List<History> {
        if (!hasImages) return items
        return items.filter { !it.parking.imageUri.isNullOrEmpty() }
    }

    fun applyAllFilters(
        items: List<History>,
        name: String?,
        plate: String?,
        vehicleType: VehicleType?,
        startDateMillis: Long?,
        endDateMillis: Long?,
        parkingType: ParkingType?,
        hasNotes: Boolean = false,
        hasImages: Boolean = false
    ): List<History> {
        var filteredItems = items
        filteredItems = filterByName(filteredItems, name)
        filteredItems = filterByPlate(filteredItems, plate)
        filteredItems = filterByVehicleType(filteredItems, vehicleType)
        filteredItems = filterByStartDate(filteredItems, startDateMillis)
        filteredItems = filterByEndDate(filteredItems, endDateMillis)
        filteredItems = filterByParkingType(filteredItems, parkingType)
        filteredItems = filterByHasNotes(filteredItems, hasNotes)
        filteredItems = filterByHasImages(filteredItems, hasImages)
        return filteredItems
    }
}
