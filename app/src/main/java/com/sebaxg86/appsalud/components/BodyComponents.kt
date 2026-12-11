package com.sebaxg86.appsalud.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.R
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.DeepBlue
import com.sebaxg86.appsalud.ui.theme.Line
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Ocean
import com.sebaxg86.appsalud.ui.theme.PaleBlue
import com.sebaxg86.appsalud.ui.theme.Paper

@Composable
fun BrandMark(modifier: Modifier = Modifier, description: String? = null) {
    Box(
        modifier.clip(RoundedCornerShape(13.dp))
            .background(Brush.linearGradient(listOf(Ocean, DeepBlue))),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(R.drawable.ic_pulse), description, Modifier.matchParentSize(), tint = Color.Unspecified)
    }
}

@Composable
fun BrandName() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BrandMark(Modifier.size(33.dp))
        Text("AppSalud", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun MainTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@Composable
fun PaperCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Paper,
        border = BorderStroke(1.dp, Line)
    ) {
        Column(content = content)
    }
}

@Composable
fun PrimaryButton(
    title: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EmptyCard(icon: ImageVector, title: String, message: String) {
    PaperCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(PaleBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Blue)
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = Muted
            )
        }
    }
}
