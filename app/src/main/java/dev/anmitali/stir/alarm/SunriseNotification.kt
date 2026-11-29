package dev.anmitali.stir.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dev.anmitali.stir.R
import dev.anmitali.stir.alarm.ui.SunriseActivity
import dev.anmitali.stir.clocknotification.postIfAllowed

object SunriseNotification {

    private const val CHANNEL_ID = "sunrise"
    private const val NOTIFICATION_ID = 1002

    fun show(context: Context, alarmId: Long, alarmAtMillis: Long) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.alarm_edit_sunrise),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val activityIntent = PendingIntent.getActivity(
            context,
            alarmId.toInt(),
            Intent(context, SunriseActivity::class.java)
                .putExtra(EXTRA_ALARM_AT_MILLIS, alarmAtMillis)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_alarm)
            .setContentTitle(context.getString(R.string.alarm_edit_sunrise))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(activityIntent)
            .setFullScreenIntent(activityIntent, true)
            .setTimeoutAfter(alarmAtMillis - System.currentTimeMillis())
            .setAutoCancel(true)
            .build()
        postIfAllowed(context, NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
