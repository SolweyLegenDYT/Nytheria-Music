package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

class NytheriaWidgetFullProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, WidgetStateHelper.buildFullViews(context, id))
            appWidgetManager.notifyAppWidgetViewDataChanged(id, com.example.R.id.widget_queue_list)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetStateHelper.ACTION_WIDGET) {
            WidgetStateHelper.handleCommand(context, intent)
        }
    }
}
