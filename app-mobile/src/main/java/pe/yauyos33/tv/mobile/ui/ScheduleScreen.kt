package pe.yauyos33.tv.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.yauyos33.tv.data.AppConfig
import pe.yauyos33.tv.data.ScheduleItem
import pe.yauyos33.tv.data.forDay
import pe.yauyos33.tv.data.onAirAt
import pe.yauyos33.tv.designsystem.LiveBadge
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private val Spanish = Locale.forLanguageTag("es-PE")

@Composable
fun ScheduleScreen(config: AppConfig) {
    val now = rememberStationNow(config)
    var day by remember { mutableStateOf(now.dayOfWeek) }
    val items = config.schedule.forDay(day)
    val onAir = config.schedule.onAirAt(now.dayOfWeek, now.toLocalTime())

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text("Programación", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(YSpacing.md))
        LazyRow(contentPadding = PaddingValues(horizontal = YSpacing.md), horizontalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
            items(DayOfWeek.entries) { d ->
                FilterChip(
                    selected = d == day,
                    onClick = { day = d },
                    label = { Text(if (d == now.dayOfWeek) "Hoy" else d.getDisplayName(TextStyle.SHORT, Spanish).replaceFirstChar { it.titlecase(Spanish) }) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = YColors.Primary, selectedLabelColor = YColors.OnPrimary),
                )
            }
        }
        if (items.isEmpty()) {
            EmptyState(Icons.Rounded.CalendarMonth, "Sin programas este día", "Revisa otro día o vuelve más tarde.")
        } else {
            LazyColumn(contentPadding = PaddingValues(YSpacing.md), verticalArrangement = Arrangement.spacedBy(YSpacing.sm)) {
                items(items, key = { "${it.dayOfWeek}-${it.start}-${it.title}" }) { item ->
                    ScheduleRow(item, isOnAir = item == onAir)
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(item: ScheduleItem, isOnAir: Boolean) {
    Surface(
        color = if (isOnAir) YColors.SurfaceSelected else YColors.Surface,
        shape = RoundedCornerShape(YRadius.md),
        border = if (isOnAir) BorderStroke(2.dp, YColors.Primary) else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(YSpacing.md), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.width(64.dp)) {
                Text(item.start, style = MaterialTheme.typography.titleMedium, color = YColors.Gold)
                Text(item.end, style = MaterialTheme.typography.bodySmall, color = YColors.TextMuted)
            }
            Spacer(Modifier.width(YSpacing.md))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                if (item.host.isNotBlank()) Text(item.host, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary)
            }
            if (isOnAir) LiveBadge(label = "AL AIRE")
        }
    }
}
