package com.example.parkmate.model

import com.example.parkmate.utils.map.PhotonFeature
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MapState

data class MapLibreParams(
    val hasGps: Boolean = false,
    val showSavedLocations: Boolean = false,
    val showActiveParkings: Boolean = false,
    val showSearchBar: Boolean = false,
    val canReposition: Boolean = false,
    val showCenteredPointer: Boolean = false,
    val canPan: Boolean = true,
    val showHeatmap: Boolean = false,
    
    val savedLocations: List<Location> = emptyList(),
    val activeParkings: List<Location> = emptyList(),
    val heatmapLocations: List<Location> = emptyList(),
    
    val searchQuery: String = "",
    val onSearchQueryChange: (String) -> Unit = {},
    val searchResults: List<PhotonFeature> = emptyList(),
    val isDropdownExpanded: Boolean = false,
    val onClearClick: () -> Unit = {},
    val onSuggestionSelected: (PhotonFeature, String) -> Unit = { _, _ -> },
    
    val initialCameraPosition: CameraPosition = CameraPosition(zoom = 15.0),
    val onMapStateInit: (MapState) -> Unit = {},
    val onActiveParkingClick: (Int) -> Unit = {}
)
