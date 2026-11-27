package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

@Composable
fun ActiveParkingsLayer(activeParkings: List<Location>) {
    if (activeParkings.isEmpty()) return

    val featuresJson = activeParkings.joinToString(",") { loc ->
        """
        {
          "type": "Feature",
          "geometry": {
            "type": "Point",
            "coordinates": [${loc.long}, ${loc.lat}]
          }
        }
        """.trimIndent()
    }
    val geoJson = """{"type":"FeatureCollection","features":[$featuresJson]}"""

    val source = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(geoJson)
    )

    CircleLayer(
        id = "active_parkings_layer",
        source = source,
        color = const(Color.Red),
        radius = const(8.dp),
        strokeColor = const(Color.White),
        strokeWidth = const(2.dp)
    )
}
