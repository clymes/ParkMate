package com.example.parkmate.ui.component.map.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.Location
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

@Composable
fun BaseLocationsLayer(
    id: String,
    locations: List<Location>,
    color: Color,
    radius: Dp = 12.dp,
    strokeColor: Color = Color.White,
    strokeWidth: Dp = 2.dp,
    hitPadding: Dp = 12.dp,
    onLocationClick: ((Int) -> Unit)? = null
) {
    if (locations.isEmpty()) return

    val featuresJson = locations.joinToString(",") { loc ->
        """
        {
          "type": "Feature",
          "properties": {
            "locationId": ${loc.id}
          },
          "geometry": {
            "type": "Point",
            "coordinates": [${loc.long}, ${loc.lat}]
          }
        }
        """.trimIndent()
    }
    
    val geoJson = """{"type":"FeatureCollection","features":[$featuresJson]}"""
    val source = rememberGeoJsonSource(data = GeoJsonData.JsonString(geoJson))

    CircleLayer(
        id = id,
        source = source,
        color = const(color),
        radius = const(radius),
        strokeColor = const(strokeColor),
        strokeWidth = const(strokeWidth),
        hitPadding = hitPadding,
        onClick = { features ->
            if (onLocationClick != null) {
                val feature = features.firstOrNull()
                if (feature != null) {
                    val locationId = feature.properties?.get("locationId")?.jsonPrimitive?.int ?: 0
                    onLocationClick(locationId)
                    ClickResult.Consume
                } else {
                    ClickResult.Pass
                }
            } else {
                ClickResult.Pass
            }
        }
    )
}