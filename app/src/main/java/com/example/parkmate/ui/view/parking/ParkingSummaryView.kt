package com.example.parkmate.ui.view.parking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkmate.ui.component.BackButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingSummaryView(
    onBackButtonClick: () -> Unit,
    onNextButtonClick: () -> Unit = {},
    viewModel: ParkingViewModel,
) {
    val context = LocalContext.current
    val vehicle by viewModel.selectedVehicle.collectAsState()
    val location by viewModel.selectedLocation.collectAsState()
    val parkingType by viewModel.selectedParkingType.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Riepilogo Parcheggio") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ParkingSummaryCard(
                parkingType = parkingType?.displayName,
                vehicle = vehicle,
                location = location,
                startTimestamp = viewModel.startTimestamp,
                endTimestamp = viewModel.endTimestamp,
                hourlyRate = viewModel.hourlyRate,
                notes = viewModel.notes,
                imageUris = viewModel.imageUris,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    viewModel.saveParking(context) {
                        onNextButtonClick()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Parcheggia")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ParkingSummaryViewPreview() {
    ParkingSummaryView(
        onBackButtonClick = {},
        viewModel = ParkingViewModel()
    )
}
