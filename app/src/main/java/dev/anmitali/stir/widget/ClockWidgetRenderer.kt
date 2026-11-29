package dev.anmitali.stir.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import dev.anmitali.stir.R
import dev.anmitali.stir.domain.model.Alarm
import dev.anmitali.stir.domain.model.WorldCity
import dev.anmitali.stir.domain.model.nextRingAtMillis
import dev.anmitali.stir.ui.MainActivity
import dev.anmitali.stir.ui.worldclock.localizedCityNames
import java.util.Date
import java.util.Locale

private data class CityRow(val rowId: Int, val nameId: Int, val timeId: Int)

private val CITY_ROWS = listOf(
    CityRow(R.id.widget_city_row_1, R.id.widget_city_name_1, R.id.widget_city_time_1),
    CityRow(R.id.widget_city_row_2, R.id.widget_city_name_2, R.id.widget_city_time_2),
    CityRow(R.id.widget_city_row_3, R.id.widget_city_name_3, R.id.widget_city_time_3),
)

fun renderClockWidgets(context: Context, alarms: List<Alarm>, cities: List<WorldCity>) {
    val manager = AppWidgetManager.getInstance(context)
    val widgetIds = manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
    if (widgetIds.isEmpty()) return
    manager.updateAppWidget(widgetIds, buildViews(context, alarms, cities))
}

private fun buildViews(context: Context, alarms: List<Alarm>, cities: List<WorldCity>): RemoteViews {
    val views = RemoteViews(context.packageName, R.layout.widget_clock)
    views.setTextViewText(R.id.widget_next_alarm, nextAlarmText(context, alarms))

    val shown = cities.take(CITY_ROWS.size)
    val names = localizedCityNames(shown, Locale.getDefault())
    CITY_ROWS.forEachIndexed { index, row ->
        val city = shown.getOrNull(index)
        views.setViewVisibility(row.rowId, if (city == null) View.GONE else View.VISIBLE)
        if (city != null) {
            views.setTextViewText(row.nameId, names.getValue(city))
            views.setString(row.timeId, "setTimeZone", city.zoneId)
        }
    }

    val openIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    views.setOnClickPendingIntent(R.id.widget_root, openIntent)
    return views
}

private fun nextAlarmText(context: Context, alarms: List<Alarm>): String {
    val next = nextRingAtMillis(alarms, System.currentTimeMillis())
        ?: return context.getString(R.string.widget_no_alarm)
    val skeleton = if (DateFormat.is24HourFormat(context)) "EEEHHmm" else "EEEhmma"
    val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton)
    return context.getString(R.string.widget_next_alarm, DateFormat.format(pattern, Date(next)))
}
