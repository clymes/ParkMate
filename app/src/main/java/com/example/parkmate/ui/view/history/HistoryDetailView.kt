package com.example.parkmate.ui.view.history

import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.ExpandableImage
import com.example.parkmate.ui.component.SliderCarousel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailView(
    parkingId: Int,
    onBackButtonClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val historyItem by viewModel.getHistoryItemById(context, parkingId).collectAsState(initial = null)

    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    var selectedImageBitmaps by remember { mutableStateOf<List<ImageBitmap>>(emptyList()) }

    LaunchedEffect(historyItem) {
        val item = historyItem ?: return@LaunchedEffect
        val imageUriString = item.parking.imageUri ?: ""
        
        if (imageUriString.isNotBlank()) {
            val bitmaps = withContext(Dispatchers.IO) {
                val list = mutableListOf<ImageBitmap>()
                val uris = imageUriString.split(",")
                for (uriString in uris) {
                    if (uriString.isNotBlank()) {
                        try {
                            val uri = Uri.parse(uriString.trim())
                            val source = ImageDecoder.createSource(context.contentResolver, uri)
                            val bitmap = ImageDecoder.decodeBitmap(source)
                            list.add(bitmap.asImageBitmap())
                        } catch (t: Throwable) {
                            t.printStackTrace()
                        }
                    }
                }
                list
            }
            selectedImageBitmaps = bitmaps
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Dettagli Parcheggio") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
            )
        },
    ) { innerPadding ->
        if (historyItem == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val item = historyItem!!
            val startDateStr = dateFormat.format(Date(item.parking.startTimestamp))
            val endDateStr = item.parking.endTimestamp?.let { dateFormat.format(Date(it)) } ?: "In corso"
            val rateStr = item.parking.hourlyRate?.let { "€ $it/h" } ?: "nessuno"
            val notesStr = item.parking.notes.ifBlank { "nessuna" }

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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryItem(label = "Tipo Parcheggio", value = item.parking.parkingType)
                    SummaryItem(label = "Veicolo", value = item.vehicleName)
                    SummaryItem(label = "Indirizzo", value = item.locationAddress)
                    SummaryItem(label = "Data inizio", value = startDateStr)
                    SummaryItem(label = "Data fine", value = endDateStr)
                    SummaryItem(label = "Tariffa oraria", value = rateStr)
                    SummaryItem(label = "Note", value = notesStr)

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
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
