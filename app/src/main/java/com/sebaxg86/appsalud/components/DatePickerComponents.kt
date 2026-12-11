package com.sebaxg86.appsalud.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.data.calendarDate
import com.sebaxg86.appsalud.data.calendarMillis
import com.sebaxg86.appsalud.data.fullDateFormat
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDatePicker(
    current: LocalDate?,
    onDismiss: () -> Unit,
    onDate: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val state = remember(current) {
        DatePickerState(
            locale = Locale.forLanguageTag("es-MX"),
            initialSelectedDateMillis = current?.calendarMillis(),
            initialDisplayedMonthMillis = (current ?: today).calendarMillis(),
            yearRange = 1900..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= today.calendarMillis()
            }
        )
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onDate(it.calendarDate()) } },
                enabled = state.selectedDateMillis != null
            ) {
                Text("Aplicar fecha")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    ) {
        DatePicker(
            state = state,
            title = null,
            headline = {
                val selectedDate = state.selectedDateMillis?.calendarDate()

                Text(
                    text = selectedDate?.format(fullDateFormat) ?: "Selecciona una fecha",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            showModeToggle = false
        )
    }
}
