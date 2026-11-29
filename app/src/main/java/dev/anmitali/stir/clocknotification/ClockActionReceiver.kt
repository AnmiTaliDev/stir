package dev.anmitali.stir.clocknotification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.anmitali.stir.StirApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val ACTION_TIMER_PAUSE = "dev.anmitali.stir.action.TIMER_PAUSE"
const val ACTION_TIMER_RESUME = "dev.anmitali.stir.action.TIMER_RESUME"
const val ACTION_TIMER_CANCEL = "dev.anmitali.stir.action.TIMER_CANCEL"
const val ACTION_STOPWATCH_START = "dev.anmitali.stir.action.STOPWATCH_START"
const val ACTION_STOPWATCH_PAUSE = "dev.anmitali.stir.action.STOPWATCH_PAUSE"
const val ACTION_STOPWATCH_RESET = "dev.anmitali.stir.action.STOPWATCH_RESET"
const val EXTRA_ACTION_TIMER_ID = "dev.anmitali.stir.extra.ACTION_TIMER_ID"

class ClockActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val timerId = intent.getLongExtra(EXTRA_ACTION_TIMER_ID, 0)
        val app = context.applicationContext as StirApplication
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handle(app, action, timerId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handle(app: StirApplication, action: String, timerId: Long) {
        when (action) {
            ACTION_TIMER_PAUSE -> app.timerCoordinator.pause(timerId)
            ACTION_TIMER_RESUME -> app.timerCoordinator.resume(timerId)
            ACTION_TIMER_CANCEL -> app.timerCoordinator.remove(timerId)
            ACTION_STOPWATCH_START -> app.stopwatchController.start()
            ACTION_STOPWATCH_PAUSE -> app.stopwatchController.pause()
            ACTION_STOPWATCH_RESET -> app.stopwatchController.reset()
        }
    }
}
