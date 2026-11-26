package com.example.parkmate.utils

import com.example.parkmate.model.History
import com.example.parkmate.model.HistoryFilters
import com.example.parkmate.model.ParkingType
import com.example.parkmate.model.VehicleType

object HistoryFilterUtils {
    fun filterByName(items: List<History>, name: String?): List<History> {
        if (name.isNullOrBlank()) return items
        return items.filter { it.vehicle?.name?.contains(name, ignoreCase = true) == true }
    }

    fun filterByPlate(items: List<History>, plate: String?): List<History> {
        if (plate.isNullOrBlank()) return items
        return items.filter { it.vehicle?.plate?.contains(plate, ignoreCase = true) == true }
    }

    fun filterByVehicleType(items: List<History>, vehicleType: VehicleType?): List<History> {
        if (vehicleType == null) return items
        return items.filter { 
            it.vehicle?.type?.let { type -> VehicleType.fromString(type) } == vehicleType 
        }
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
        filters: HistoryFilters
    ): List<History> {
        var filteredItems = items
        filteredItems = filterByName(filteredItems, filters.name)
        filteredItems = filterByPlate(filteredItems, filters.plate)
        filteredItems = filterByVehicleType(filteredItems, filters.vehicleType)
        filteredItems = filterByStartDate(filteredItems, filters.startDate)
        filteredItems = filterByEndDate(filteredItems, filters.endDate)
        filteredItems = filterByParkingType(filteredItems, filters.parkingType)
        filteredItems = filterByHasNotes(filteredItems, filters.hasNotes)
        filteredItems = filterByHasImages(filteredItems, filters.hasImages)
        return filteredItems
    }
}
