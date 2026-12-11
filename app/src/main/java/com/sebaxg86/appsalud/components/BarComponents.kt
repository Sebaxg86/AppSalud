package com.sebaxg86.appsalud.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.DeepBlue
import com.sebaxg86.appsalud.ui.theme.Line
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Ocean
import com.sebaxg86.appsalud.ui.theme.PaleBlue
import com.sebaxg86.appsalud.ui.theme.Paper
import java.util.Locale

@Composable
fun TopBar(name: String, onAccount: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 18.dp, end = 17.dp, top = 4.dp, bottom = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandName()

        Box(
            Modifier.size(48.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClick = onAccount)
                .semantics { contentDescription = "Mi cuenta" },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(PaleBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(name.take(1).uppercase(Locale.ROOT), color = DeepBlue, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun BottomBar(
    homeSelected: Boolean,
    onHome: () -> Unit,
    onRecords: () -> Unit,
    onAdd: () -> Unit
) {
    Surface(color = Paper) {
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = Line)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BarDestination("Inicio", Icons.Outlined.Home, homeSelected, onHome, Modifier.weight(1f))

                Column(
                    modifier = Modifier.widthIn(min = 92.dp).clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button, onClick = onAdd).padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(17.dp))
                            .background(Brush.linearGradient(listOf(Ocean, DeepBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(27.dp), tint = Paper)
                    }
                    Text("Agregar", style = MaterialTheme.typography.labelMedium, color = Blue)
                }

                BarDestination("Registros", Icons.AutoMirrored.Outlined.ReceiptLong, !homeSelected, onRecords, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BarDestination(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (selected) Blue else Muted
    Column(
        modifier.heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Box(
            Modifier.size(width = 53.dp, height = 27.dp).clip(CircleShape)
                .background(if (selected) PaleBlue else Paper),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(21.dp), tint = color)
        }
        Text(label, color = color, style = MaterialTheme.typography.labelMedium)
    }
}
