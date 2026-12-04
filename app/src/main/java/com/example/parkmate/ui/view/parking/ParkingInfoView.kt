package com.example.parkmate.ui.view.parking

import android.content.Intent

import com.example.parkmate.utils.ImageHelper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.parkmate.model.ParkingType
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.SecondaryButton
import com.example.parkmate.ui.component.CheckInfoModal
import com.example.parkmate.ui.component.ExpandableImage
import com.example.parkmate.ui.component.SliderCarousel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class PickerType {
    NONE, START_DATE, START_TIME, END_DATE, END_TIME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingInfoView(
    parkingType: String = ParkingType.FREE.displayName,
    onBackButtonClick: () -> Unit,
    onNextButtonClick: () -> Unit,
    viewModel: ParkingViewModel
) {
    val parking = ParkingType.fromString(parkingType)
    var hourlyRate by remember {
        mutableStateOf(viewModel.hourlyRate?.let { if (it > 0) it.toString() else "" } ?: "")
    }
    var note by remember { mutableStateOf(viewModel.notes) }

    var selectedStartTimestamp by remember {
        mutableStateOf(if (viewModel.startTimestamp > 0L) viewModel.startTimestamp else System.currentTimeMillis())
    }
    var selectedEndTimestamp by remember {
        mutableStateOf(viewModel.endTimestamp)
    }

    var tempDateMillis by remember { mutableStateOf<Long?>(null) }

    // galleria foto
    val context = LocalContext.current
    var selectedImageUris by remember {
        mutableStateOf<List<Uri>>(viewModel.imageUris.map { it.toUri() })
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            for (uri in uris) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (t: Throwable) {
                    t.printStackTrace()
                }
            }
            selectedImageUris = (selectedImageUris + uris).distinct().take(5)
        }
    }

    var activePicker by remember { mutableStateOf(PickerType.NONE) }
    var showPhotoModal by remember { mutableStateOf(false) }

    var selectedImageBitmaps by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }

    LaunchedEffect(selectedImageUris) {
        val bitmaps = withContext(Dispatchers.IO) {
            ImageHelper.loadBitmapsFromPaths(context, selectedImageUris.map { it.toString() })
        }
        selectedImageBitmaps = bitmaps
    }

    val startDateTimeText = formatDateTime(selectedStartTimestamp)
    val endDateTimeText = formatDateTime(selectedEndTimestamp)

    val isStartDateValid = selectedStartTimestamp > 0L
    val isEndDateValid = !parking.requiresEndTime || (selectedEndTimestamp != null && selectedEndTimestamp!! > 0L)
    val isHourlyRateValid = !parking.hasHourlyRate || hourlyRate.isNotBlank()

    val isFormValid = isStartDateValid && isEndDateValid && isHourlyRateValid

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Informazioni parcheggio") },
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Data e Ora Inizio obbligatorio per tutte le tipologie
                OutlinedTextField(
                    value = startDateTimeText,
                    onValueChange = {},
                    label = { Text("Data e Ora Inizio *") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activePicker = PickerType.START_DATE },
                    trailingIcon = {
                        IconButton(onClick = { activePicker = PickerType.START_DATE }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Seleziona Data e Ora Inizio")
                        }
                    }
                )

                if (parking.hasHourlyRate) {
                    OutlinedTextField(
                        value = hourlyRate,
                        onValueChange = { hourlyRate = it },
                        label = { Text("Tariffa oraria (€)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val isEndTimeRequired = parking.requiresEndTime
                val endTimeLabel = if (isEndTimeRequired) {
                    "Scadenza (Data e Ora) *"
                } else {
                    "Scadenza (Data e Ora) (opzionale)"
                }

                OutlinedTextField(
                    value = endDateTimeText,
                    onValueChange = {},
                    label = { Text(endTimeLabel) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activePicker = PickerType.END_DATE },
                    trailingIcon = {
                        IconButton(onClick = { activePicker = PickerType.END_DATE }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Seleziona Data e Ora Scadenza")
                        }
                    }
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (opzionale)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                Text(
                    text = "Foto (opzionale)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SliderCarousel(
                    items = selectedImageBitmaps,
                    itemQuantity = 5,
                    onAddClick = { showPhotoModal = true },
                    modifier = Modifier.fillMaxWidth()
                ) { bitmap ->
                    val index = selectedImageBitmaps.indexOf(bitmap)
                    ExpandableImage(
                        bitmap = bitmap,
                        contentDescription = "Foto selezionata",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        canDelete = true,
                        onDelete = {
                            if (index >= 0 && index < selectedImageUris.size) {
                                val uriToRemove = selectedImageUris[index]
                                ImageHelper.deleteImages(listOf(uriToRemove.toString()))
                                
                                val mutableUris = selectedImageUris.toMutableList()
                                mutableUris.removeAt(index)
                                selectedImageUris = mutableUris
                            }
                        }
                    )
                }
            }

            PrimaryButton(
                text = "Avanti",
                onClick = {
                    viewModel.startTimestamp = selectedStartTimestamp
                    viewModel.endTimestamp = selectedEndTimestamp
                    viewModel.hourlyRate = hourlyRate.toDoubleOrNull()
                    viewModel.notes = note
                    viewModel.imageUris = selectedImageUris.map { it.toString() }
                    onNextButtonClick()
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    CheckInfoModal(
        isVisible = showPhotoModal,
        onDismiss = { showPhotoModal = false }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Aggiungi foto",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = { showPhotoModal = false },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Fotocamera"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Fotocamera")
                }
            }

            OutlinedButton(
                onClick = {
                    showPhotoModal = false
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Galleria"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Galleria")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    when (activePicker) {
        PickerType.START_DATE -> {
            val initialUtcMillis = remember(selectedStartTimestamp) {
                getUtcDateMillisFromLocalTimestamp(selectedStartTimestamp)
            }
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
            DatePickerDialog(
                onDismissRequest = {
                    activePicker = PickerType.NONE
                    tempDateMillis = null
                },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            tempDateMillis = it
                        }
                        activePicker = PickerType.START_TIME
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("Annulla")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        PickerType.END_DATE -> {
            val baseTimestamp = selectedEndTimestamp ?: selectedStartTimestamp
            val initialUtcMillis = remember(baseTimestamp) {
                getUtcDateMillisFromLocalTimestamp(baseTimestamp)
            }
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
            DatePickerDialog(
                onDismissRequest = {
                    activePicker = PickerType.NONE
                    tempDateMillis = null
                },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            tempDateMillis = it
                        }
                        activePicker = PickerType.END_TIME
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("Annulla")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        PickerType.START_TIME -> {
            val (initialHour, initialMinute) = remember(selectedStartTimestamp) {
                getHourAndMinuteFromLocalTimestamp(selectedStartTimestamp)
            }
            val timePickerState = rememberTimePickerState(
                initialHour = initialHour,
                initialMinute = initialMinute
            )
            AlertDialog(
                onDismissRequest = {
                    activePicker = PickerType.NONE
                    tempDateMillis = null
                },
                confirmButton = {
                    TextButton(onClick = {
                        val baseDateMillis = tempDateMillis ?: getUtcDateMillisFromLocalTimestamp(selectedStartTimestamp)
                        selectedStartTimestamp = combineDateAndTime(
                            baseDateMillis,
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("Annulla")
                    }
                },
                text = {
                    TimePicker(state = timePickerState)
                }
            )
        }
        PickerType.END_TIME -> {
            val baseTimestamp = selectedEndTimestamp ?: selectedStartTimestamp
            val (initialHour, initialMinute) = remember(baseTimestamp) {
                getHourAndMinuteFromLocalTimestamp(baseTimestamp)
            }
            val timePickerState = rememberTimePickerState(
                initialHour = initialHour,
                initialMinute = initialMinute
            )
            AlertDialog(
                onDismissRequest = {
                    activePicker = PickerType.NONE
                    tempDateMillis = null
                },
                confirmButton = {
                    TextButton(onClick = {
                        val baseDateMillis = tempDateMillis ?: getUtcDateMillisFromLocalTimestamp(baseTimestamp)
                        selectedEndTimestamp = combineDateAndTime(
                            baseDateMillis,
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activePicker = PickerType.NONE
                        tempDateMillis = null
                    }) {
                        Text("Annulla")
                    }
                },
                text = {
                    TimePicker(state = timePickerState)
                }
            )
        }
        PickerType.NONE -> {}
    }
}

private fun getUtcDateMillisFromLocalTimestamp(localTimestamp: Long): Long {
    val localCal = Calendar.getInstance().apply {
        timeInMillis = localTimestamp
    }
    val year = localCal.get(Calendar.YEAR)
    val month = localCal.get(Calendar.MONTH)
    val day = localCal.get(Calendar.DAY_OF_MONTH)

    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
    }
    return utcCal.timeInMillis
}

private fun combineDateAndTime(utcDateMillis: Long, hour: Int, minute: Int): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcDateMillis
    }
    val year = utcCal.get(Calendar.YEAR)
    val month = utcCal.get(Calendar.MONTH)
    val day = utcCal.get(Calendar.DAY_OF_MONTH)

    val localCal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return localCal.timeInMillis
}

private fun getHourAndMinuteFromLocalTimestamp(localTimestamp: Long): Pair<Int, Int> {
    val cal = Calendar.getInstance().apply {
        timeInMillis = localTimestamp
    }
    return Pair(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
}

private fun formatDateTime(timestamp: Long?): String {
    if (timestamp == null || timestamp <= 0L) {
        return ""
    }
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
fun ParkingInfoViewPreview() {
    val viewModel = remember { ParkingViewModel() }
    ParkingInfoView(
        onBackButtonClick = {},
        onNextButtonClick = {},
        viewModel = viewModel
    )
}
