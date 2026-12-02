package com.example.parkmate.utils.map

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class GeofenceHelper(private val context: Context) {

    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcast::class.java)
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    fun addGeofence(id: String, lat: Double, long: Double) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val geofence = Geofence.Builder()
            .setRequestId(id)
            .setCircularRegion(lat, long, 200f) // 200 meters radius
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()

        val geofencingRequest = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)?.run {
            addOnSuccessListener {
                Log.d("GeofenceHelper", "Geofence added successfully: $id")
            }
            addOnFailureListener {
                Log.e("GeofenceHelper", "Failed to add geofence: $id", it)
            }
        }
    }

    fun removeGeofence(id: String) {
        geofencingClient.removeGeofences(listOf(id))?.run {
            addOnSuccessListener {
                Log.d("GeofenceHelper", "Geofence removed successfully: $id")
            }
            addOnFailureListener {
                Log.e("GeofenceHelper", "Failed to remove geofence: $id", it)
            }
        }
    }
    
    fun syncGeofences() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        
        CoroutineScope(Dispatchers.IO).launch {
            val db = com.example.parkmate.data.AppDatabase.getInstance(context)
            
            // Sync locations
            db.locationDao().getAllExistingLocations().first().forEach { loc ->
                if (!loc.isTemp && !loc.isDeleted) {
                    addGeofence("LOC_${loc.id}", loc.lat.toDouble(), loc.long.toDouble())
                }
            }
            
            // Sync active parkings
            val activeParkings = db.parkingDao().getActiveParkings(System.currentTimeMillis())
            for (parking in activeParkings) {
                val loc = db.locationDao().getLocationById(parking.locationId)
                if (loc != null) {
                    addGeofence("PARK_${parking.id}", loc.lat.toDouble(), loc.long.toDouble())
                }
            }
        }
    }
}
