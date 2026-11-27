package com.example.parkmate.ui.component.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import com.example.parkmate.ui.component.map.layers.ActiveParkingsLayer
import com.example.parkmate.ui.component.map.layers.GpsTrackingLayer
import com.example.parkmate.ui.component.map.layers.HeatmapLayer
import com.example.parkmate.ui.component.map.layers.SavedLocationsLayer
import com.example.parkmate.ui.component.map.overlays.CenteredPointerOverlay
import com.example.parkmate.ui.component.map.overlays.RepositionOverlay
import com.example.parkmate.ui.component.map.overlays.SearchBarOverlay
import com.example.parkmate.utils.PhotonFeature
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.location.rememberDefaultHeadingProvider
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberLocationState
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle

@Composable
fun MapLibre(
    modifier: Modifier = Modifier,

    // Condizioni
    hasGps: Boolean = false,
    showSavedLocations: Boolean = false,
    showActiveParkings: Boolean = false,
    showSearchBar: Boolean = false,
    canReposition: Boolean = false,
    showCenteredPointer: Boolean = false,
    canPan: Boolean = true,
    showHeatmap: Boolean = false,
    
    // Data
    savedLocations: List<Location> = emptyList(),
    activeParkings: List<Location> = emptyList(),
    heatmapLocations: List<Location> = emptyList(),
    
    // Searchbar
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    searchResults: List<PhotonFeature> = emptyList(),
    isDropdownExpanded: Boolean = false,
    onClearClick: () -> Unit = {},
    onSuggestionSelected: (PhotonFeature, String) -> Unit = { _, _ -> },
    
    // Callbacks e stati
    initialCameraPosition: CameraPosition = CameraPosition(zoom = 15.0),
    onMapStateInit: (MapState) -> Unit = {}
) {
    val locationProvider = rememberDefaultLocationProvider()
    val headingProvider = rememberDefaultHeadingProvider()
    val scope = rememberCoroutineScope()

    val locationState = rememberLocationState(
        provider = locationProvider,
        headingProvider = headingProvider,
    )

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/bright"),
        initialCameraPosition = initialCameraPosition
    ) {
        if (showActiveParkings) {
            ActiveParkingsLayer(activeParkings = activeParkings)
        }
        
        if (showSavedLocations) {
            SavedLocationsLayer(savedLocations = savedLocations)
        }
        
        if (showHeatmap) {
            HeatmapLayer(locations = heatmapLocations)
        }

        if (hasGps) {
            GpsTrackingLayer(locationState = locationState, isTracking = hasGps)
        }
    }

    LaunchedEffect(mapState) {
        onMapStateInit(mapState)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
    ) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
            interactions = if (canPan) MapInteractions.Standard else MapInteractions.None,
            overlay = {}
        )

        CenteredPointerOverlay(show = showCenteredPointer)

        SearchBarOverlay(
            show = showSearchBar,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            searchResults = searchResults,
            isDropdownExpanded = isDropdownExpanded,
            onClearClick = onClearClick,
            onSuggestionSelected = onSuggestionSelected
        )

        RepositionOverlay(
            show = canReposition,
            onClick = {
                locationState.lastLocation?.let { userLocation ->
                    scope.launch {
                        mapState.animateCamera(
                            CameraUpdate(center = userLocation.position, zoom = 15.0)
                        )
                    }
                }
            }
        )
    }
}
