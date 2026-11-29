package dev.anmitali.stir.ui.worldclock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.ui.common.formatAlarmTime
import dev.anmitali.stir.ui.common.stirViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

private const val SLOT_MINUTES = 15
private const val SLOTS_PER_DAY = 24 * 60 / SLOT_MINUTES
private const val WORK_START_HOUR = 9
private const val WORK_END_HOUR = 18

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingPlannerScreen(onBack: () -> Unit) {
    val viewModel = stirViewModel { app -> WorldClockViewModel(app.worldClockRepository) }
    val cities by viewModel.cities.collectAsState()
    val locale = LocalConfiguration.current.locales[0]
    val names = remember(cities, locale) { localizedCityNames(cities, locale) }
    var slot by rememberSaveable { mutableIntStateOf(LocalTime.now().hour * 60 / SLOT_MINUTES) }
    val localTime = LocalTime.ofSecondOfDay(slot * SLOT_MINUTES * 60L)
    val local = LocalDate.now().atTime(localTime).atZone(ZoneId.systemDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.planner_title), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(stringResource(R.string.planner_local_time), style = MaterialTheme.typography.titleMedium)
                Text(
                    formatAlarmTime(LocalContext.current, local.hour, local.minute),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Slider(
                    value = slot.toFloat(),
                    onValueChange = { slot = it.toInt() },
                    valueRange = 0f..(SLOTS_PER_DAY - 1).toFloat(),
                )
            }
            if (cities.isEmpty()) {
                Text(
                    stringResource(R.string.world_clock_empty),
                    modifier = Modifier.padding(24.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(cities, key = { it.zoneId }) { city ->
                    PlannerRow(
                        cityName = names.getValue(city),
                        local = local,
                        remote = local.withZoneSameInstant(ZoneId.of(city.zoneId)),
                    )
                }
            }
        }
    }
}

@Composable
private fun PlannerRow(cityName: String, local: ZonedDateTime, remote: ZonedDateTime) {
    val context = LocalContext.current
    val isWorkingTime = remote.hour in WORK_START_HOUR until WORK_END_HOUR
    val days = ChronoUnit.DAYS.between(local.toLocalDate(), remote.toLocalDate()).toInt()
    val hoursLabel = stringResource(if (isWorkingTime) R.string.planner_working_hours else R.string.planner_off_hours)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isWorkingTime) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
        ),
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(cityName, style = MaterialTheme.typography.titleMedium)
                Text("${formatDayDifference(context, days)}, $hoursLabel", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                formatAlarmTime(context, remote.hour, remote.minute),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
