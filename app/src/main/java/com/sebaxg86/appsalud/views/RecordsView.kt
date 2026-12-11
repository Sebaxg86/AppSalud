package com.sebaxg86.appsalud.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.sebaxg86.appsalud.components.ArchivedRecordCard
import com.sebaxg86.appsalud.components.EmptyCard
import com.sebaxg86.appsalud.components.HealthDatePicker
import com.sebaxg86.appsalud.components.MainTitle
import com.sebaxg86.appsalud.components.SwipeRecordCard
import com.sebaxg86.appsalud.data.shortDateFormat
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.state.RecordFilter
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.viewModel.HealthViewModel

@Composable
fun RecordsView(accountId: Long, filter: RecordFilter, healthVM: HealthViewModel) {
    val records = healthVM.records.collectAsLazyPagingItems()
    val scroll = rememberLazyListState()
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    var openRecordId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(filter) {
        openRecordId = null
        scroll.scrollToItem(0)
    }

    LazyColumn(
        state = scroll,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MainTitle("Registros", "Tu historial de mediciones")
        }

        item {
            RecordFilters(
                filter = filter,
                onArchiveFilter = healthVM::showArchived,
                onOrder = healthVM::toggleOrder,
                onDate = { calendarOpen = true },
                onClearDate = { healthVM.filterDate(null) }
            )
        }

        when (records.loadState.refresh) {
            is LoadState.Loading -> statusItem("Cargando registros…")
            is LoadState.Error -> statusItem("No se pudo cargar el historial.", records::retry)
            is LoadState.NotLoading -> {
                if (records.itemCount == 0) {
                    item {
                        EmptyCard(
                            Icons.Outlined.FolderOpen,
                            when {
                                filter.date != null -> "No hay registros en esta fecha"
                                filter.archived -> "No hay registros archivados"
                                else -> "Aún no hay registros"
                            },
                            when {
                                filter.date != null -> "Quita el filtro para ver otras fechas."
                                filter.archived -> "Aquí podrás restaurar los registros que archives."
                                else -> "Toca Agregar para guardar una medición."
                            }
                        )
                    }
                } else {
                    items(records.itemCount, key = records.itemKey(HealthRecord::id)) { index ->
                        val record = records[index]
                        if (record == null || record.accountId != accountId) return@items

                        if (record.archived) {
                            ArchivedRecordCard(record, onRestore = { healthVM.setArchived(record, false) })
                        } else {
                            SwipeRecordCard(
                                record = record,
                                openId = openRecordId,
                                onReveal = { id, shown ->
                                    if (shown) openRecordId = id
                                    else if (id == openRecordId) openRecordId = null
                                },
                                onEdit = { healthVM.openForm(record) },
                                onArchive = { healthVM.setArchived(record, true) }
                            )
                        }
                    }
                }
            }
        }

        when (records.loadState.append) {
            is LoadState.Loading -> statusItem("Cargando más registros…")
            is LoadState.Error -> statusItem("No se pudo cargar la siguiente página.", records::retry)
            is LoadState.NotLoading -> Unit
        }
    }

    if (calendarOpen) {
        HealthDatePicker(filter.date, { calendarOpen = false }) { date ->
            healthVM.filterDate(date)
            calendarOpen = false
        }
    }
}

@Composable
private fun RecordFilters(
    filter: RecordFilter,
    onArchiveFilter: (Boolean) -> Unit,
    onOrder: () -> Unit,
    onDate: () -> Unit,
    onClearDate: () -> Unit
) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(selected = !filter.archived, onClick = { onArchiveFilter(false) }, label = { Text("Activos") })
            FilterChip(selected = filter.archived, onClick = { onArchiveFilter(true) }, label = { Text("Archivados") })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            AssistChip(
                onClick = onOrder,
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Sort, null) },
                label = { Text(if (filter.oldestFirst) "Más antiguos" else "Más recientes") }
            )
            AssistChip(
                onClick = onDate,
                leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null) },
                label = { Text(filter.date?.format(shortDateFormat) ?: "Fecha") }
            )
            if (filter.date != null) {
                IconButton(onClick = onClearDate) { Icon(Icons.Outlined.Close, "Quitar filtro de fecha") }
            }
        }

        if (!filter.archived) {
            Text(
                "Desliza un registro hacia la izquierda para editarlo o archivarlo.",
                modifier = Modifier.padding(top = 5.dp, bottom = 3.dp),
                color = Muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun LazyListScope.statusItem(message: String, onRetry: (() -> Unit)? = null) {
    item {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onRetry == null) CircularProgressIndicator(strokeWidth = 2.dp)
            Text(message, style = MaterialTheme.typography.bodySmall, color = Muted)
            if (onRetry != null) TextButton(onClick = onRetry) { Text("Reintentar") }
        }
    }
}
