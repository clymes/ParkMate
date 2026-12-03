package com.example.parkmate.ui.view.data

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.Loader
import com.example.parkmate.ui.view.history.HistoryViewModel
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ChartType {
    COUNT, SPEND
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarchartView(
    onBackButtonClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val context = LocalContext.current
    val historyItems by viewModel.getHistoryItems(context).collectAsState(initial = null)
    var selectedChart by remember { mutableStateOf(ChartType.COUNT) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Grafico a Barre") },
                navigationIcon = { BackButton(onBackButtonClick = onBackButtonClick) }
            )
        }
    ) { innerPadding ->
        Loader(
            modifier = Modifier.padding(innerPadding),
            data = historyItems,
        ) { items ->
            val aggregatedData = remember(items, selectedChart) {
                val now = System.currentTimeMillis()
                val zoneId = ZoneId.systemDefault()
                
                items
                    .groupBy { 
                        YearMonth.from(Instant.ofEpochMilli(it.parking.startTimestamp).atZone(zoneId)) 
                    }
                    .mapValues { (_, groupItems) ->
                        if (selectedChart == ChartType.COUNT) {
                            groupItems.size.toFloat()
                        } else {
                            groupItems.sumOf { item ->
                                val hours = ((item.parking.endTimestamp ?: now) - item.parking.startTimestamp) / 3600000.0
                                val rate = item.parking.hourlyRate ?: 0.0
                                (rate * hours)
                            }.toFloat()
                        }
                    }
                    .toSortedMap()
                    .toList()
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                PrimaryTabRow(selectedTabIndex = selectedChart.ordinal) {
                    Tab(
                        selected = selectedChart == ChartType.COUNT,
                        onClick = { selectedChart = ChartType.COUNT },
                        text = { Text("Numero Parcheggi") }
                    )
                    Tab(
                        selected = selectedChart == ChartType.SPEND,
                        onClick = { selectedChart = ChartType.SPEND },
                        text = { Text("Spesa") }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (aggregatedData.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Nessun dato disponibile", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    BarChart(
                        data = aggregatedData,
                        chartType = selectedChart,
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 40.dp) // Spazio aggiuntivo per i mesi su 2 righe
                    )
                }
            }
        }
    }
}

@Composable
private fun BarChart(
    data: List<Pair<YearMonth, Float>>,
    chartType: ChartType,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    
    val maxValue = data.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1f
    val formatter = DateTimeFormatter.ofPattern("MMM\nyyyy", Locale.getDefault())

    Canvas(modifier = modifier) {
        val barWidth = size.width / (data.size * 2)
        var startX = barWidth / 2

        data.forEach { (yearMonth, value) ->
            val maxBarHeight = size.height - 40f
            val barHeight = (value / maxValue) * maxBarHeight

            val label = yearMonth.format(formatter)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            
            val valueText = if (chartType == ChartType.COUNT) {
                value.toInt().toString()
            } else {
                String.format(Locale.getDefault(), "%.2f€", value)
            }
            
            // barra
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(x = startX, y = size.height - barHeight),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
            
            // etichetta sopra la barra
            val valueLayoutResult = textMeasurer.measure(
                text = valueText,
                style = TextStyle(color = onSurfaceColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
            drawText(
                textLayoutResult = valueLayoutResult,
                topLeft = Offset(
                    x = startX + (barWidth - valueLayoutResult.size.width) / 2,
                    y = size.height - barHeight - valueLayoutResult.size.height - 8f
                )
            )

            // etichetta mese/anno
            val labelLayoutResult = textMeasurer.measure(
                text = label,
                style = TextStyle(color = onSurfaceColor, fontSize = 10.sp, textAlign = TextAlign.Center)
            )
            drawText(
                textLayoutResult = labelLayoutResult,
                topLeft = Offset(
                    x = startX + (barWidth - labelLayoutResult.size.width) / 2,
                    y = size.height + 8f
                )
            )

            startX += barWidth * 2
        }
    }
}
