package com.solsticehallelujah.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object WidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, SolsticeWidgetReceiver::class.java),
        )
        if (ids.isEmpty()) return
        val views = buildViews(context)
        ids.forEach { id -> manager.updateAppWidget(id, views) }
    }

    fun buildViews(context: Context): RemoteViews {
        val days = SolsticeMath.daysUntilSolstice()
        val solstice = SolsticeMath.nextWinterSolstice()
        val sun = PescaderoSun.timesFor()

        val daysLabel = when {
            days == 0 -> context.getString(R.string.solstice_day)
            days == 1 -> context.getString(R.string.day_left)
            else -> context.getString(R.string.days_left)
        }

        val dateFmt = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        val solsticeLabel = dateFmt.format(solstice.time)

        val sunrise = sun.sunriseMs?.let(PescaderoSun::formatTime) ?: "—"
        val sunset = sun.sunsetMs?.let(PescaderoSun::formatTime) ?: "—"

        val views = RemoteViews(context.packageName, R.layout.widget_solstice)
        views.setTextViewText(R.id.days_number, days.toString())
        views.setTextViewText(R.id.days_label, daysLabel)
        views.setTextViewText(R.id.sunrise_time, sunrise)
        views.setTextViewText(R.id.sunset_time, sunset)
        views.setTextViewText(R.id.solstice_date, solsticeLabel)
        views.setViewVisibility(R.id.sun_row, View.VISIBLE)

        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            0,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)
        return views
    }
}
