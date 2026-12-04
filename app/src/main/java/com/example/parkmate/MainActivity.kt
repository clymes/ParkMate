package com.example.parkmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.parkmate.ui.navigation.AppNavigation
import com.example.parkmate.ui.theme.ParkMateTheme
import com.example.parkmate.utils.permissions.PermissionHelper
import com.example.parkmate.utils.permissions.GpsHelper
import com.example.parkmate.utils.ThemeHelper
import com.example.parkmate.utils.ThemeMode
import com.example.parkmate.utils.map.GeofenceHelper

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ThemeHelper.init(applicationContext)

        setContent {
            val themeMode by ThemeHelper.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            ParkMateTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    PermissionHelper.PermissionRequestEffect(
                        onPermissionsGranted = {
                            if (GpsHelper.hasLocationPermission(applicationContext)) {
                                GeofenceHelper(applicationContext).syncGeofences()
                            }
                        }
                    )
                    AppNavigation(intent = intent)
                }
            }
        }
    }
}
