package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.HeatmapLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

@Composable
fun HeatmapLayer(locations: List<Location>) {
    if (locations.isEmpty()) return

    val featuresJson = locations.joinToString(",") { loc ->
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

    HeatmapLayer(
        id = "heatmap_layer",
        source = source,
        radius = const(30.dp),
        opacity = const(0.8f),
        weight = const(1f)
    )
}
