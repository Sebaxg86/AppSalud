package com.sebaxg86.appsalud.views

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.sebaxg86.appsalud.components.BreathingArt
import com.sebaxg86.appsalud.ui.theme.Cyan
import com.sebaxg86.appsalud.ui.theme.DeepBlue
import com.sebaxg86.appsalud.ui.theme.Ocean
import com.sebaxg86.appsalud.ui.theme.Paper

@Composable
fun SplashView() {
    val window = LocalActivity.current?.window

    DisposableEffect(window) {
        val bars = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val lightStatus = bars?.isAppearanceLightStatusBars
        val lightNavigation = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false

        onDispose {
            if (bars != null && lightStatus != null && lightNavigation != null) {
                bars.isAppearanceLightStatusBars = lightStatus
                bars.isAppearanceLightNavigationBars = lightNavigation
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(DeepBlue, Ocean))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BreathingArt(Icons.Outlined.MonitorHeart, Modifier.size(248.dp))
        Text("AppSalud", style = MaterialTheme.typography.displayMedium, color = Paper)
        Text("Tu salud, a tu ritmo", style = MaterialTheme.typography.bodyLarge, color = Cyan)
    }
}
