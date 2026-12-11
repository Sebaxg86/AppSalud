package com.sebaxg86.appsalud.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sebaxg86.appsalud.model.HealthAverages
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.GlucoseInk
import com.sebaxg86.appsalud.ui.theme.GlucoseTint
import com.sebaxg86.appsalud.ui.theme.OxygenInk
import com.sebaxg86.appsalud.ui.theme.OxygenTint
import com.sebaxg86.appsalud.ui.theme.PaleBlue
import java.text.NumberFormat
import java.util.Locale

enum class HealthMetric(
    val label: String,
    val unit: String,
    val icon: ImageVector,
    val color: Color,
    val tint: Color
) {
    PRESSURE("Presión", "mmHg", Icons.Outlined.MonitorHeart, Blue, PaleBlue),
    OXYGEN("Oxígeno", "%", Icons.Outlined.Air, OxygenInk, OxygenTint),
    GLUCOSE("Glucosa", "mg/dL", Icons.Outlined.WaterDrop, GlucoseInk, GlucoseTint);

    fun value(record: HealthRecord): String = when (this) {
        PRESSURE -> "${record.systolic}/${record.diastolic}"
        OXYGEN -> record.oxygen.toString()
        GLUCOSE -> record.glucose.toString()
    }

    fun average(averages: HealthAverages): String = when (this) {
        PRESSURE -> if (averages.systolic == null || averages.diastolic == null) "—"
        else "${formatAverage(averages.systolic, 0)}/${formatAverage(averages.diastolic, 0)}"
        OXYGEN -> formatAverage(averages.oxygen, 1)
        GLUCOSE -> formatAverage(averages.glucose, 1)
    }

    fun seriesValue(record: HealthRecord): Int = when (this) {
        PRESSURE -> record.systolic
        OXYGEN -> record.oxygen
        GLUCOSE -> record.glucose
    }
}

private fun formatAverage(value: Double?, decimals: Int): String {
    if (value == null) return "—"

    return NumberFormat.getNumberInstance(Locale.forLanguageTag("es-MX")).apply {
        maximumFractionDigits = decimals
        isGroupingUsed = false
    }.format(value)
}
