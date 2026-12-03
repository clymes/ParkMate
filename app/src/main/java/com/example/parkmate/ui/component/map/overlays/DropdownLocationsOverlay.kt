package com.example.parkmate.ui.component.map.overlays

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkmate.utils.map.PhotonFeature

@Composable
fun DropdownLocationsOverlay(
    modifier: Modifier = Modifier,
    searchResults: List<PhotonFeature>,
    onSuggestionSelected: (PhotonFeature, String) -> Unit
) {
    if (searchResults.isEmpty()) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp
    ) {
        LazyColumn {
            itemsIndexed(
                items = searchResults,
            ) { index, feature ->
                val displayString = feature.toDisplayString()
                if (displayString.isNotBlank()) {
                    Text(
                        text = displayString,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSuggestionSelected(feature, displayString) }
                            .padding(16.dp)
                    )
                    if (index < searchResults.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}
