package com.example.parkmate.ui.view.parking

import android.graphics.ImageDecoder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.parkmate.model.ParkingType
import com.example.parkmate.utils.ParkingHelper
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.parkmate.model.Location
import com.example.parkmate.model.Parking
import com.example.parkmate.model.Vehicle
import com.example.parkmate.ui.component.DetailButton
import com.example.parkmate.ui.component.ExpandableImage
import com.example.parkmate.ui.component.LocationItem
import com.example.parkmate.ui.component.SliderCarousel
import com.example.parkmate.ui.component.VehicleItem
import com.example.parkmate.ui.navigation.LocalNavController
import com.example.parkmate.ui.navigation.LocationDetailRoute
import com.example.parkmate.ui.navigation.VehicleDetailRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParkingSummaryCard(
    parking: Parking,
    vehicle: Vehicle?,
    location: Location?,
    modifier: Modifier = Modifier,
    realTime: Boolean = false,
    actionButton: @Composable (() -> Unit)? = null
) {
    val imageUris = remember(parking.imageUri) {
        parking.imageUri?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
    }
    
    ParkingSummaryCard(
        parkingType = parking.parkingType,
        vehicle = vehicle,
        location = location,
        startTimestamp = parking.startTimestamp,
        endTimestamp = parking.endTimestamp,
        hourlyRate = parking.hourlyRate,
        notes = parking.notes,
        imageUris = imageUris,
        modifier = modifier,
        realTime = realTime,
        actionButton = actionButton
    )
}

@Composable
fun ParkingSummaryCard(
    parkingType: String?,
    vehicle: Vehicle?,
    location: Location?,
    startTimestamp: Long,
    endTimestamp: Long?,
    hourlyRate: Double?,
    notes: String?,
    imageUris: List<String>,
    modifier: Modifier = Modifier,
    realTime: Boolean = false,
    actionButton: @Composable (() -> Unit)? = null
) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val formattedStartDate = if (startTimestamp > 0L) {
        dateFormat.format(Date(startTimestamp))
    } else {
        "N/A"
    }

    val formattedEndDate = if (endTimestamp != null && endTimestamp > 0L) {
        dateFormat.format(Date(endTimestamp))
    } else {
        "Nessuna"
    }

    val formattedHourlyRate = if (hourlyRate != null) {
        String.format(Locale.ITALIAN, "%.2f€/h", hourlyRate)
    } else {
        "Nessuna"
    }

    val formattedNotes = if (!notes.isNullOrBlank()) {
        notes
    } else {
        "Nessuna"
    }

    var selectedImageBitmaps by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }

    LaunchedEffect(imageUris) {
        if (imageUris.isNotEmpty()) {
            val bitmaps = withContext(Dispatchers.IO) {
                val list = mutableListOf<ImageBitmap>()
                for (uriString in imageUris) {
                    try {
                        val uri = uriString.toUri()
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        val bitmap = ImageDecoder.decodeBitmap(source)
                        list.add(bitmap.asImageBitmap())
                    } catch (t: Throwable) {
                        t.printStackTrace()
                    }
                }
                list
            }
            selectedImageBitmaps = bitmaps
        } else {
            selectedImageBitmaps = emptyList()
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Parcheggio ")
                                withStyle(
                                    SpanStyle(fontWeight = FontWeight.Bold)
                                ) {
                                    append(if (!parkingType.isNullOrBlank()) parkingType else "N/A")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val typeEnum = ParkingType.fromString(parkingType)
                        when (typeEnum) {
                            ParkingType.FREE -> {
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                                )
                            }
                            ParkingType.HOURLY_PAID -> {
                                val costText = if (realTime) {
                                    val liveCost = ParkingHelper.getCostCompose(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp,
                                        hourlyRate = hourlyRate?.toFloat() ?: 0f
                                    )
                                    String.format(Locale.ITALIAN, "%.2f€", liveCost)
                                } else {
                                    ParkingHelper.getFixedCost(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp,
                                        hourlyRate = hourlyRate?.toFloat() ?: 0f
                                    )
                                }
                                Text(
                                    text = costText,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                            }
                            ParkingType.FIXED -> {
                                val remainingTimeText = if (realTime) {
                                    ParkingHelper.getRemainingTimeCompose(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp
                                    )
                                } else {
                                    ParkingHelper.getFixedRemainingTime(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp
                                    )
                                }
                                Text(
                                    text = remainingTimeText,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        if (typeEnum == ParkingType.HOURLY_PAID || hourlyRate != null) {
                            Text(
                                text = "Tariffa oraria: $formattedHourlyRate",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(
                            text = "Inizio: $formattedStartDate",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Fine: $formattedEndDate",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (vehicle != null) {
                    VehicleItem(
                        vehicle = vehicle, 
                        onVehicleDetailClick = { navController.navigate(VehicleDetailRoute(vehicle.id)) }
                    )
                } else {
                    DetailButton(
                        title = "Non disponibile",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        subtitle = "Veicolo non trovato",
                        onClick = {},
                        enabled = false
                    )
                }

                if (location != null) {
                    LocationItem(
                        location = location, 
                        onLocationClick = { navController.navigate(LocationDetailRoute(location.id)) }
                    )
                } else {
                    DetailButton(
                        title = "Posizione",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        subtitle = "Posizione non trovata",
                        onClick = {},
                        enabled = false
                    )
                }

                SummaryItem(label = "Note", value = formattedNotes)

                if (selectedImageBitmaps.isNotEmpty()) {
                    Text(
                        text = "Foto",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )

                    SliderCarousel(
                        items = selectedImageBitmaps,
                        itemQuantity = 5,
                        showAddButton = false,
                        modifier = Modifier.fillMaxWidth()
                    ) { bitmap ->
                        ExpandableImage(
                            bitmap = bitmap,
                            contentDescription = "Foto salvata",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    SummaryItem(label = "Foto", value = "Nessuna")
                }
            }

            if (actionButton != null) {
                Spacer(modifier = Modifier.height(16.dp))
                actionButton()
            }
        }
    }
}

@Composable
fun SummaryItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
