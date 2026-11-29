package dev.anmitali.stir.clocknotification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.ActiveTimer
import dev.anmitali.stir.domain.model.ClockReading
import dev.anmitali.stir.ui.common.formatCountdownTime
import dev.anmitali.stir.ui.home.HomeTab

private const val FIRST_NOTIFICATION_ID = 2000

object TimerNotifications {

    fun show(context: Context, timer: ActiveTimer, now: ClockReading) {
        val remaining = timer.remainingMillis(now)
        val builder = clockNotificationBuilder(context, HomeTab.TIMER)
            .setContentTitle(timer.name.ifBlank { context.getString(R.string.notification_timer_title) })
            .setOngoing(timer.isRunning)
        if (timer.isRunning) {
            builder.setWhen(now.wallMillis + remaining)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .addAction(
                    0,
                    context.getString(R.string.action_pause),
                    clockActionIntent(context, ACTION_TIMER_PAUSE, timer.id),
                )
        } else {
            builder.setContentText(formatCountdownTime(remaining))
                .setShowWhen(false)
                .addAction(
                    0,
                    context.getString(R.string.action_resume),
                    clockActionIntent(context, ACTION_TIMER_RESUME, timer.id),
                )
        }
        builder.addAction(
            0,
            context.getString(R.string.action_cancel),
            clockActionIntent(context, ACTION_TIMER_CANCEL, timer.id),
        )
        postIfAllowed(context, notificationId(timer.id), builder.build())
    }

    fun cancel(context: Context, timerId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationId(timerId))
    }

    private fun notificationId(timerId: Long): Int = FIRST_NOTIFICATION_ID + timerId.toInt()
}
