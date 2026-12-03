package com.example.parkmate.ui.view.vehicle

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkmate.model.VehicleType
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleAddView(
    onBackButtonClick: () -> Unit,
    onSuccessfulAdd: () -> Unit = {},
) {
    val context = LocalContext.current
    val viewModel = remember { VehicleViewModel() }

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<VehicleType?>(null) }
    var plate by remember { mutableStateOf("") }

    var showCheckInfoModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Aggiungi veicolo") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome veicolo") },
                modifier = Modifier.fillMaxWidth(),
            )

            VehicleTypeDropdown(
                selectedType = selectedType,
                onTypeSelected = { selectedType = it },
            )

            OutlinedTextField(
                value = plate,
                onValueChange = { plate = it },
                label = { Text("Targa") },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Aggiungi Veicolo",
                onClick = {
                    val errorMessage = viewModel.validateVehicle(
                        name = name,
                        type = viewModel.vehicleTypeToString(selectedType),
                        plate = plate,
                    )
                    if (errorMessage != null) {
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    } else {
                        showCheckInfoModal = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        VehicleCheckModal(
            isVisible = showCheckInfoModal,
            onDismiss = { showCheckInfoModal = false },
            onConfirm = {
                showCheckInfoModal = false
                viewModel.addVehicle(
                    context = context,
                    name = name,
                    type = selectedType,
                    plate = plate,
                    onError = { errorMessage ->
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    },
                    onSuccess = { successMessage ->
                        Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
                        onSuccessfulAdd()
                    },
                )
            },
            name = name,
            type = selectedType,
            plate = plate,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun VehicleAddViewPreview() {
    VehicleAddView(
        onBackButtonClick = {},
    )
}
