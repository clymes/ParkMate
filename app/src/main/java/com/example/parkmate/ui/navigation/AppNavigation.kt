package com.example.parkmate.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.movableContentOf
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.parkmate.ui.view.home.HomeView
import com.example.parkmate.ui.view.location.LocationAddView
import com.example.parkmate.ui.view.location.LocationDetailView
import com.example.parkmate.ui.view.location.LocationListView
import com.example.parkmate.ui.view.parking.ActiveParkingsView
import com.example.parkmate.ui.view.parking.ParkingLocationView
import com.example.parkmate.ui.view.parking.ParkingSummaryView
import com.example.parkmate.ui.view.parking.ParkingTypeView
import com.example.parkmate.ui.view.parking.ParkingVehicleView
import com.example.parkmate.ui.view.vehicle.VehicleAddView
import com.example.parkmate.ui.view.vehicle.VehicleDetailView
import com.example.parkmate.ui.view.vehicle.VehicleListView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parkmate.ui.view.parking.ParkingViewModel
import com.example.parkmate.ui.view.history.HistoryListView
import com.example.parkmate.ui.view.history.HistoryDetailView
import com.example.parkmate.model.MapLibreParams
import com.example.parkmate.ui.component.map.MapLibreInternal
import com.example.parkmate.ui.component.map.LocalSharedMapLibre
import com.example.parkmate.ui.view.data.DataListView
import com.example.parkmate.ui.view.data.HeatmapView
import com.example.parkmate.ui.view.data.BarchartView

import kotlinx.coroutines.withContext
import android.content.Intent
import androidx.compose.runtime.LaunchedEffect
import com.example.parkmate.ui.view.settings.SettingsView
import androidx.compose.ui.platform.LocalContext
import com.example.parkmate.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import com.example.parkmate.ui.view.settings.SettingsView
import kotlinx.serialization.Serializable

// ECCEZIONE in ParkingSummaryCard li il navController viene chiamato con un sistema a parte
val LocalNavController = compositionLocalOf<NavController> { error("No NavController provided") }

@Serializable
object SettingsRoute

