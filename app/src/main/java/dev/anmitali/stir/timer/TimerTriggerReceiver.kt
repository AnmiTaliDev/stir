package dev.anmitali.stir.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dev.anmitali.stir.StirApplication
import dev.anmitali.stir.alarm.AlarmPlaybackService
import dev.anmitali.stir.alarm.EXTRA_ALARM_ID
import dev.anmitali.stir.alarm.timerRingId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimerTriggerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val timerId = intent.getLongExtra(EXTRA_TIMER_ID, -1L)
        if (timerId < 0) return

        val app = context.applicationContext as StirApplication
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val timer = app.timerCoordinator.finish(timerId) ?: return@launch
                val serviceIntent = Intent(context, AlarmPlaybackService::class.java)
                    .setAction(AlarmPlaybackService.ACTION_RING)
                    .putExtra(EXTRA_ALARM_ID, timerRingId(timerId))
                    .putExtra(AlarmPlaybackService.EXTRA_TIMER_NAME, timer.name)
                ContextCompat.startForegroundService(context, serviceIntent)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
