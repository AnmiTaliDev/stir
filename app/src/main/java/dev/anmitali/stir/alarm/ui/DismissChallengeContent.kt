package dev.anmitali.stir.alarm.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.DismissChallenge
import kotlin.math.sqrt
import kotlin.random.Random

private const val REQUIRED_SHAKES = 20
private const val SHAKE_THRESHOLD_G = 2.2f
private const val SHAKE_DEBOUNCE_MILLIS = 250L

@Composable
fun DismissChallengeContent(challenge: DismissChallenge, onSolved: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    if (challenge == DismissChallenge.SHAKE && accelerometer != null) {
        ShakeChallenge(sensorManager, accelerometer, onSolved)
    } else {
        MathChallenge(onSolved)
    }
}

@Composable
private fun MathChallenge(onSolved: () -> Unit) {
    val first = rememberSaveable { Random.nextInt(12, 50) }
    val second = rememberSaveable { Random.nextInt(3, 10) }
    val third = rememberSaveable { Random.nextInt(10, 100) }
    var answer by rememberSaveable { mutableStateOf("") }
    val isCorrect = answer.toIntOrNull() == first * second + third

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("$first \u00d7 $second + $third", style = MaterialTheme.typography.displaySmall)
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it.filter(Char::isDigit) },
            label = { Text(stringResource(R.string.challenge_math_answer)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (isCorrect) onSolved() }),
            singleLine = true,
        )
        Button(
            onClick = onSolved,
            enabled = isCorrect,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.alarm_ring_stop))
        }
    }
}

@Composable
private fun ShakeChallenge(sensorManager: SensorManager, accelerometer: Sensor, onSolved: () -> Unit) {
    var shakes by remember { mutableIntStateOf(0) }
    val currentOnSolved by rememberUpdatedState(onSolved)

    DisposableEffect(accelerometer) {
        var lastShakeAt = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                val force = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                val now = SystemClock.elapsedRealtime()
                if (force > SHAKE_THRESHOLD_G && now - lastShakeAt > SHAKE_DEBOUNCE_MILLIS) {
                    lastShakeAt = now
                    shakes++
                    if (shakes == REQUIRED_SHAKES) currentOnSolved()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.challenge_shake_prompt), style = MaterialTheme.typography.titleLarge)
        Text("${shakes.coerceAtMost(REQUIRED_SHAKES)} / $REQUIRED_SHAKES", style = MaterialTheme.typography.displaySmall)
        LinearProgressIndicator(
            progress = { shakes.toFloat() / REQUIRED_SHAKES },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
