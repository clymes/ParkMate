package com.example.parkmate.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.parkmate.model.Vehicle
import com.example.parkmate.model.VehicleType
import com.example.parkmate.ui.view.vehicle.VehicleViewModel

@Composable
fun VehicleItem(
    vehicle: Vehicle,
    enabled: Boolean = true,
    onVehicleDetailClick: () -> Unit,
    viewModel: VehicleViewModel = remember { VehicleViewModel() },
) {
    val vehicleType = VehicleType.fromString(vehicle.type)
    DetailButton(
        title = vehicle.name,
        icon = vehicleType.icon,
        subtitle = viewModel.getVehicleSubtitle(vehicle),
        onClick = onVehicleDetailClick,
        enabled = enabled,
    )
}
