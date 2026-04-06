package com.example.droplit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.droplit.core.designsystem.theme.DroplitTheme
import com.example.droplit.feature.tracker.TrackerRoute
import com.example.droplit.feature.tracker.TrackerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            DroplitTheme {
                val app = application as DroplitApp
                val viewModel: TrackerViewModel = viewModel(
                    factory = TrackerViewModel.Factory(app.hydrationRepository),
                )
                TrackerRoute(viewModel = viewModel)
            }
        }
    }
}
