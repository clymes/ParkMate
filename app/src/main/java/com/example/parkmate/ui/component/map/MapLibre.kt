package com.example.parkmate.ui.component.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import com.example.parkmate.model.MapLibreParams
import com.example.parkmate.ui.component.map.layers.ActiveParkingsLayer
import com.example.parkmate.ui.component.map.layers.GpsTrackingLayer
import com.example.parkmate.ui.component.map.layers.HeatmapLayer
import com.example.parkmate.ui.component.map.layers.SavedLocationsLayer
import com.example.parkmate.ui.component.map.overlays.CenteredPointerOverlay
import com.example.parkmate.ui.component.map.overlays.RepositionOverlay
import com.example.parkmate.ui.component.map.overlays.SearchBarOverlay
import com.example.parkmate.utils.map.PhotonFeature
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
import com.example.parkmate.utils.ThemeHelper
import com.example.parkmate.utils.ThemeMode
import com.example.parkmate.utils.permissions.GpsHelper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.isSystemInDarkTheme

val LocalSharedMapLibre = compositionLocalOf<(@Composable (Modifier, MapLibreParams) -> Unit)?> { null }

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
    onMapStateInit: (MapState) -> Unit = {},
    onActiveParkingClick: (Int) -> Unit = {}
) {
    val params = MapLibreParams(
        hasGps = hasGps,
        showSavedLocations = showSavedLocations,
        showActiveParkings = showActiveParkings,
        showSearchBar = showSearchBar,
        canReposition = canReposition,
        showCenteredPointer = showCenteredPointer,
        canPan = canPan,
        showHeatmap = showHeatmap,
        savedLocations = savedLocations,
        activeParkings = activeParkings,
        heatmapLocations = heatmapLocations,
        searchQuery = searchQuery,
        onSearchQueryChange = onSearchQueryChange,
        searchResults = searchResults,
        isDropdownExpanded = isDropdownExpanded,
        onClearClick = onClearClick,
        onSuggestionSelected = onSuggestionSelected,
        initialCameraPosition = initialCameraPosition,
        onMapStateInit = onMapStateInit,
        onActiveParkingClick = onActiveParkingClick
    )

    val sharedMap = LocalSharedMapLibre.current
    if (sharedMap != null) {
        sharedMap(modifier, params)
    } else {
        MapLibreInternal(modifier = modifier, params = params)
    }
}

@Composable
fun MapLibreInternal(
    modifier: Modifier = Modifier,
    params: MapLibreParams
) {
    val locationProvider = rememberDefaultLocationProvider()
    val headingProvider = rememberDefaultHeadingProvider()
    val scope = rememberCoroutineScope()

    val locationState = rememberLocationState(
        provider = locationProvider,
        headingProvider = headingProvider,
    )

    val themeMode by ThemeHelper.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    
    val mapStyleUri = if (isDarkTheme) "asset://map_style_dark.json" else "asset://map_style.json"

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(mapStyleUri),
        initialCameraPosition = params.initialCameraPosition
    ) {
        if (params.showSavedLocations) {
            SavedLocationsLayer(savedLocations = params.savedLocations)
        }
        
        if (params.showActiveParkings) {
            ActiveParkingsLayer(
                activeParkings = params.activeParkings,
                onParkingClick = params.onActiveParkingClick
            )
        }
        
        if (params.showHeatmap) {
            HeatmapLayer(locations = params.heatmapLocations)
        }

        val actuallyHasGps = params.hasGps && GpsHelper.hasLocationPermission(androidx.compose.ui.platform.LocalContext.current)
        if (actuallyHasGps) {
            GpsTrackingLayer(locationState = locationState, isTracking = true)
        }
    }

    LaunchedEffect(params.initialCameraPosition) {
        mapState.animateCamera(
            CameraUpdate(
                center = params.initialCameraPosition.center,
                zoom = params.initialCameraPosition.zoom,
                bearing = params.initialCameraPosition.bearing,
                pitch = params.initialCameraPosition.pitch
            )
        )
    }

    LaunchedEffect(mapState) {
        params.onMapStateInit(mapState)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
    ) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
            interactions = if (params.canPan) MapInteractions.Standard else MapInteractions.None,
            overlay = {}
        )

        CenteredPointerOverlay(show = params.showCenteredPointer)

        SearchBarOverlay(
            show = params.showSearchBar,
            searchQuery = params.searchQuery,
            onSearchQueryChange = params.onSearchQueryChange,
            searchResults = params.searchResults,
            isDropdownExpanded = params.isDropdownExpanded,
            onClearClick = params.onClearClick,
            onSuggestionSelected = params.onSuggestionSelected
        )

        RepositionOverlay(
            show = params.canReposition,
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
