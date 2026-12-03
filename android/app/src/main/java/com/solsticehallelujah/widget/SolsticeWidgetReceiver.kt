package com.solsticehallelujah.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class SolsticeWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        WidgetUpdater.updateAll(context)
        WidgetRefreshScheduler.ensureScheduled(context)
    }

    override fun onEnabled(context: Context) {
        WidgetRefreshScheduler.ensureScheduled(context)
        WidgetUpdater.updateAll(context)
    }

    override fun onDisabled(context: Context) {
        WidgetRefreshScheduler.cancel(context)
    }
}
