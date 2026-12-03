package com.example.parkmate.ui.component.map.overlays

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkmate.ui.component.SearchTextInput
import com.example.parkmate.utils.map.PhotonFeature

@Composable
fun BoxScope.SearchBarOverlay(
    show: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<PhotonFeature>,
    isDropdownExpanded: Boolean,
    onClearClick: () -> Unit,
    onSuggestionSelected: (PhotonFeature, String) -> Unit
) {
    if (!show) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .align(Alignment.TopCenter)
    ) {
        SearchTextInput(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholderText = "Cerca indirizzo o luogo...",
            onClearClick = onClearClick,
            modifier = Modifier.fillMaxWidth()
        )

        if (isDropdownExpanded && searchResults.isNotEmpty()) {
            DropdownLocationsOverlay(
                searchResults = searchResults,
                onSuggestionSelected = onSuggestionSelected
            )
        }
    }
}
