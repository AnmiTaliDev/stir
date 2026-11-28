package dev.anmitali.stir.ui.timer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.ui.alarmedit.SelectionBand
import dev.anmitali.stir.ui.alarmedit.Separator
import dev.anmitali.stir.ui.alarmedit.Wheel

private val WHEEL_LABEL_WIDTH = 64.dp

@Composable
fun DurationPicker(
    hours: Int,
    minutes: Int,
    seconds: Int,
    onDurationChange: (hours: Int, minutes: Int, seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                UnitLabel(stringResource(R.string.timer_unit_hours))
                UnitLabel(stringResource(R.string.timer_unit_minutes))
                UnitLabel(stringResource(R.string.timer_unit_seconds))
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SelectionBand()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Wheel(
                        itemCount = 100,
                        selected = hours,
                        label = { it.toString().padStart(2, '0') },
                        onSelectedChange = { onDurationChange(it, minutes, seconds) },
                    )
                    Separator()
                    Wheel(
                        itemCount = 60,
                        selected = minutes,
                        label = { it.toString().padStart(2, '0') },
                        onSelectedChange = { onDurationChange(hours, it, seconds) },
                    )
                    Separator()
                    Wheel(
                        itemCount = 60,
                        selected = seconds,
                        label = { it.toString().padStart(2, '0') },
                        onSelectedChange = { onDurationChange(hours, minutes, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(WHEEL_LABEL_WIDTH),
    )
}
