package com.sebaxg86.appsalud.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.components.HealthDatePicker
import com.sebaxg86.appsalud.components.PrimaryButton
import com.sebaxg86.appsalud.data.fullDateFormat
import com.sebaxg86.appsalud.data.localTime
import com.sebaxg86.appsalud.state.RecordField
import com.sebaxg86.appsalud.state.RecordFormState
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Paper
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordFormView(
    state: RecordFormState,
    onChange: (RecordField, String) -> Unit,
    onDate: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit
) {
    val date = state.measuredAt.localTime().toLocalDate()
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    val editing = state.id != 0L

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
        sheetGesturesEnabled = !state.saving
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(start = 21.dp, end = 21.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (editing) "Editar registro" else "Nuevo registro",
                style = MaterialTheme.typography.headlineMedium
            )

            AssistChip(
                onClick = { calendarOpen = true },
                enabled = !state.saving,
                leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Fecha de medición") },
                label = { Text(date.format(fullDateFormat)) }
            )

            Text("Presión arterial · mmHg", style = MaterialTheme.typography.titleSmall, color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MeasurementField("Sistólica", state.systolic, !state.saving, Modifier.weight(1f)) {
                    onChange(RecordField.SYSTOLIC, it)
                }
                MeasurementField("Diastólica", state.diastolic, !state.saving, Modifier.weight(1f)) {
                    onChange(RecordField.DIASTOLIC, it)
                }
            }

            MeasurementField("Oxígeno en sangre (%)", state.oxygen, !state.saving, Modifier.fillMaxWidth()) {
                onChange(RecordField.OXYGEN, it)
            }

            MeasurementField("Glucosa (mg/dL)", state.glucose, !state.saving, Modifier.fillMaxWidth(), ImeAction.Done) {
                onChange(RecordField.GLUCOSE, it)
            }

            state.error?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            PrimaryButton(
                title = when {
                    state.saving -> "Guardando…"
                    editing -> "Guardar cambios"
                    else -> "Guardar registro"
                },
                enabled = !state.saving,
                onClick = onSave
            )
        }
    }

    if (calendarOpen) {
        HealthDatePicker(date, { calendarOpen = false }) { value ->
            onDate(value)
            calendarOpen = false
        }
    }
}

@Composable
private fun MeasurementField(
    label: String,
    value: String,
    enabled: Boolean,
    modifier: Modifier,
    imeAction: ImeAction = ImeAction.Next,
    onValue: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        modifier = modifier,
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction)
    )
}
