package com.example.parkmate.ui.view.data

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.DetailButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataListView(
    onBackButtonClick: () -> Unit,
    goToHeatmapView: () -> Unit,
    goToBarchartView: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Statistiche") },
                navigationIcon = { BackButton(onBackButtonClick = onBackButtonClick) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DetailButton(
                title = "Mappa di Calore",
                subtitle = "Visualizza le zone in cui hai parcheggiato di più",
                icon = Icons.Default.Map,
                onClick = goToHeatmapView
            )
            
            DetailButton(
                title = "Grafico a Barre",
                subtitle = "Visualizza le statistiche dei parcheggi nel tempo",
                icon = Icons.Default.BarChart,
                onClick = goToBarchartView
            )
        }
    }
}
