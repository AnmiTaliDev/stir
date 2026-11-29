package dev.anmitali.stir.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

const val EXTRA_TIMER_ID = "dev.anmitali.stir.extra.TIMER_ID"

class TimerScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleExact(timerId: Long, triggerAtElapsedMillis: Long) {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            triggerAtElapsedMillis,
            triggerIntent(timerId),
        )
    }

    fun cancel(timerId: Long) {
        alarmManager.cancel(triggerIntent(timerId))
    }

    private fun triggerIntent(timerId: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        timerId.toInt(),
        Intent(context, TimerTriggerReceiver::class.java).putExtra(EXTRA_TIMER_ID, timerId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
