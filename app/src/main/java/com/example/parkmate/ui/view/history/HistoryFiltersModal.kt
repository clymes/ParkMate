package com.example.parkmate.ui.view.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.ParkingType
import com.example.parkmate.model.VehicleType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryFiltersModal(
    isVisible: Boolean = true,
    onDismiss: () -> Unit = {},
    viewModel: HistoryViewModel? = null,
    onFilterClick: () -> Unit = {},
) {
    if (isVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        var name by remember { mutableStateOf(viewModel?.filterName?.value ?: "") }
        var plate by remember { mutableStateOf(viewModel?.filterPlate?.value ?: "") }
        var selectedVehicleType by remember { mutableStateOf<VehicleType?>(viewModel?.filterVehicleType?.value) }
        var isVehicleTypeDropdownExpanded by remember { mutableStateOf(false) }

        var startDateMillis by remember { mutableStateOf<Long?>(viewModel?.filterStartDate?.value) }
        var endDateMillis by remember { mutableStateOf<Long?>(viewModel?.filterEndDate?.value) }
        var showStartDatePicker by remember { mutableStateOf(false) }
        var showEndDatePicker by remember { mutableStateOf(false) }

        var selectedParkingType by remember { mutableStateOf<ParkingType?>(viewModel?.filterParkingType?.value) }
        var isParkingTypeDropdownExpanded by remember { mutableStateOf(false) }

        var hasNotes by remember { mutableStateOf(viewModel?.filterHasNotes?.value ?: false) }
        var hasImages by remember { mutableStateOf(viewModel?.filterHasImages?.value ?: false) }

        val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
        val startDateText = startDateMillis?.let { dateFormat.format(Date(it)) } ?: ""
        val endDateText = endDateMillis?.let { dateFormat.format(Date(it)) } ?: ""

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Filtra",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Chiudi",
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nome") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = plate,
                            onValueChange = { plate = it },
                            label = { Text("Targa") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    item {
                        ExposedDropdownMenuBox(
                            expanded = isVehicleTypeDropdownExpanded,
                            onExpandedChange = { isVehicleTypeDropdownExpanded = !isVehicleTypeDropdownExpanded },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = selectedVehicleType?.displayName ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo veicolo") },
                                leadingIcon = {
                                    selectedVehicleType?.let {
                                        Icon(
                                            imageVector = it.icon,
                                            contentDescription = it.displayName,
                                        )
                                    }
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = isVehicleTypeDropdownExpanded)
                                },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )

                            ExposedDropdownMenu(
                                expanded = isVehicleTypeDropdownExpanded,
                                onDismissRequest = { isVehicleTypeDropdownExpanded = false },
                            ) {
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
                                            selectedVehicleType = vehicleType
                                            isVehicleTypeDropdownExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = startDateText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Data inizio") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Seleziona Data Inizio",
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showStartDatePicker = true },
                            )
                        }
                    }

                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = endDateText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Data fine") },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Seleziona Data Fine",
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { showEndDatePicker = true },
                            )
                        }
                    }

                    item {
                        ExposedDropdownMenuBox(
                            expanded = isParkingTypeDropdownExpanded,
                            onExpandedChange = { isParkingTypeDropdownExpanded = !isParkingTypeDropdownExpanded },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = selectedParkingType?.displayName ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Tipo parcheggio") },
                                leadingIcon = {
                                    selectedParkingType?.let {
                                        Icon(
                                            imageVector = it.icon,
                                            contentDescription = it.displayName,
                                        )
                                    }
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = isParkingTypeDropdownExpanded)
                                },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )

                            ExposedDropdownMenu(
                                expanded = isParkingTypeDropdownExpanded,
                                onDismissRequest = { isParkingTypeDropdownExpanded = false },
                            ) {
                                ParkingType.entries.forEach { parkingType ->
                                    DropdownMenuItem(
                                        text = { Text(parkingType.displayName) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = parkingType.icon,
                                                contentDescription = parkingType.displayName,
                                            )
                                        },
                                        onClick = {
                                            selectedParkingType = parkingType
                                            isParkingTypeDropdownExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { hasNotes = !hasNotes }
                                .padding(vertical = 4.dp),
                        ) {
                            Checkbox(
                                checked = hasNotes,
                                onCheckedChange = { hasNotes = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Ha note")
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { hasImages = !hasImages }
                                .padding(vertical = 4.dp),
                        ) {
                            Checkbox(
                                checked = hasImages,
                                onCheckedChange = { hasImages = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Ha immagini")
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                name = ""
                                plate = ""
                                selectedVehicleType = null
                                startDateMillis = null
                                endDateMillis = null
                                selectedParkingType = null
                                hasNotes = false
                                hasImages = false
                                viewModel?.setFilters(
                                    name = null,
                                    plate = null,
                                    vehicleType = null,
                                    startDate = null,
                                    endDate = null,
                                    parkingType = null,
                                    hasNotes = false,
                                    hasImages = false
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Resetta")
                        }
                        
                        Button(
                            onClick = {
                                viewModel?.setFilters(
                                    name = name,
                                    plate = plate,
                                    vehicleType = selectedVehicleType,
                                    startDate = startDateMillis,
                                    endDate = endDateMillis,
                                    parkingType = selectedParkingType,
                                    hasNotes = hasNotes,
                                    hasImages = hasImages
                                )
                                onFilterClick()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Filtra")
                        }
                    }
                }
            }
        }

        if (showStartDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = startDateMillis ?: System.currentTimeMillis(),
            )
            DatePickerDialog(
                onDismissRequest = { showStartDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            startDateMillis = datePickerState.selectedDateMillis
                            showStartDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showStartDatePicker = false }) {
                        Text("Annulla")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showEndDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = endDateMillis ?: System.currentTimeMillis(),
            )
            DatePickerDialog(
                onDismissRequest = { showEndDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            endDateMillis = datePickerState.selectedDateMillis
                            showEndDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEndDatePicker = false }) {
                        Text("Annulla")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryFiltersModalPreview() {
    HistoryFiltersModal(
        isVisible = true,
        onDismiss = {},
        onFilterClick = {},
    )
}
