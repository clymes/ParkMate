package com.example.parkmate.utils

import com.example.parkmate.model.ParkingType
import com.example.parkmate.model.VehicleType
import com.example.parkmate.ui.view.history.HistoryItem

object HistoryFilters {
    fun filterByName(items: List<HistoryItem>, name: String?): List<HistoryItem> {
        if (name.isNullOrBlank()) return items
        return items.filter { it.vehicleName.contains(name, ignoreCase = true) }
    }

    fun filterByPlate(items: List<HistoryItem>, plate: String?): List<HistoryItem> {
        if (plate.isNullOrBlank()) return items
        return items.filter { it.vehiclePlate.contains(plate, ignoreCase = true) }
    }

    fun filterByVehicleType(items: List<HistoryItem>, vehicleType: VehicleType?): List<HistoryItem> {
        if (vehicleType == null) return items
        return items.filter { it.vehicleType == vehicleType }
    }

    fun filterByStartDate(items: List<HistoryItem>, startDateMillis: Long?): List<HistoryItem> {
        if (startDateMillis == null) return items
        return items.filter { it.parking.startTimestamp >= startDateMillis }
    }

    fun filterByEndDate(items: List<HistoryItem>, endDateMillis: Long?): List<HistoryItem> {
        if (endDateMillis == null) return items
        return items.filter { 
            val end = it.parking.endTimestamp ?: Long.MAX_VALUE
            end <= endDateMillis + 86400000 // serve x tutto il gg
        }
    }

    fun filterByParkingType(items: List<HistoryItem>, parkingType: ParkingType?): List<HistoryItem> {
        if (parkingType == null) return items
        return items.filter { it.parking.parkingType.equals(parkingType.displayName, ignoreCase = true) }
    }

    fun filterByHasNotes(items: List<HistoryItem>, hasNotes: Boolean): List<HistoryItem> {
        if (!hasNotes) return items
        return items.filter { it.parking.notes.isNotBlank() }
    }

    fun filterByHasImages(items: List<HistoryItem>, hasImages: Boolean): List<HistoryItem> {
        if (!hasImages) return items
        return items.filter { !it.parking.imageUri.isNullOrEmpty() }
    }

    fun applyAllFilters(
        items: List<HistoryItem>,
        name: String?,
        plate: String?,
        vehicleType: VehicleType?,
        startDateMillis: Long?,
        endDateMillis: Long?,
        parkingType: ParkingType?,
        hasNotes: Boolean = false,
        hasImages: Boolean = false
    ): List<HistoryItem> {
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
