package dev.anmitali.stir.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

const val EXTRA_ALARM_AT_MILLIS = "dev.anmitali.stir.extra.ALARM_AT_MILLIS"

class SunriseReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        val alarmAtMillis = intent.getLongExtra(EXTRA_ALARM_AT_MILLIS, 0L)
        if (alarmId < 0 || alarmAtMillis <= System.currentTimeMillis()) return
        SunriseNotification.show(context, alarmId, alarmAtMillis)
    }
}
