package dev.anmitali.stir.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

class TimerScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun scheduleExact(triggerAtElapsedMillis: Long) {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            triggerAtElapsedMillis,
            triggerIntent(),
        )
    }

    fun cancel() {
        alarmManager.cancel(triggerIntent())
    }

    private fun triggerIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, TimerTriggerReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}
