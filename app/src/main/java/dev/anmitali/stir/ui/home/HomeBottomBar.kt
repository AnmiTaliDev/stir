package dev.anmitali.stir.ui.home

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import dev.anmitali.stir.R

enum class HomeTab(@StringRes val titleRes: Int, val icon: ImageVector) {
    ALARMS(R.string.tab_alarms, Icons.Filled.Alarm),
    WORLD_CLOCK(R.string.tab_world_clock, Icons.Filled.Public),
    TIMER(R.string.tab_timer, Icons.Filled.HourglassEmpty),
    STOPWATCH(R.string.tab_stopwatch, Icons.Filled.Timer),
}

@Composable
fun HomeBottomBar(selected: HomeTab, onSelect: (HomeTab) -> Unit) {
    NavigationBar {
        HomeTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.titleRes), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}
