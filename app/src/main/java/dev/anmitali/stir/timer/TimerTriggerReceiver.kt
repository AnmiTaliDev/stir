package dev.anmitali.stir.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dev.anmitali.stir.StirApplication
import dev.anmitali.stir.alarm.AlarmPlaybackService
import dev.anmitali.stir.alarm.EXTRA_ALARM_ID
import dev.anmitali.stir.alarm.TIMER_RING_ID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimerTriggerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as StirApplication
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!app.timerCoordinator.finish()) return@launch
                val serviceIntent = Intent(context, AlarmPlaybackService::class.java)
                    .setAction(AlarmPlaybackService.ACTION_RING)
                    .putExtra(EXTRA_ALARM_ID, TIMER_RING_ID)
                ContextCompat.startForegroundService(context, serviceIntent)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
