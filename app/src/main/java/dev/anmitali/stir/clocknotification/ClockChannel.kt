package dev.anmitali.stir.clocknotification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import dev.anmitali.stir.R
import dev.anmitali.stir.ui.EXTRA_OPEN_TAB
import dev.anmitali.stir.ui.MainActivity
import dev.anmitali.stir.ui.home.HomeTab

private const val CHANNEL_ID = "clock"

fun clockNotificationBuilder(context: Context, tab: HomeTab): NotificationCompat.Builder {
    val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.notification_channel_clock_name),
        NotificationManager.IMPORTANCE_LOW,
    )
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

    val openIntent = PendingIntent.getActivity(
        context,
        tab.ordinal,
        Intent(context, MainActivity::class.java)
            .setAction(tab.name)
            .putExtra(EXTRA_OPEN_TAB, tab.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    return NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification_alarm)
        .setContentIntent(openIntent)
        .setOnlyAlertOnce(true)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
}

fun clockActionIntent(context: Context, action: String, timerId: Long = 0): PendingIntent = PendingIntent.getBroadcast(
    context,
    timerId.toInt(),
    Intent(context, ClockActionReceiver::class.java).setAction(action).putExtra(EXTRA_ACTION_TIMER_ID, timerId),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
)
