package com.example.parkmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.parkmate.data.AppDatabase
import com.example.parkmate.ui.navigation.AppNavigation
import com.example.parkmate.ui.theme.ParkMateTheme
import com.example.parkmate.ui.view.parking.ParkingViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ParkMateTheme {
                AppNavigation(intent = intent)
            }
        }
    }
}