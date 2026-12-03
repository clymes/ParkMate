package com.example.parkmate.ui.view.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.map.MapLibre
import com.example.parkmate.ui.component.Loader
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import android.content.pm.PackageManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.core.content.ContextCompat
import com.example.parkmate.ui.view.location.LocationViewModel
import com.example.parkmate.utils.map.PhotonFeature
import kotlinx.coroutines.delay
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(
    goToVehicleListView: () -> Unit,
    goToLocationListView: () -> Unit,
    goToParkingLocationView: () -> Unit,
    goToActiveParkingsView: (Int) -> Unit,
    goToHistoryListView: () -> Unit,
    goToDataListView: () -> Unit,
    goToSettingsView: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val locationViewModel = remember { LocationViewModel() }

    val activeParkingList by viewModel.getActiveParkings(context).collectAsState(initial = null)

    val locations by viewModel.getAllLocations(context).collectAsState(initial = emptyList())
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PhotonFeature>>(emptyList()) }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var isSelectingSuggestion by remember { mutableStateOf(false) }
    var mapState by remember { mutableStateOf<MapState?>(null) }

    LaunchedEffect(searchQuery) {
        if (isSelectingSuggestion) {
            isSelectingSuggestion = false
            return@LaunchedEffect
        }

        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.length < 3) {
            searchResults = emptyList()
            isDropdownExpanded = false
            return@LaunchedEffect
        }

        delay(400.milliseconds)

        val results = locationViewModel.searchPhotonLocations(trimmedQuery)
        searchResults = results
        isDropdownExpanded = results.isNotEmpty()
    }

    // Gestione permesso per le notifiche e posizione background
    val backgroundPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { _ -> }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            if (fineLocationGranted) {
                com.example.parkmate.utils.map.GeofenceHelper(context).syncGeofences()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        backgroundPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    }
                }
            }
        }
    )

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missingPermissions = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            permissionLauncher.launch(missingPermissions.toTypedArray())
        } else {
            com.example.parkmate.utils.map.GeofenceHelper(context).syncGeofences()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    backgroundPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
            }
        }
    }
    //fine gestione permessi

    // MENU LATERALE
    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RectangleShape,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.80f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    IconButton(
                        onClick = { scope.launch { drawerState.close() } },
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(4.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Chiudi menu"
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationDrawerItem(
                        label = { Text(text = "VEICOLI") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            goToVehicleListView()
                        },
                        shape = RectangleShape
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NavigationDrawerItem(
                        label = { Text(text = "POSIZIONI") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            goToLocationListView()
                        },
                        shape = RectangleShape
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NavigationDrawerItem(
                        label = { Text(text = "CRONOLOGIA") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            goToHistoryListView()
                        },
                        shape = RectangleShape
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NavigationDrawerItem(
                        label = { Text(text = "STATISTICHE") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            goToDataListView()
                        },
                        shape = RectangleShape
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationDrawerItem(
                        label = { Text(text = "IMPOSTAZIONI") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            goToSettingsView()
                        },
                        shape = RectangleShape
                    )
                }
            }
        }
    ) {
        // CONTENUTO PRINCIPALE
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .blur(if (drawerState.isOpen) 8.dp else 0.dp),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("ParkMate") },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(4.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Apri menu"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Loader(
                modifier = Modifier.padding(innerPadding),
                data = activeParkingList,
            ) { parkings ->
                val activeParkingLocations = locations.filter { location -> parkings.any { it.locationId == location.id } }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(8.dp),
                ) {
                    MapLibre(
                        modifier = Modifier
                            .weight(1f),
                        hasGps = true,
                        canReposition = true,
                        showSearchBar = true,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        searchResults = searchResults,
                        isDropdownExpanded = isDropdownExpanded,
                        onClearClick = {
                            searchQuery = ""
                            searchResults = emptyList()
                            isDropdownExpanded = false
                        },
                        onSuggestionSelected = { feature, displayString ->
                            isSelectingSuggestion = true
                            searchQuery = displayString
                            isDropdownExpanded = false
                            searchResults = emptyList()
                            focusManager.clearFocus()

                            val lat = feature.lat
                            val long = feature.long
                            if (lat != null && long != null) {
                                scope.launch {
                                    mapState?.animateCamera(
                                        CameraUpdate(
                                            center = Position(
                                                longitude = long,
                                                latitude = lat
                                            ),
                                            zoom = 15.0
                                        )
                                    )
                                }
                            }
                        },
                        onMapStateInit = { mapState = it },
                        showActiveParkings = true,
                        activeParkings = activeParkingLocations,
                        showSavedLocations = true,
                        savedLocations = locations.filter { loc -> !loc.isTemp && activeParkingLocations.none { it.id == loc.id } },
                        onActiveParkingClick = { locationId ->
                            val parkingIndex = parkings.indexOfFirst { it.locationId == locationId }
                            if (parkingIndex != -1) {
                                goToActiveParkingsView(parkingIndex)
                            }
                        }
                    )

                    if (parkings.isNotEmpty()) {
                        val count = parkings.size
                        val text = if (count == 1) "1 parcheggio" else "$count parcheggi"
                        Spacer(modifier = Modifier.height(16.dp))
                        PrimaryButton(
                            text = text,
                            onClick = { goToActiveParkingsView(0) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryButton(
                        text = "Parcheggia",
                        onClick = goToParkingLocationView,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun HomeViewPreview() {
    HomeView(
        goToVehicleListView = {},
        goToLocationListView = {},
        goToParkingLocationView = {},
        goToActiveParkingsView = { _ -> },
        goToHistoryListView = {},
        goToDataListView = {},
        goToSettingsView = {}
    )
}