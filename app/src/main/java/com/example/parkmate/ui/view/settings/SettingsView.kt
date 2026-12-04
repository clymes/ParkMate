package com.example.parkmate.ui.view.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.utils.permissions.PermissionHelper
import com.example.parkmate.utils.permissions.NotificationHelper
import com.example.parkmate.utils.permissions.GpsHelper
import com.example.parkmate.utils.ThemeHelper
import com.example.parkmate.utils.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsView(onBackButtonClick: () -> Unit) {
    val context = LocalContext.current
    val currentThemeMode by ThemeHelper.themeMode.collectAsState()
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Impostazioni") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Tema",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            ExposedDropdownMenuBox(
                expanded = isDropdownExpanded,
                onExpandedChange = { isDropdownExpanded = !isDropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = currentThemeMode.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleziona Tema") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    ThemeMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.displayName) },
                            onClick = {
                                ThemeHelper.setThemeMode(context, mode)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Permessi
            Text(
                text = "Permessi",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            var locationGranted by remember { mutableStateOf(GpsHelper.hasLocationPermission(context)) }
            var locationDenied by remember { mutableStateOf(GpsHelper.isLocationPermanentlyDenied(context, false)) }
            var notificationGranted by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
            var notificationDenied by remember { mutableStateOf(NotificationHelper.isNotificationPermanentlyDenied(context, false)) }

            val updatePermissions = {
                locationGranted = GpsHelper.hasLocationPermission(context)
                locationDenied = GpsHelper.isLocationPermanentlyDenied(context, false)
                notificationGranted = NotificationHelper.hasNotificationPermission(context)
                notificationDenied = NotificationHelper.isNotificationPermanentlyDenied(context, false)
            }

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                updatePermissions()
            }

            val locationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { _ ->
                GpsHelper.markLocationRequested(context)
                updatePermissions()
            }

            val notificationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { _ ->
                NotificationHelper.markNotificationRequested(context)
                updatePermissions()
            }

            PermissionSettingItem(
                title = "Posizione (GPS)",
                description = "Necessario per localizzare il veicolo",
                isGranted = locationGranted,
                isPermanentlyDenied = locationDenied,
                onOpenSettings = { PermissionHelper.openAppSettings(context) },
                onRequestPermission = { 
                    locationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            PermissionSettingItem(
                title = "Notifiche",
                description = "Ricevi avvisi sul parcheggio",
                isGranted = notificationGranted,
                isPermanentlyDenied = notificationDenied,
                onOpenSettings = { PermissionHelper.openAppSettings(context) },
                onRequestPermission = { 
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            )
        }
    }
}

@Composable
fun PermissionSettingItem(
    title: String,
    description: String,
    isGranted: Boolean,
    isPermanentlyDenied: Boolean,
    onOpenSettings: () -> Unit,
    onRequestPermission: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Switch(
            checked = isGranted,
            onCheckedChange = {
                if (isGranted) {
                    onOpenSettings()
                } else {
                    if (isPermanentlyDenied) {
                        onOpenSettings()
                    } else {
                        onRequestPermission()
                    }
                }
            }
        )
    }
}