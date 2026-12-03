package com.example.parkmate.ui.view.data

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.map.MapLibre
import com.example.parkmate.ui.view.history.HistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapView(
    onBackButtonClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val historyItems by viewModel.getHistoryItems(context).collectAsState(initial = emptyList())
    val heatmapLocations = historyItems.mapNotNull { it.location }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Mappa di Calore") },
                navigationIcon = { BackButton(onBackButtonClick = onBackButtonClick) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            MapLibre(
                modifier = Modifier.fillMaxSize(),
                hasGps = true,
                showHeatmap = true,
                heatmapLocations = heatmapLocations
            )
        }
    }
}
