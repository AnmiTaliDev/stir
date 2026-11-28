package dev.anmitali.stir.ui.worldclock

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.WorldCity
import dev.anmitali.stir.ui.common.stirViewModel
import java.text.Collator
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerScreen(onDone: () -> Unit) {
    val viewModel = stirViewModel { app -> CityPickerViewModel(app.worldClockRepository) }
    val uiState by viewModel.uiState.collectAsState()

    val locale = LocalConfiguration.current.locales[0]
    val names = remember(uiState.candidates, locale) { localizedCityNames(uiState.candidates, locale) }
    val results = remember(names, uiState.query, locale) { searchCities(names, uiState.query, locale) }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onDone()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.world_clock_add_city), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).imePadding()) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::setQuery,
                label = { Text(stringResource(R.string.world_clock_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(results, key = { it.zoneId }) { city ->
                    ListItem(
                        headlineContent = { Text(names.getValue(city)) },
                        supportingContent = { Text(city.area) },
                        modifier = Modifier.clickable { viewModel.add(city) },
                    )
                }
            }
        }
    }
}

private fun searchCities(names: Map<WorldCity, String>, query: String, locale: Locale): List<WorldCity> {
    val needle = query.trim()
    val collator = Collator.getInstance(locale)
    return names.keys
        .filter { city ->
            names.getValue(city).contains(needle, ignoreCase = true) ||
                city.name.contains(needle, ignoreCase = true) ||
                city.zoneId.contains(needle, ignoreCase = true)
        }
        .sortedWith { first, second -> collator.compare(names.getValue(first), names.getValue(second)) }
}