@Composable
fun AppNavigation(intent: Intent? = null) {
    val navController = rememberNavController()
    val parkingViewModel: ParkingViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(intent) {
        if (intent != null) {
            val startLocationId = intent.getIntExtra("START_PARKING_WITH_ID", -1)
            val endParkingId = intent.getIntExtra("END_PARKING_WITH_ID", -1)

            if (startLocationId != -1) {
                withContext(Dispatchers.IO) {
                    val location = AppDatabase.getInstance(context).locationDao().getLocationById(startLocationId)
                    withContext(Dispatchers.Main) {
                        if (location != null) {
                            parkingViewModel.clearSelection()
                            parkingViewModel.selectLocation(location)
                            navController.navigate(ParkingVehicleRoute)
                        }
                    }
                }
            } else if (endParkingId != -1) {
                // Navigate to active parkings where they can terminate it
                navController.navigate(ActiveParkingsRoute(initialPage = 0)) // or logic to map id to page
            }
        }
    }

    // evita che la MapLibre si ricarichi ogni volta
    val sharedMap = remember {
        movableContentOf<Modifier, MapLibreParams> { modifier, params ->
            MapLibreInternal(
                modifier = modifier,
                params = params
            )
        }
    }

    CompositionLocalProvider(
        LocalNavController provides navController,
        LocalSharedMapLibre provides sharedMap
    ) {
        NavHost(
        navController = navController,
        startDestination = HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300),
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300),
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300),
            )
        },
    ) {
        composable<HomeRoute> {
            HomeView(
                goToVehicleListView = { navController.navigate(VehicleListRoute) },
                goToLocationListView = { navController.navigate(LocationListRoute) },
                goToParkingLocationView = {
                    parkingViewModel.clearSelection()
                    navController.navigate(ParkingLocationRoute)
                },
                goToActiveParkingsView = { initialPage -> navController.navigate(ActiveParkingsRoute(initialPage)) },
                goToHistoryListView = { navController.navigate(HistoryListRoute) },
                goToDataListView = { navController.navigate(DataListRoute) },
                goToSettingsView = { navController.navigate(SettingsRoute) }
            )
        }

        composable<HistoryListRoute> {
            HistoryListView(
                onBackButtonClick = { navController.popBackStack() },
                goToHistoryDetailView = { parkingId -> navController.navigate(HistoryDetailRoute(parkingId)) }
            )
        }

        composable<SettingsRoute> {
            SettingsView(
                onBackButtonClick = { navController.popBackStack() }
            )
        }

        composable<HistoryDetailRoute> { backStackEntry ->
            val route: HistoryDetailRoute = backStackEntry.toRoute()
            HistoryDetailView(
                parkingId = route.parkingId,
                onBackButtonClick = { navController.popBackStack() }
            )
        }

        // DATI
        composable<DataListRoute> {
            DataListView(
                onBackButtonClick = { navController.popBackStack() },
                goToHeatmapView = { navController.navigate(HeatmapRoute) },
                goToBarchartView = { navController.navigate(BarchartRoute) }
            )
        }
        composable<HeatmapRoute> {
            HeatmapView(
                onBackButtonClick = { navController.popBackStack() }
            )
        }
        composable<BarchartRoute> {
            BarchartView(
                onBackButtonClick = { navController.popBackStack() }
            )
        }

        composable<ActiveParkingsRoute> { backStackEntry ->
            val route: ActiveParkingsRoute = backStackEntry.toRoute()
            ActiveParkingsView(
                onBackButtonClick = { navController.popBackStack() },
                initialPage = route.initialPage
            )
        }

        // VEICOLI
        composable<VehicleListRoute> {
            VehicleListView(
                onBackButtonClick = { navController.popBackStack() },
                goToVehicleAddView = { navController.navigate(VehicleAddRoute) },
                goToVehicleDetailView = { vehicleId ->
                    navController.navigate(VehicleDetailRoute(vehicleId))
                },
            )
        }
        composable<VehicleAddRoute> {
            VehicleAddView(
                onBackButtonClick = { navController.popBackStack() },
                onSuccessfulAdd = { navController.popBackStack() },
            )
        }
        composable<VehicleDetailRoute> { backStackEntry ->
            val route: VehicleDetailRoute = backStackEntry.toRoute()
            VehicleDetailView(
                vehicleId = route.vehicleId,
                onBackButtonClick = { navController.popBackStack() },
                onParkClick = { vehicle ->
                    parkingViewModel.clearSelection()
                    parkingViewModel.selectVehicle(vehicle)
                    navController.navigate(ParkingLocationRoute)
                }
            )
        }

        //POSIZIONI
        composable<LocationListRoute> {
            LocationListView(
                onBackButtonClick = { navController.popBackStack() },
                goToLocationAddView = { navController.navigate(LocationAddRoute) },
                goToLocationDetailView = { locationId ->
                    navController.navigate(LocationDetailRoute(locationId))
                },
            )
        }
        composable<LocationAddRoute> {
            LocationAddView(
                isTemp = false,
                onBackButtonClick = { navController.popBackStack() },
                onSuccessfulAdd = { navController.popBackStack() }
            )
        }
        composable<LocationAddTempRoute> {
            LocationAddView(
                isTemp = true,
                onBackButtonClick = { navController.popBackStack() },
                onSuccessfulAdd = { newTempLocation ->
                    if (newTempLocation != null) {
                        parkingViewModel.selectLocation(newTempLocation)
                    }
                    navController.popBackStack()
                    if (parkingViewModel.selectedVehicle.value != null) {
                        navController.navigate(ParkingTypeRoute)
                    } else {
                        navController.navigate(ParkingVehicleRoute)
                    }
                }
            )
        }
        composable<LocationDetailRoute> { backStackEntry ->
            val route: LocationDetailRoute = backStackEntry.toRoute()
            LocationDetailView(
                locationId = route.locationId,
                onBackButtonClick = { navController.popBackStack() },
                onParkClick = { location ->
                    parkingViewModel.clearSelection()
                    parkingViewModel.selectLocation(location)
                    navController.navigate(ParkingVehicleRoute)
                }
            )
        }

        //PARCHEGGI
        composable<ParkingLocationRoute> {
            ParkingLocationView(
                onBackButtonClick = { navController.popBackStack() },
                onLocationSelected = {
                    if (parkingViewModel.selectedVehicle.value != null) {
                        navController.navigate(ParkingTypeRoute)
                    } else {
                        navController.navigate(ParkingVehicleRoute)
                    }
                },
                onAddLocationClick = { navController.navigate(LocationAddRoute) },
                onAddTempLocationClick = { navController.navigate(LocationAddTempRoute) },
                viewModel = parkingViewModel
            )
        }
        composable<ParkingVehicleRoute> {
            ParkingVehicleView(
                onBackButtonClick = { navController.popBackStack() },
                onVehicleSelected = { navController.navigate(ParkingTypeRoute) },
                onAddVehicleClick = { navController.navigate(VehicleAddRoute) },
                viewModel = parkingViewModel
            )
        }
        composable<ParkingTypeRoute> {
            ParkingTypeView(
                onBackButtonClick = { navController.popBackStack() },
                onParkingSelected = { parking ->
                    navController.navigate(ParkingInfoRoute(parking.displayName))
                },
                viewModel = parkingViewModel
            )
        }
        composable<ParkingInfoRoute> { backStackEntry ->
            val route: ParkingInfoRoute = backStackEntry.toRoute()
            com.example.parkmate.ui.view.parking.ParkingInfoView(
                parkingType = route.parkingType,
                onBackButtonClick = { navController.popBackStack() },
                onNextButtonClick = { navController.navigate(ParkingSummaryRoute) },
                viewModel = parkingViewModel
            )
        }
        composable<ParkingSummaryRoute> {
            ParkingSummaryView(
                onBackButtonClick = { navController.popBackStack() },
                onNextButtonClick = {
                    navController.navigate(HomeRoute) {
                        popUpTo(HomeRoute) { inclusive = true }
                    }
                },
                viewModel = parkingViewModel
            )
        }
    }
}
}