package com.example.parkmate.utils.map

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.utils.ParkingNotifier
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcast : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        if (geofencingEvent == null || geofencingEvent.hasError()) {
            Log.e("GeofenceBroadcast", "Error reading GeofencingEvent")
            return
        }

        if (geofencingEvent.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            val triggeringGeofences = geofencingEvent.triggeringGeofences
            if (triggeringGeofences.isNullOrEmpty()) return

            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getInstance(context)
                val activeParkings = db.parkingDao().getActiveParkings(System.currentTimeMillis())

                for (geofence in triggeringGeofences) {
                    val id = geofence.requestId

                    if (activeParkings.isNotEmpty()) {
                        if (id.startsWith("PARK_")) {
                            val parkingId = id.removePrefix("PARK_").toIntOrNull()
                            if (parkingId != null) {
                                ParkingNotifier.stopParkingNotification(context, parkingId)
                            }
                        }
                    } else {
                        if (id.startsWith("LOC_")) {
                            val locationId = id.removePrefix("LOC_").toIntOrNull()
                            if (locationId != null) {
                                val location = db.locationDao().getLocationById(locationId)
                                if (location != null && !location.isDeleted && !location.isTemp) {
                                    ParkingNotifier.startParkingNotification(context, location.name, locationId)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
