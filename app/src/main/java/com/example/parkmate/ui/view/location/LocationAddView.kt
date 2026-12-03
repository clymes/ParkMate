package com.example.parkmate.ui.view.location

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkmate.utils.map.PhotonFeature
import com.example.parkmate.model.Location
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.map.MapLibre
import com.example.parkmate.utils.map.getAddressFromCoords
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationAddView(
    isTemp: Boolean = false,
    onBackButtonClick: () -> Unit,
    onSuccessfulAdd: (Location?) -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val viewModel = remember { LocationViewModel() }
    val scope = rememberCoroutineScope()

    var isTrackingLocation by remember { mutableStateOf(true) }
    var mapState by remember { mutableStateOf<MapState?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PhotonFeature>>(emptyList()) }
    var isDropdownExpanded by remember { mutableStateOf(false) }
    var isSelectingSuggestion by remember { mutableStateOf(false) }

    var locationName by remember { mutableStateOf(if (isTemp) "Posizione temporanea" else "") }
    var geocodedAddress by remember { mutableStateOf("") }

    var showCheckInfoModal by remember { mutableStateOf(false) }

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

        val results = viewModel.searchPhotonLocations(trimmedQuery)
        searchResults = results
        isDropdownExpanded = results.isNotEmpty()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = if (isTemp) "Posizione temporanea" else "Nuova posizione") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                MapLibre(
                    modifier = Modifier.fillMaxSize(),
                    hasGps = isTrackingLocation,
                    canReposition = true,
                    showCenteredPointer = true,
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
                            isTrackingLocation = false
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
                    onMapStateInit = { mapState = it }
                )
            }
            if (!isTemp) {
                OutlinedTextField(
                    value = locationName,
                    onValueChange = { locationName = it },
                    label = { Text("Nome posizione") },
                    placeholder = { Text("Es. Casa, Lavoro, Parcheggio...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            PrimaryButton(
                text = if (isTemp) "Imposta" else "Aggiungi Posizione",
                onClick = {
                    geocodedAddress = "Caricamento in corso..."

                    val centerLat = mapState?.cameraPosition?.center?.latitude
                    val centerLong = mapState?.cameraPosition?.center?.longitude
                    if (centerLat == null || centerLong == null) return@PrimaryButton

                    scope.launch {
                        val addressString = getAddressFromCoords(context, centerLat, centerLong)
                        geocodedAddress = addressString
                        Log.d("LocationAddView", "Nome: $locationName | Lat: $centerLat, Long: $centerLong | Indirizzo: $addressString")
                    }

                    showCheckInfoModal = true
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LocationCheckModal(
            isVisible = showCheckInfoModal,
            onDismiss = { showCheckInfoModal = false },
            onConfirm = {
                val centerLat = mapState?.cameraPosition?.center?.latitude ?: 0.0
                val centerLong = mapState?.cameraPosition?.center?.longitude ?: 0.0
                viewModel.addLocation(
                    context = context,
                    name = locationName.ifBlank { "Posizione senza nome" },
                    lat = centerLat.toFloat(),
                    long = centerLong.toFloat(),
                    address = geocodedAddress,
                    isTemp = isTemp,
                    onSuccess = { newId ->
                        val newLocation = Location(
                            id = newId.toInt(),
                            name = locationName.ifBlank { "Posizione senza nome" },
                            lat = centerLat.toFloat(),
                            long = centerLong.toFloat(),
                            address = geocodedAddress,
                            isTemp = isTemp
                        )
                        showCheckInfoModal = false
                        onSuccessfulAdd(newLocation)
                    }
                )
            },
            locationName = locationName,
            address = geocodedAddress
        )
    }
}


@Preview(showBackground = true)
@Composable
fun LocationAddViewPreview() {
    LocationAddView(
        onBackButtonClick = {},
    )
}
