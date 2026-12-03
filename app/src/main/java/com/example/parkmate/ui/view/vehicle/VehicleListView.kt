package com.example.parkmate.ui.view.vehicle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.VehicleType
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.DetailButton
import com.example.parkmate.ui.component.Loader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListView(
    onBackButtonClick: () -> Unit,
    goToVehicleAddView: () -> Unit,
    goToVehicleDetailView: (vehicleId: Int) -> Unit,
    viewModel: VehicleViewModel = remember { VehicleViewModel() },
) {
    val context = LocalContext.current
    val vehicleList by viewModel.getAllVehicles(context).collectAsState(initial = null)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Veicoli") },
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
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Loader(
                modifier = Modifier.weight(1f),
                data = vehicleList
            ) { vehicles ->
                val existingVehicleList = vehicles.filter { !it.isDeleted }
                
                if (existingVehicleList.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nessun veicolo salvato.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = existingVehicleList,
                            key = { vehicle -> vehicle.id },
                        ) { vehicle ->
                            val vehicleType = VehicleType.fromString(vehicle.type)
                            DetailButton(
                                title = vehicle.name,
                                icon = vehicleType.icon,
                                subtitle = viewModel.getVehicleSubtitle(vehicle),
                                onClick = { goToVehicleDetailView(vehicle.id) },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = "Aggiungi Veicolo",
                    onClick = goToVehicleAddView,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VehicleListViewPreview() {
    VehicleListView(
        onBackButtonClick = {},
        goToVehicleAddView = {},
        goToVehicleDetailView = {},
    )
}
