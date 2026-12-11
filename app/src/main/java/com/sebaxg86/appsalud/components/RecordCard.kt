package com.sebaxg86.appsalud.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.data.fullDateFormat
import com.sebaxg86.appsalud.data.localTime
import com.sebaxg86.appsalud.data.timeFormat
import com.sebaxg86.appsalud.model.HealthRecord
import com.sebaxg86.appsalud.ui.theme.ArchiveInk
import com.sebaxg86.appsalud.ui.theme.ArchiveTint
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.PaleBlue
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class Reveal { CLOSED, ACTIONS }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeRecordCard(
    record: HealthRecord,
    openId: Long?,
    onReveal: (Long, Boolean) -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    val actionWidth = 54.dp
    val distance = with(LocalDensity.current) { (actionWidth * 2).toPx() }
    val state = remember(record.id, distance) {
        AnchoredDraggableState(
            initialValue = if (openId == record.id) Reveal.ACTIONS else Reveal.CLOSED,
            anchors = DraggableAnchors {
                Reveal.CLOSED at 0f
                Reveal.ACTIONS at -distance
            }
        )
    }
    val fling = AnchoredDraggableDefaults.flingBehavior(state, positionalThreshold = { it * 0.35f })
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.settledValue) {
        onReveal(record.id, state.settledValue == Reveal.ACTIONS)
    }

    LaunchedEffect(openId) {
        if (openId != record.id && state.settledValue == Reveal.ACTIONS) {
            state.animateTo(Reveal.CLOSED)
        }
    }

    val closeAndEdit = {
        scope.launch { state.animateTo(Reveal.CLOSED) }
        onEdit()
    }

    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))) {
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            Row(Modifier.fillMaxHeight()) {
                Box(Modifier.width(actionWidth).fillMaxHeight().background(PaleBlue), contentAlignment = Alignment.Center) {
                    if (state.settledValue == Reveal.ACTIONS) {
                        IconButton(onClick = closeAndEdit) {
                            Icon(Icons.Outlined.Edit, "Editar registro", tint = Blue)
                        }
                    }
                }
                Box(Modifier.width(actionWidth).fillMaxHeight().background(ArchiveTint), contentAlignment = Alignment.Center) {
                    if (state.settledValue == Reveal.ACTIONS) {
                        IconButton(onClick = onArchive) {
                            Icon(Icons.Outlined.DeleteOutline, "Archivar registro", tint = ArchiveInk)
                        }
                    }
                }
            }
        }

        RecordCard(
            record = record,
            modifier = Modifier
                .offset { IntOffset(state.requireOffset().roundToInt(), 0) }
                .anchoredDraggable(state, Orientation.Horizontal, flingBehavior = fling)
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction("Editar registro", action = { closeAndEdit(); true }),
                        CustomAccessibilityAction("Archivar registro", action = { onArchive(); true })
                    )
                },
            action = {
                IconButton(onClick = {
                    scope.launch {
                        state.animateTo(if (state.settledValue == Reveal.ACTIONS) Reveal.CLOSED else Reveal.ACTIONS)
                    }
                }) {
                    Icon(Icons.Outlined.MoreHoriz, "Acciones del registro", tint = Muted)
                }
            }
        )
    }
}

@Composable
fun ArchivedRecordCard(record: HealthRecord, onRestore: () -> Unit) {
    RecordCard(record, action = {
        TextButton(onClick = onRestore) {
            Icon(Icons.Outlined.Unarchive, null)
            Text("Restaurar", Modifier.padding(start = 4.dp))
        }
    })
}

@Composable
private fun RecordCard(
    record: HealthRecord,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit
) {
    val measured = record.measuredAt.localTime()

    PaperCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 14.dp, end = 10.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(vertical = 7.dp)) {
                    Text(measured.format(fullDateFormat), style = MaterialTheme.typography.titleSmall)
                    Text(measured.format(timeFormat), style = MaterialTheme.typography.labelSmall, color = Muted)
                }
                action()
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                HealthMetric.entries.forEach { metric ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(metric.label, style = MaterialTheme.typography.labelSmall, color = metric.color)
                        Text(metric.value(record), style = MaterialTheme.typography.titleSmall)
                        Text(metric.unit, style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
            }
        }
    }
}
