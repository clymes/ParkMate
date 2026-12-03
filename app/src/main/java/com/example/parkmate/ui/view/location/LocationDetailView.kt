package com.example.parkmate.ui.view.location

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.SecondaryButton
import com.example.parkmate.ui.component.Loader
import com.example.parkmate.ui.component.map.MapLibre
import com.example.parkmate.utils.map.PhotonFeature
import com.example.parkmate.utils.map.getAddressFromCoords
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailView(
    locationId: Int,
    onBackButtonClick: () -> Unit,
    onParkClick: (Location) -> Unit = {},
    viewModel: LocationViewModel = remember { LocationViewModel() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val location by viewModel.getLocationById(context, locationId).collectAsState(initial = null)
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showDeleteDialog && location != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Sei sicuro?") },
            text = { Text(text = "Sei sicuro di voler eliminare la posizione ${location!!.name}? Quest'azione è irreversibile") },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annulla")
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = "Elimina",
                    onClick = {
                        viewModel.softdeleteLocation(context, locationId)
                        showDeleteDialog = false
                        onBackButtonClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                )
            }
        )
    }

    if (showEditBottomSheet && location != null) {
        var editName by remember(location) { mutableStateOf(location!!.name) }
        var searchQuery by remember { mutableStateOf("") }
        var searchResults by remember { mutableStateOf<List<PhotonFeature>>(emptyList()) }
        var isDropdownExpanded by remember { mutableStateOf(false) }
        var isSelectingSuggestion by remember { mutableStateOf(false) }
        var isSaving by remember { mutableStateOf(false) }
        var editMapState by remember { mutableStateOf<MapState?>(null) }

        val focusManager = LocalFocusManager.current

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

        ModalBottomSheet(
            onDismissRequest = { showEditBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Modifica Posizione",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Nome posizione") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    MapLibre(
                        modifier = Modifier.fillMaxSize(),
                        hasGps = true,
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
                                scope.launch {
                                    editMapState?.animateCamera(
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
                        initialCameraPosition = CameraPosition(
                            center = Position(location!!.long.toDouble(), location!!.lat.toDouble()),
                            zoom = 15.0
                        ),
                        onMapStateInit = { editMapState = it }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                PrimaryButton(
                    text = if (isSaving) "Salvataggio..." else "Modifica",
                    onClick = {
                        if (isSaving) return@PrimaryButton
                        isSaving = true
                        val centerLat = editMapState?.cameraPosition?.center?.latitude
                        val centerLong = editMapState?.cameraPosition?.center?.longitude
                        if (centerLat == null || centerLong == null) {
                            isSaving = false
                            return@PrimaryButton
                        }

                        scope.launch {
                            val newAddress = getAddressFromCoords(context, centerLat, centerLong)
                            viewModel.updateLocation(
                                context = context,
                                id = location!!.id,
                                name = editName.ifBlank { "Posizione senza nome" },
                                lat = centerLat.toFloat(),
                                long = centerLong.toFloat(),
                                address = newAddress
                            )
                            sheetState.hide()
                            showEditBottomSheet = false
                            isSaving = false
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Dettagli") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
                actions = {
                    if (location != null && !location!!.isDeleted && !location!!.isTemp) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Elimina posizione",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
    ) { innerPadding ->
        Loader(
            modifier = Modifier.padding(innerPadding),
            data = location,
        ) { loc ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                val displayName = loc.name.ifBlank { "Nessun nome" } + if (loc.isDeleted) " (eliminato)" else ""
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                MapLibre(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    showCenteredPointer = true,
                    canPan = false,
                    initialCameraPosition = CameraPosition(
                        center = Position(loc.long.toDouble(), loc.lat.toDouble()),
                        zoom = 15.0
                    )
                )

                if (!loc.isDeleted && !loc.isTemp) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SecondaryButton(
                            text = "Modifica",
                            onClick = { showEditBottomSheet = true },
                            modifier = Modifier.fillMaxWidth()
                        )

                        PrimaryButton(
                            text = "Parcheggia",
                            onClick = { onParkClick(loc) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}


