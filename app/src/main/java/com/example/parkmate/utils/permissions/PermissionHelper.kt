package com.example.parkmate.utils.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

object PermissionHelper {

    private const val PREFS_NAME = "permission_prefs"

    fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun setPermissionRequested(context: Context, key: String) {
        getPrefs(context).edit().putBoolean(key, true).apply()
    }

    fun hasPermissionBeenRequested(context: Context, key: String): Boolean {
        return getPrefs(context).getBoolean(key, false)
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }

    @Composable
    fun PermissionRequestEffect(onPermissionsGranted: () -> Unit = {}) {
        val context = LocalContext.current
        
        val backgroundLocationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ ->
            GpsHelper.markBackgroundLocationRequested(context)
            onPermissionsGranted()
        }

        val notificationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ ->
            NotificationHelper.markNotificationRequested(context)
            if (GpsHelper.hasLocationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (!GpsHelper.hasBackgroundLocationPermission(context)) {
                    backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                } else {
                    onPermissionsGranted()
                }
            } else {
                onPermissionsGranted()
            }
        }

        val locationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { _ ->
            GpsHelper.markLocationRequested(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (!NotificationHelper.hasNotificationPermission(context)) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    if (GpsHelper.hasLocationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        if (!GpsHelper.hasBackgroundLocationPermission(context)) {
                            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        } else {
                            onPermissionsGranted()
                        }
                    } else {
                        onPermissionsGranted()
                    }
                }
            } else {
                if (GpsHelper.hasLocationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (!GpsHelper.hasBackgroundLocationPermission(context)) {
                        backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    } else {
                        onPermissionsGranted()
                    }
                } else {
                    onPermissionsGranted()
                }
            }
        }

        LaunchedEffect(Unit) {
            val needsLocation = !GpsHelper.hasLocationPermission(context)
            val needsNotification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                !NotificationHelper.hasNotificationPermission(context)
            } else {
                false
            }

            if (needsLocation) {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else if (needsNotification) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                if (GpsHelper.hasLocationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (!GpsHelper.hasBackgroundLocationPermission(context)) {
                        backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    } else {
                        onPermissionsGranted()
                    }
                } else {
                    onPermissionsGranted()
                }
            }
        }
    }
}
