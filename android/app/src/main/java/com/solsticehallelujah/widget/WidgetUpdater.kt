package com.solsticehallelujah.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

object WidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, SolsticeWidgetReceiver::class.java),
        )
        if (ids.isEmpty()) return
        ids.forEach { id ->
            val options = manager.getAppWidgetOptions(id)
            manager.updateAppWidget(id, buildViews(context, options))
        }
    }

    fun updateIds(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { id ->
            val options = appWidgetManager.getAppWidgetOptions(id)
            appWidgetManager.updateAppWidget(id, buildViews(context, options))
        }
    }

    fun buildViews(context: Context, options: Bundle? = null): RemoteViews {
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

        val showExtra = shouldShowExtra(options)
        val extraVisibility = if (showExtra) View.VISIBLE else View.GONE
        views.setViewVisibility(R.id.sun_row, extraVisibility)
        views.setViewVisibility(R.id.location_label, extraVisibility)
        views.setViewVisibility(R.id.solstice_date, extraVisibility)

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

    /**
     * Extra sun/date lines fit when the tile is larger than the default 2x2.
     * Cell estimate: n ≈ (dp + 30) / 70.
     */
    private fun shouldShowExtra(options: Bundle?): Boolean {
        if (options == null) return false
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        val cellsW = approxCells(minWidth)
        val cellsH = approxCells(minHeight)
        return cellsW * cellsH > 4 || cellsW >= 3 || cellsH >= 3
    }

    private fun approxCells(dp: Int): Int =
        ((dp + 30) / 70f).roundToInt().coerceAtLeast(1)
}
