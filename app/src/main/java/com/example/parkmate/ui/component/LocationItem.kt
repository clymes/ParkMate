package com.example.parkmate.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.runtime.Composable
import com.example.parkmate.model.Location

@Composable
fun LocationItem(
    location: Location,
    onLocationClick: () -> Unit,
) {
    DetailButton(
        title = location.name,
        icon = Icons.Default.LocationOn,
        subtitle = location.address,
        onClick = onLocationClick,
    )
}
