package com.example.parkmate.ui.view.location

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.model.Location
import com.example.parkmate.utils.map.PhotonFeature
import com.example.parkmate.utils.map.PhotonService
import kotlinx.coroutines.flow.Flow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LocationViewModel: ViewModel() {
    private val photonService = PhotonService()

    suspend fun searchPhotonLocations(query: String): List<PhotonFeature> {
        return photonService.searchLocations(query)
    }

    fun getAllLocations(context: Context): Flow<List<Location>> {
        val db = AppDatabase.getInstance(context)
        return db.locationDao().getAllExistingLocations()
    }

    fun addLocation(
        context: Context,
        name: String,
        lat: Float,
        long: Float,
        address: String,
        isTemp: Boolean = false,
        onSuccess: (Long) -> Unit = {}
    ) {
        val db = AppDatabase.getInstance(context)
        viewModelScope.launch {
            val insertedId = db.locationDao().addLocation(
                Location(
                    name = name,
                    lat = lat,
                    long = long,
                    address = address,
                    isTemp = isTemp
                )
            )
            if (!isTemp) {
                com.example.parkmate.utils.map.GeofenceHelper(context).addGeofence("LOC_$insertedId", lat.toDouble(), long.toDouble())
            }
            onSuccess(insertedId)
        }
    }

    fun getLocationById(context: Context, id: Int): Flow<Location?> {
        val db = AppDatabase.getInstance(context)
        return db.locationDao().getLocationByIdFlow(id)
    }

    fun softdeleteLocation(context: Context, id: Int) {
        val db = AppDatabase.getInstance(context)
        viewModelScope.launch {
            db.locationDao().softDeleteLocation(id)
            com.example.parkmate.utils.map.GeofenceHelper(context).removeGeofence("LOC_$id")
        }
    }

    fun updateLocation(
        context: Context,
        id: Int,
        name: String,
        lat: Float,
        long: Float,
        address: String,
        isTemp: Boolean = false
    ) {
        val db = AppDatabase.getInstance(context)
        viewModelScope.launch {
            db.locationDao().updateLocation(
                Location(
                    id = id,
                    name = name,
                    lat = lat,
                    long = long,
                    address = address,
                    isTemp = isTemp
                )
            )
        }
    }
}