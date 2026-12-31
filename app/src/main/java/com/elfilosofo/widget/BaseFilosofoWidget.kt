package com.elfilosofo.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlin.random.Random

abstract class BaseFilosofoWidget(
    private val layoutResId: Int,
    private val isWide: Boolean
) : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_QUOTE) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val currentlyVisible = prefs.getBoolean(KEY_VISIBLE, true)
            if (currentlyVisible) {
                prefs.edit().putBoolean(KEY_VISIBLE, false).apply()
            } else {
                val currentIdx = prefs.getInt(KEY_INDEX, 0)
                var nextIdx = Random.nextInt(PhilosophyQuotes.ALL.size)
                if (nextIdx == currentIdx) nextIdx = (nextIdx + 1) % PhilosophyQuotes.ALL.size
                val wood = prefs.getInt(KEY_WOOD, 3) + 1
                prefs.edit()
                    .putBoolean(KEY_VISIBLE, true)
                    .putInt(KEY_INDEX, nextIdx)
                    .putInt(KEY_WOOD, wood)
                    .apply()
            }
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, javaClass))
            for (id in ids) updateWidget(context, manager, id)
        }
    }

    private fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val idx = prefs.getInt(KEY_INDEX, 0).coerceIn(0, PhilosophyQuotes.ALL.lastIndex)
        val showBubble = prefs.getBoolean(KEY_VISIBLE, true)
        val wood = prefs.getInt(KEY_WOOD, 3)
        val quote = PhilosophyQuotes.ALL[idx]

        val bmp = MascotRenderer.render(
            widthPx = if (isWide) 840 else 520,
            heightPx = if (isWide) 460 else 480,
            quote = quote,
            showBubble = showBubble,
            isWide = isWide,
            woodCount = wood
        )

        val views = RemoteViews(context.packageName, layoutResId)
        views.setImageViewBitmap(R.id.widget_image, bmp)

        val clickIntent = Intent(context, javaClass).apply { action = ACTION_TOGGLE_QUOTE }
        val pi = PendingIntent.getBroadcast(
            context,
            appWidgetId,
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pi)
        manager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        const val ACTION_TOGGLE_QUOTE = "com.elfilosofo.widget.ACTION_TOGGLE_QUOTE"
        private const val PREFS = "elfilosofo_prefs"
        private const val KEY_INDEX = "quote_index"
        private const val KEY_VISIBLE = "bubble_visible"
        private const val KEY_WOOD = "wood_count"
    }
}
