package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.parkmate.model.Location

@Composable
fun SavedLocationsLayer(
    savedLocations: List<Location>,
    onLocationClick: ((Int) -> Unit)? = null
) {
    BaseLocationsLayer(
        id = "saved_locations_layer",
        locations = savedLocations,
        color = Color.Gray,
        onLocationClick = onLocationClick
    )
}
