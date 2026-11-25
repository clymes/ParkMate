package com.example.parkmate.ui.view.vehicle

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.parkmate.model.VehicleType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleTypeDropdown(
    selectedType: VehicleType?,
    onTypeSelected: (VehicleType?) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tipo veicolo",
    enabled: Boolean = true,
    canDeselect: Boolean = false,
) {
    var expanded by remember { mutableStateOf(value = false) }
    val displayText = selectedType?.displayName ?: if (canDeselect) "Nessuno" else ""

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = {
            if (enabled) {
                expanded = !expanded
            }
        },
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            leadingIcon = selectedType?.let { type ->
                {
                    Icon(
                        imageVector = type.icon,
                        contentDescription = type.displayName,
                    )
                }
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )

        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
        ) {
            if (canDeselect) {
                DropdownMenuItem(
                    text = { Text("Nessuno") },
                    onClick = {
                        onTypeSelected(null)
                        expanded = false
                    },
                )
            }

            // lista effettiva veicoli
            VehicleType.entries.forEach { vehicleType ->
                DropdownMenuItem(
                    text = { Text(vehicleType.displayName) },
                    leadingIcon = {
                        Icon(
                            imageVector = vehicleType.icon,
                            contentDescription = vehicleType.displayName,
                        )
                    },
                    onClick = {
                        onTypeSelected(vehicleType)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VehicleTypeDropdownPreview() {
    var selectedType by remember { mutableStateOf<VehicleType?>(VehicleType.CAR) }
    VehicleTypeDropdown(
        selectedType = selectedType,
        onTypeSelected = { selectedType = it },
    )
}

@Preview(showBackground = true)
@Composable
fun VehicleTypeDropdownCanDeselectPreview() {
    var selectedType by remember { mutableStateOf<VehicleType?>(VehicleType.MOTORCYCLE) }
    VehicleTypeDropdown(
        selectedType = selectedType,
        onTypeSelected = { selectedType = it },
        canDeselect = true,
    )
}
