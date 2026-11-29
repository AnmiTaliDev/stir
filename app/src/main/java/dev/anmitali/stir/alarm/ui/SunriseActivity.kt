package dev.anmitali.stir.alarm.ui

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.anmitali.stir.alarm.EXTRA_ALARM_AT_MILLIS
import dev.anmitali.stir.alarm.RingSessionState
import dev.anmitali.stir.alarm.SunriseNotification
import dev.anmitali.stir.ui.theme.StirTheme
import kotlinx.coroutines.delay

private const val MIN_BRIGHTNESS = 0.02f
private const val REFRESH_PERIOD_MILLIS = 1000L

class SunriseActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alarmAtMillis = intent.getLongExtra(EXTRA_ALARM_AT_MILLIS, 0L)
        val startedAtMillis = System.currentTimeMillis()
        val durationMillis = (alarmAtMillis - startedAtMillis).coerceAtLeast(1)
        showOverLockScreen()

        setContent {
            StirTheme {
                var progress by remember { mutableFloatStateOf(0f) }
                val ringing by RingSessionState.state.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    while (progress < 1f) {
                        val passed = System.currentTimeMillis() - startedAtMillis
                        progress = (passed.toFloat() / durationMillis).coerceIn(0f, 1f)
                        setBrightness(progress.coerceAtLeast(MIN_BRIGHTNESS))
                        delay(REFRESH_PERIOD_MILLIS)
                    }
                }
                LaunchedEffect(ringing) {
                    if (ringing != null) finish()
                }

                SunriseScreen(progress = progress, onClose = ::close)
            }
        }
    }

    private fun close() {
        SunriseNotification.cancel(this)
        finish()
    }

    private fun setBrightness(value: Float) {
        window.attributes = window.attributes.apply { screenBrightness = value }
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
