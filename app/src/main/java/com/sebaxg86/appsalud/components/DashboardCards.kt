package com.sebaxg86.appsalud.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.model.HealthAverages
import com.sebaxg86.appsalud.ui.theme.Cyan
import com.sebaxg86.appsalud.ui.theme.DeepBlue
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Ocean
import com.sebaxg86.appsalud.ui.theme.Paper

@Composable
fun SummaryCard(count: Int) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 154.dp).clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(DeepBlue, Ocean)))
    ) {
        SummaryDecoration(Modifier.align(Alignment.CenterEnd).size(146.dp))
        Column(
            Modifier.align(Alignment.CenterStart).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("RESUMEN DE SALUD", color = Cyan, style = MaterialTheme.typography.labelMedium)
            Text(count.toString(), color = Paper, style = MaterialTheme.typography.displayLarge)
            Text(
                if (count == 1) "medición guardada" else "mediciones guardadas",
                color = Paper,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun AveragesRow(averages: HealthAverages) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        for (metric in HealthMetric.entries) {
            MetricCard(metric, metric.average(averages), Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCard(metric: HealthMetric, value: String, modifier: Modifier) {
    PaperCard(modifier) {
        Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                Modifier.size(29.dp).clip(RoundedCornerShape(9.dp)).background(metric.tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(metric.icon, null, Modifier.size(16.dp), tint = metric.color)
            }
            Text(metric.label, style = MaterialTheme.typography.labelMedium, color = Muted)
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(metric.unit, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
    }
}

@Composable
private fun SummaryDecoration(modifier: Modifier) {
    Canvas(modifier) {
        val origin = Offset(size.width * 0.65f, size.height * 0.50f)
        val unit = size.width / 12f
        drawCircle(Brush.radialGradient(listOf(Cyan.copy(alpha = 0.22f), Cyan.copy(alpha = 0f)), origin, unit * 5), unit * 5, origin)

        for (ring in 2..5) {
            drawCircle(Cyan.copy(alpha = 0.16f), unit * ring, origin, style = Stroke(1.dp.toPx()))
        }

        val pulse = Path().apply {
            moveTo(origin.x - unit * 4.5f, origin.y)
            relativeLineTo(unit * 2.1f, 0f)
            relativeLineTo(unit, -unit * 1.7f)
            relativeLineTo(unit * 1.3f, unit * 3.55f)
            relativeLineTo(unit * 1.15f, -unit * 1.85f)
            relativeLineTo(unit * 2.2f, 0f)
        }
        drawPath(pulse, Cyan, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(Cyan, 3.dp.toPx(), Offset(origin.x - unit * 2.7f, origin.y + unit * 3.1f))
    }
}
