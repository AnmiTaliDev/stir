package dev.anmitali.stir.alarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R

private val NIGHT = Color(0xFF0B0714)
private val DAWN = Color(0xFFD9622B)
private val DAY = Color(0xFFFFF1C9)

@Composable
fun SunriseScreen(progress: Float, onClose: () -> Unit) {
    val color = if (progress < 0.5f) lerp(NIGHT, DAWN, progress * 2) else lerp(DAWN, DAY, (progress - 0.5f) * 2)
    Box(modifier = Modifier.fillMaxSize().background(color)) {
        Button(onClick = onClose, modifier = Modifier.align(Alignment.BottomCenter).padding(48.dp)) {
            Text(stringResource(R.string.sunrise_close))
        }
    }
}
