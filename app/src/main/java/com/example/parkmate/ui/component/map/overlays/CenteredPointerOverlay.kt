package com.example.parkmate.ui.component.map.overlays

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BoxScope.CenteredPointerOverlay(show: Boolean) {
    if (show) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Punto selezionato",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.Center)
                .offset(y = (-20).dp)
        )
    }
}
