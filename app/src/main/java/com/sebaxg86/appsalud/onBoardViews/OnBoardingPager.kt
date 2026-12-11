package com.sebaxg86.appsalud.onBoardViews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.sebaxg86.appsalud.components.BreathingArt
import com.sebaxg86.appsalud.model.PageData
import com.sebaxg86.appsalud.ui.theme.Blue
import com.sebaxg86.appsalud.ui.theme.DeepBlue
import com.sebaxg86.appsalud.ui.theme.Line
import com.sebaxg86.appsalud.ui.theme.Muted
import com.sebaxg86.appsalud.ui.theme.Ocean

@Composable
fun OnBoardingPager(
    pages: List<PageData>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    HorizontalPager(state = pagerState, modifier = modifier, verticalAlignment = Alignment.Top) { index ->
        val page = pages[index]

        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 230.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(DeepBlue, Ocean))),
                contentAlignment = Alignment.Center
            ) {
                BreathingArt(page.icon, Modifier.width(242.dp).height(225.dp))
            }
            Text(page.title, style = MaterialTheme.typography.displaySmall)
            Text(page.description, style = MaterialTheme.typography.bodyLarge, color = Muted)
        }
    }
}

@Composable
fun PageIndicator(count: Int, current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            Box(
                Modifier.width(if (index == current) 28.dp else 8.dp).height(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (index == current) Blue else Line)
            )
        }
    }
}
