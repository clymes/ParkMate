package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.parkmate.model.Location

@Composable
fun ActiveParkingsLayer(
    activeParkings: List<Location>,
    onParkingClick: (Int) -> Unit = {}
) {
    BaseLocationsLayer(
        id = "active_parkings_layer",
        locations = activeParkings,
        color = Color.Red,
        onLocationClick = onParkingClick
    )
}
