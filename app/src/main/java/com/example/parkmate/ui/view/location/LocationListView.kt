package com.example.parkmate.ui.view.location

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import com.example.parkmate.ui.component.BackButton
import com.example.parkmate.ui.component.PrimaryButton
import com.example.parkmate.ui.component.DetailButton
import com.example.parkmate.ui.component.Loader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationListView(
    onBackButtonClick: () -> Unit,
    goToLocationAddView: () -> Unit,
    goToLocationDetailView: (Int) -> Unit,
    viewModel: LocationViewModel = remember { LocationViewModel() },
) {
    val context = LocalContext.current
    val locationList by viewModel.getAllLocations(context).collectAsState(initial = null)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Posizioni") },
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
                data = locationList,
            ) { locations ->
                val existingLocationList = locations.filter { !it.isDeleted && !it.isTemp }

                if (existingLocationList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nessuna posizione salvata",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = existingLocationList,
                            key = { location -> location.id },
                        ) { location ->
                            DetailButton(
                                title = location.name,
                                icon = Icons.Default.LocationOn,
                                subtitle = location.address,
                                onClick = { goToLocationDetailView(location.id) },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                text = "Aggiungi Posizione",
                onClick = goToLocationAddView,
                modifier = Modifier.fillMaxWidth()
            )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LocationListViewPreview() {
    LocationListView(
        onBackButtonClick = {},
        goToLocationAddView = {},
        goToLocationDetailView = {},
    )
}
