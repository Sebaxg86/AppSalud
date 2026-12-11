package com.sebaxg86.appsalud.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.components.AveragesRow
import com.sebaxg86.appsalud.components.EmptyCard
import com.sebaxg86.appsalud.components.MainTitle
import com.sebaxg86.appsalud.components.SummaryCard
import com.sebaxg86.appsalud.components.TrendCard
import com.sebaxg86.appsalud.data.fullDateFormat
import com.sebaxg86.appsalud.state.HealthState
import com.sebaxg86.appsalud.ui.theme.Muted
import java.time.LocalDate

@Composable
fun HomeView(name: String, state: HealthState) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            MainTitle("Hola, ${name.trim().substringBefore(' ')}", LocalDate.now().format(fullDateFormat))
        }

        item { SummaryCard(state.averages.count) }

        item {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Tus promedios", style = MaterialTheme.typography.titleLarge)
                AveragesRow(state.averages)
            }
        }

        item {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Evolución", style = MaterialTheme.typography.titleLarge)

                if (state.recent.isEmpty()) {
                    EmptyCard(
                        Icons.Outlined.Insights,
                        "Tu evolución empieza aquí",
                        "Usa Agregar para guardar tu primera medición."
                    )
                } else {
                    Text(
                        if (state.recent.size == 1) "Última medición"
                        else "Últimas ${state.recent.size} de ${state.averages.count} mediciones",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TrendCard(state.recent)
                }
            }
        }
    }
}
