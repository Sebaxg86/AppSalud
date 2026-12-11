package com.sebaxg86.appsalud

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sebaxg86.appsalud.navigation.NavManager
import com.sebaxg86.appsalud.ui.theme.AppSaludTheme
import com.sebaxg86.appsalud.viewModel.HealthViewModel
import com.sebaxg86.appsalud.viewModel.SessionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val sessionVM: SessionViewModel by viewModels()
    private val healthVM: HealthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            AppSaludTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavManager(sessionVM, healthVM)
                }
            }
        }
    }
}
