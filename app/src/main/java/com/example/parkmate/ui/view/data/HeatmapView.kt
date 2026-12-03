package com.example.parkmate.ui.view.data

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.map.MapLibre
import com.example.parkmate.ui.view.history.HistoryViewModel
import com.example.parkmate.ui.view.location.LocationViewModel
import com.example.parkmate.utils.map.PhotonFeature
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.parkmate.ui.component.Loader
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapView(
    onBackButtonClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val locationViewModel = remember { LocationViewModel() }

    val historyItems by viewModel.getHistoryItems(context).collectAsState(initial = null)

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

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Mappa di Calore") },
                navigationIcon = { BackButton(onBackButtonClick = onBackButtonClick) }
            )
        }
    ) { innerPadding ->
        Loader(
            modifier = Modifier.padding(innerPadding),
            data = historyItems,
        ) { items ->
            val heatmapLocations = items.mapNotNull { it.location }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                MapLibre(
                    modifier = Modifier.fillMaxSize(),
                    hasGps = true,
                    canReposition = true,
                    showHeatmap = true,
                    heatmapLocations = heatmapLocations,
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
                    onMapStateInit = { mapState = it }
                )
            }
        }
    }
}
