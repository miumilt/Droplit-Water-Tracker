package com.example.droplit

import android.os.Bundle
import android.os.Build
import android.graphics.drawable.ColorDrawable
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
        setTheme(R.style.Theme_Droplit)
        super.onCreate(savedInstanceState)
        val mintStatusBar = android.graphics.Color.rgb(231, 255, 246)
        val lightSurfaceBar = android.graphics.Color.rgb(255, 255, 255)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                mintStatusBar,
                mintStatusBar,
            ),
            navigationBarStyle = SystemBarStyle.light(
                lightSurfaceBar,
                lightSurfaceBar,
            ),
        )
        window.statusBarColor = mintStatusBar
        window.navigationBarColor = lightSurfaceBar
        window.setBackgroundDrawable(ColorDrawable(mintStatusBar))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            DroplitTheme(darkTheme = false) {
                val app = application as DroplitApp
                val viewModel: TrackerViewModel = viewModel(
                    factory = TrackerViewModel.Factory(app.hydrationRepository),
                )
                TrackerRoute(viewModel = viewModel)
            }
        }
    }
}
