package dev.anmitali.stir.clocknotification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.ClockReading
import dev.anmitali.stir.domain.model.StopwatchState
import dev.anmitali.stir.ui.common.formatStopwatchTime
import dev.anmitali.stir.ui.home.HomeTab

private const val NOTIFICATION_ID = 1500

object StopwatchNotifications {

    fun show(context: Context, state: StopwatchState, now: ClockReading) {
        if (!state.isRunning && state.accumulatedMillis == 0L) {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            return
        }
        val elapsed = state.elapsedMillis(now)
        val builder = clockNotificationBuilder(context, HomeTab.STOPWATCH)
            .setContentTitle(context.getString(R.string.tab_stopwatch))
            .setOngoing(state.isRunning)
        if (state.isRunning) {
            builder.setWhen(now.wallMillis - elapsed)
                .setUsesChronometer(true)
                .addAction(0, context.getString(R.string.action_pause), clockActionIntent(context, ACTION_STOPWATCH_PAUSE))
        } else {
            builder.setContentText(formatStopwatchTime(elapsed))
                .setShowWhen(false)
                .addAction(0, context.getString(R.string.action_resume), clockActionIntent(context, ACTION_STOPWATCH_START))
                .addAction(0, context.getString(R.string.action_reset), clockActionIntent(context, ACTION_STOPWATCH_RESET))
        }
        postIfAllowed(context, NOTIFICATION_ID, builder.build())
    }
}
