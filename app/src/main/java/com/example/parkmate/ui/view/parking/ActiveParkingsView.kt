package com.example.parkmate.ui.view.parking

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.padding
import com.example.parkmate.ui.component.PrimaryButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import com.example.parkmate.ui.component.ItemCarousel
import com.example.parkmate.ui.component.Loader
import com.example.parkmate.ui.view.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveParkingsView(
    onBackButtonClick: () -> Unit,
    initialPage: Int = 0,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val activeParkings by viewModel.getActiveParkings(context).collectAsState(initial = null)
    val vehicles by viewModel.getAllVehicles(context).collectAsState(initial = emptyList())
    val locations by viewModel.getAllLocations(context).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Parcheggi Attivi") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
            )
        },
    ) { innerPadding ->
        Loader(
            modifier = Modifier.padding(innerPadding),
            data = activeParkings,
        ) { parkings ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                if (parkings.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nessun parcheggio attivo in questo momento.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    ItemCarousel(
                        items = parkings,
                        modifier = Modifier.fillMaxSize(),
                        initialPage = initialPage
                    ) { parking ->
                        val vehicle = vehicles.find { it.id == parking.vehicleId }
                        val location = locations.find { it.id == parking.locationId }

                        ParkingSummaryCard(
                            parking = parking,
                            vehicle = vehicle,
                            location = location,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            realTime = true,
                            actionButton = {
                                PrimaryButton(
                                    text = "Termina",
                                    onClick = {
                                        viewModel.stopParking(context, parking)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
