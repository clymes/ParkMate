package com.example.parkmate.utils.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object GpsHelper {
    private const val KEY_LOCATION_REQUESTED = "location_requested"
    private const val KEY_BACKGROUND_LOCATION_REQUESTED = "bg_location_requested"

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasBackgroundLocationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun isLocationPermanentlyDenied(context: Context, shouldShowRationale: Boolean): Boolean {
        val isDenied = !hasLocationPermission(context)
        val hasBeenRequested = PermissionHelper.hasPermissionBeenRequested(context, KEY_LOCATION_REQUESTED)
        return isDenied && hasBeenRequested && !shouldShowRationale
    }

    fun markLocationRequested(context: Context) {
        PermissionHelper.setPermissionRequested(context, KEY_LOCATION_REQUESTED)
    }

    fun markBackgroundLocationRequested(context: Context) {
        PermissionHelper.setPermissionRequested(context, KEY_BACKGROUND_LOCATION_REQUESTED)
    }
}
