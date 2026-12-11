package com.sebaxg86.appsalud.onBoardViews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.components.BrandName
import com.sebaxg86.appsalud.components.PrimaryButton
import com.sebaxg86.appsalud.model.PageData
import com.sebaxg86.appsalud.ui.theme.Background
import com.sebaxg86.appsalud.ui.theme.Blue
import kotlinx.coroutines.launch

private val tutorialPages = listOf(
    PageData(
        Icons.Outlined.MonitorHeart,
        "Tu salud,\na tu ritmo",
        "Lleva tu presión arterial, oxígeno y glucosa en un solo registro."
    ),
    PageData(
        Icons.Outlined.Insights,
        "Observa tu\nevolución",
        "Consulta promedios y gráficas para ver cómo cambian tus mediciones con el tiempo."
    ),
    PageData(
        Icons.Outlined.TaskAlt,
        "Consulta tu\nhistorial",
        "Busca por fecha y desliza un registro hacia la izquierda para editarlo o archivarlo."
    )
)

@Composable
fun MainOnBoarding(hasAccount: Boolean, onFinish: () -> Unit, onSignIn: () -> Unit) {
    val pagerState = rememberPagerState { tutorialPages.size }
    val scope = rememberCoroutineScope()
    val lastPage = pagerState.currentPage == tutorialPages.lastIndex

    Column(
        modifier = Modifier.fillMaxSize().background(Background).windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandName()
            if (hasAccount) TextButton(onClick = onSignIn) { Text("Iniciar sesión") }
        }

        OnBoardingPager(tutorialPages, pagerState, Modifier.weight(1f))
        PageIndicator(tutorialPages.size, pagerState.currentPage)

        PrimaryButton(if (lastPage) "Crear cuenta" else "Continuar") {
            if (lastPage) onFinish()
            else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }

        Text(
            "PASO ${pagerState.currentPage + 1} DE ${tutorialPages.size}",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.labelSmall,
            color = Blue
        )
    }
}
