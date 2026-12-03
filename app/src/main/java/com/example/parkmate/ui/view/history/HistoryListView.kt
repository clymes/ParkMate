package com.example.parkmate.ui.view.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.Loader
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryListView(
    onBackButtonClick: () -> Unit,
    goToHistoryDetailView: (Int) -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val historyItems by viewModel.getHistoryItems(context).collectAsState(initial = null)
    val filters by viewModel.filters.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    var showHistoryFiltersModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Cronologia") },
                navigationIcon = {
                    BackButton(onBackButtonClick = onBackButtonClick)
                },
                actions = {
                    IconButton(onClick = { showHistoryFiltersModal = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filtra"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Loader(
            modifier = Modifier.padding(innerPadding),
            data = historyItems,
        ) { items ->
            val activeFilterCount = filters.activeFilterCount
            val resultsText = buildString {
                val n = items.size
                append(if (n == 1) "1 risultato" else "$n risultati")
                if (activeFilterCount > 0) {
                    append(" (${if (activeFilterCount == 1) "1 filtro" else "$activeFilterCount filtri"})")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = resultsText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Nessun parcheggio nello storico", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { goToHistoryDetailView(item.parking.id) },
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = item.vehicle?.name ?: "Veicolo non disponibile",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.location?.address ?: "Indirizzo non disponibile",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        val startString = dateFormat.format(Date(item.parking.startTimestamp))
                                        val endString = item.parking.endTimestamp?.let {
                                            dateFormat.format(Date(it))
                                        } ?: "In corso"

                                        Text(
                                            text = "Inizio: $startString",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "Fine: $endString",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Vai al dettaglio",
                                    )
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        // modal filtri
        if (showHistoryFiltersModal) {
            HistoryFiltersModal(
                isVisible = showHistoryFiltersModal,
                onDismiss = { showHistoryFiltersModal = false },
                viewModel = viewModel,
                onFilterClick = { showHistoryFiltersModal = false }
            )
        }
    }
}
