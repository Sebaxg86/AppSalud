package com.sebaxg86.appsalud.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.data.localTime
import com.sebaxg86.appsalud.data.shortDateFormat
import com.sebaxg86.appsalud.data.timeFormat
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.ui.theme.Line
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Paper
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun TrendCard(records: List<HealthRecord>) {
    var selected by rememberSaveable { mutableStateOf(HealthMetric.PRESSURE) }

    PaperCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                HealthMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = selected == metric,
                        onClick = { selected = metric },
                        label = { Text(metric.label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            if (selected == HealthMetric.PRESSURE) {
                Text(
                    "Sistólica · azul     Diastólica · turquesa",
                    color = Muted,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            TrendChart(selected, records)
        }
    }
}

@Composable
private fun TrendChart(metric: HealthMetric, records: List<HealthRecord>) {
    val pressure = metric == HealthMetric.PRESSURE
    val primary = records.map(metric::seriesValue)
    val secondary = if (pressure) records.map { it.diastolic } else emptyList()
    val values = primary + secondary
    val step = ceil(((values.max() - values.min()).coerceAtLeast(3)) / 3.0).toInt()
    val low = floor(values.min() / step.toDouble()).toInt() * step
    val ticks = ceil((values.max() - low) / step.toDouble()).toInt().coerceAtLeast(3)
    val high = low + ticks * step
    val labels = listOf(records.first(), records.last()).map { it.measuredAt.localTime() }
    val sameDay = labels[0].toLocalDate() == labels[1].toLocalDate()
    val dates = labels.map { if (sameDay) it.format(timeFormat) else it.format(shortDateFormat) }
    val textMeasurer = rememberTextMeasurer()
    val caption = MaterialTheme.typography.labelSmall.copy(color = Muted)
    val description = records.joinToString(". ") {
        "${it.measuredAt.localTime().format(shortDateFormat)}, ${metric.value(it)} ${metric.unit}"
    }

    Canvas(
        Modifier.fillMaxWidth().height(156.dp).semantics { contentDescription = "${metric.label}. $description" }
    ) {
        val left = 34.dp.toPx()
        val right = size.width - 11.dp.toPx()
        val top = 18.dp.toPx()
        val bottom = size.height - 26.dp.toPx()
        val span = (records.last().measuredAt - records.first().measuredAt).coerceAtLeast(0)
        val labelHeight = textMeasurer.measure("0", caption).size.height

        for (tick in 0..ticks) {
            val y = bottom - (bottom - top) * tick / ticks
            drawLine(Line, Offset(left, y), Offset(right, y), 1.dp.toPx())
            drawText(textMeasurer, (low + tick * step).toString(), Offset(0f, y - labelHeight / 2f), style = caption)
        }

        fun points(series: List<Int>) = series.mapIndexed { index, value ->
            val fraction = when {
                records.size == 1 -> 0.5f
                span == 0L -> index.toFloat() / records.lastIndex
                else -> (records[index].measuredAt - records.first().measuredAt).toFloat() / span
            }
            Offset(left + (right - left) * fraction, bottom - (bottom - top) * (value - low) / (high - low))
        }

        val primaryPoints = points(primary)
        if (primaryPoints.size > 1) {
            val area = linePath(primaryPoints).apply {
                lineTo(primaryPoints.last().x, bottom)
                lineTo(primaryPoints.first().x, bottom)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(metric.color.copy(alpha = 0.20f), Color.Transparent), top, bottom))
        }

        val lines = listOf(primaryPoints to metric.color, points(secondary) to Color(0xFF128293))
        for ((points, color) in lines) {
            if (points.isEmpty()) continue
            drawPath(linePath(points), color, style = Stroke(2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            for (point in points) {
                drawCircle(color, 4.dp.toPx(), point)
                drawCircle(Paper, 1.7.dp.toPx(), point)
            }
        }

        val dateOffset = bottom + 7.dp.toPx()
        val firstWidth = textMeasurer.measure(dates.first(), caption).size.width
        val firstDateX = if (records.size == 1) (left + right - firstWidth) / 2 else left
        drawText(textMeasurer, dates.first(), Offset(firstDateX, dateOffset), style = caption)
        if (records.size > 1 && dates.first() != dates.last()) {
            val width = textMeasurer.measure(dates.last(), caption).size.width
            drawText(textMeasurer, dates.last(), Offset(right - width, dateOffset), style = caption)
        }
    }
}

private fun linePath(points: List<Offset>) = Path().apply {
    moveTo(points.first().x, points.first().y)
    points.drop(1).forEach { lineTo(it.x, it.y) }
}
