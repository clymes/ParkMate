package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.layers.LocationIndicatorLayer
import org.maplibre.compose.location.LocationState
import org.maplibre.compose.location.LocationTrackingEffect
import org.maplibre.compose.map.LocalMapState

@Composable
fun GpsTrackingLayer(
    locationState: LocationState,
    isTracking: Boolean = true
) {
    val currentMapState = checkNotNull(LocalMapState.current)

    LocationIndicatorLayer(
        id = "user",
        locationState = locationState,
    )

    if (isTracking) {
        LocationTrackingEffect(locationState = locationState) {
            currentMapState.animateCamera(
                CameraUpdate(center = this.currentLocation.position, zoom = 15.0)
            )
        }
    }
}
