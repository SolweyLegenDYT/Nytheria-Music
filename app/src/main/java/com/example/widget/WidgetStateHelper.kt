package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.BackgroundPreset
import com.example.data.formatDuration
import com.example.playback.NytheriaPlaybackManager

object WidgetStateHelper {
    const val ACTION_WIDGET = "com.example.nytheria.WIDGET_ACTION"
    const val EXTRA_CMD = "cmd"
    const val EXTRA_INDEX = "index"

    const val CMD_PLAY_PAUSE = "play_pause"
    const val CMD_NEXT = "next"
    const val CMD_PREV = "prev"
    const val CMD_LIKE = "like"
    const val CMD_SHUFFLE = "shuffle"
    const val CMD_TAB_QUEUE = "tab_queue"
    const val CMD_TAB_SEARCH = "tab_search"
    const val CMD_JUMP = "jump"

    private const val PREFS = "nytheria_widget_prefs"
    private const val KEY_BG_PRESET = "bg_preset"
    private const val KEY_BG_OPACITY = "bg_opacity"

    fun saveWallpaperPrefs(context: Context, preset: BackgroundPreset, opacity: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BG_PRESET, preset.id)
            .putFloat(KEY_BG_OPACITY, opacity)
            .apply()
        updateAllWidgets(context)
    }

    fun getWallpaperDrawable(context: Context): Int {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_BG_PRESET, BackgroundPreset.NEON_CITY.id)
        return BackgroundPreset.entries.firstOrNull { it.id == id }?.drawableRes
            ?: R.drawable.img_bg_neon_city
    }

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val compactIds = manager.getAppWidgetIds(ComponentName(context, NytheriaWidgetCompactProvider::class.java))
        val advIds = manager.getAppWidgetIds(ComponentName(context, NytheriaWidgetAdvancedProvider::class.java))
        val fullIds = manager.getAppWidgetIds(ComponentName(context, NytheriaWidgetFullProvider::class.java))

        compactIds.forEach { manager.updateAppWidget(it, buildCompactViews(context)) }
        advIds.forEach { manager.updateAppWidget(it, buildAdvancedViews(context)) }
        fullIds.forEach { id ->
            manager.updateAppWidget(id, buildFullViews(context, id))
            manager.notifyAppWidgetViewDataChanged(id, R.id.widget_queue_list)
        }
    }

    fun handleCommand(context: Context, intent: Intent) {
        NytheriaPlaybackManager.init(context)
        when (intent.getStringExtra(EXTRA_CMD)) {
            CMD_PLAY_PAUSE -> NytheriaPlaybackManager.togglePlayPause()
            CMD_NEXT -> NytheriaPlaybackManager.next()
            CMD_PREV -> NytheriaPlaybackManager.previous()
            CMD_LIKE -> NytheriaPlaybackManager.toggleLike()
            CMD_SHUFFLE -> NytheriaPlaybackManager.toggleShuffle()
            CMD_TAB_QUEUE -> NytheriaPlaybackManager.setWidgetTabSearch(false)
            CMD_TAB_SEARCH -> {
                NytheriaPlaybackManager.setWidgetTabSearch(true)
                val searchIntent = Intent(context, QuickSearchActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(searchIntent) }
            }
            CMD_JUMP -> {
                val idx = intent.getIntExtra(EXTRA_INDEX, -1)
                if (idx >= 0) NytheriaPlaybackManager.jumpToIndex(idx, true)
            }
        }
        updateAllWidgets(context)
    }

    private fun actionPendingIntent(context: Context, receiver: Class<*>, cmd: String, code: Int): PendingIntent {
        val intent = Intent(context, receiver).apply {
            action = ACTION_WIDGET
            putExtra(EXTRA_CMD, cmd)
        }
        return PendingIntent.getBroadcast(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openAppIntent(context: Context, code: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildCompactViews(context: Context): RemoteViews {
        val s = NytheriaPlaybackManager.state.value
        val track = s.currentTrack
        val views = RemoteViews(context.packageName, R.layout.widget_nytheria_compact)
        views.setImageViewResource(R.id.widget_bg_image, getWallpaperDrawable(context))
        views.setImageViewResource(R.id.widget_cover, track?.coverRes ?: R.drawable.img_cover_midnight)
        views.setTextViewText(R.id.widget_title, track?.title ?: "Nytheria")
        views.setTextViewText(R.id.widget_artist, track?.artist ?: "Listo para reproducir")
        views.setImageViewResource(R.id.btn_play, if (s.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play)
        views.setImageViewResource(R.id.btn_like, if (track?.isLiked == true) R.drawable.ic_w_like_filled else R.drawable.ic_w_like)

        views.setOnClickPendingIntent(R.id.widget_cover, openAppIntent(context, 100))
        views.setOnClickPendingIntent(R.id.btn_like, actionPendingIntent(context, NytheriaWidgetCompactProvider::class.java, CMD_LIKE, 101))
        views.setOnClickPendingIntent(R.id.btn_prev, actionPendingIntent(context, NytheriaWidgetCompactProvider::class.java, CMD_PREV, 102))
        views.setOnClickPendingIntent(R.id.btn_play, actionPendingIntent(context, NytheriaWidgetCompactProvider::class.java, CMD_PLAY_PAUSE, 103))
        views.setOnClickPendingIntent(R.id.btn_next, actionPendingIntent(context, NytheriaWidgetCompactProvider::class.java, CMD_NEXT, 104))
        views.setOnClickPendingIntent(R.id.btn_queue, openAppIntent(context, 105))
        return views
    }

    fun buildAdvancedViews(context: Context): RemoteViews {
        val s = NytheriaPlaybackManager.state.value
        val track = s.currentTrack
        val views = RemoteViews(context.packageName, R.layout.widget_nytheria_advanced)
        views.setImageViewResource(R.id.widget_bg_image, getWallpaperDrawable(context))
        views.setImageViewResource(R.id.widget_cover, track?.coverRes ?: R.drawable.img_cover_midnight)
        views.setTextViewText(R.id.widget_title, track?.title ?: "Nytheria")
        views.setTextViewText(R.id.widget_artist, track?.artist ?: "<unknown>")
        views.setProgressBar(R.id.widget_progress, 100, (s.progress * 100).toInt(), false)
        views.setTextViewText(R.id.widget_time, "${formatDuration(s.positionMs)} / ${formatDuration(s.durationMs)}")
        views.setImageViewResource(R.id.btn_play, if (s.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play)
        views.setImageViewResource(R.id.btn_like, if (track?.isLiked == true) R.drawable.ic_w_like_filled else R.drawable.ic_w_like)

        views.setOnClickPendingIntent(R.id.widget_cover, openAppIntent(context, 200))
        views.setOnClickPendingIntent(R.id.btn_like, actionPendingIntent(context, NytheriaWidgetAdvancedProvider::class.java, CMD_LIKE, 201))
        views.setOnClickPendingIntent(R.id.btn_shuffle, actionPendingIntent(context, NytheriaWidgetAdvancedProvider::class.java, CMD_SHUFFLE, 202))
        views.setOnClickPendingIntent(R.id.btn_prev, actionPendingIntent(context, NytheriaWidgetAdvancedProvider::class.java, CMD_PREV, 203))
        views.setOnClickPendingIntent(R.id.btn_play, actionPendingIntent(context, NytheriaWidgetAdvancedProvider::class.java, CMD_PLAY_PAUSE, 204))
        views.setOnClickPendingIntent(R.id.btn_next, actionPendingIntent(context, NytheriaWidgetAdvancedProvider::class.java, CMD_NEXT, 205))
        views.setOnClickPendingIntent(R.id.btn_queue, openAppIntent(context, 206))
        return views
    }

    fun buildFullViews(context: Context, appWidgetId: Int): RemoteViews {
        val s = NytheriaPlaybackManager.state.value
        val track = s.currentTrack
        val views = RemoteViews(context.packageName, R.layout.widget_nytheria_full)
        views.setImageViewResource(R.id.widget_bg_image, getWallpaperDrawable(context))
        views.setImageViewResource(R.id.widget_cover, track?.coverRes ?: R.drawable.img_cover_midnight)
        views.setTextViewText(R.id.widget_title, track?.title ?: "The Nasty Boyz - Angel")
        views.setTextViewText(R.id.widget_artist, track?.artist ?: "<unknown>")
        views.setProgressBar(R.id.widget_progress, 100, (s.progress * 100).toInt(), false)
        views.setImageViewResource(R.id.btn_play, if (s.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play)
        views.setImageViewResource(R.id.btn_like, if (track?.isLiked == true) R.drawable.ic_w_like_filled else R.drawable.ic_w_like)

        val searchMode = s.widgetTabSearch
        views.setInt(R.id.tab_queue, "setBackgroundResource", if (!searchMode) R.drawable.bg_widget_tab_active else 0)
        views.setInt(R.id.tab_search, "setBackgroundResource", if (searchMode) R.drawable.bg_widget_tab_active else 0)
        views.setViewVisibility(R.id.widget_search_bar, if (searchMode) View.VISIBLE else View.GONE)
        views.setTextViewText(
            R.id.widget_search_query,
            s.widgetSearchQuery.ifBlank { "Toca para buscar (ej. EV 1001)…" }
        )

        val headerText = if (searchMode) {
            if (s.widgetSearchQuery.isBlank()) "Resultados (${s.queue.size})"
            else "Resultados para \"${s.widgetSearchQuery}\""
        } else {
            "Cola actual (${s.currentIndex + 1}/${s.queue.size})"
        }
        views.setTextViewText(R.id.widget_queue_header, headerText)

        // Bind scrollable ListView adapter
        val serviceIntent = Intent(context, NytheriaQueueRemoteViewsService::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
        }
        views.setRemoteAdapter(R.id.widget_queue_list, serviceIntent)

        val rowClickTemplate = Intent(context, NytheriaWidgetFullProvider::class.java).apply {
            action = ACTION_WIDGET
            putExtra(EXTRA_CMD, CMD_JUMP)
        }
        val templatePI = PendingIntent.getBroadcast(
            context,
            399,
            rowClickTemplate,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        views.setPendingIntentTemplate(R.id.widget_queue_list, templatePI)

        val searchIntent = Intent(context, QuickSearchActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val searchPI = PendingIntent.getActivity(
            context,
            310,
            searchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        views.setOnClickPendingIntent(R.id.widget_cover, openAppIntent(context, 300))
        views.setOnClickPendingIntent(R.id.widget_open_all, openAppIntent(context, 301))
        views.setOnClickPendingIntent(R.id.btn_like, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_LIKE, 302))
        views.setOnClickPendingIntent(R.id.btn_prev, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_PREV, 303))
        views.setOnClickPendingIntent(R.id.btn_play, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_PLAY_PAUSE, 304))
        views.setOnClickPendingIntent(R.id.btn_next, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_NEXT, 305))
        views.setOnClickPendingIntent(R.id.btn_queue, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_TAB_QUEUE, 306))
        views.setOnClickPendingIntent(R.id.tab_queue, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_TAB_QUEUE, 307))
        views.setOnClickPendingIntent(R.id.tab_search, actionPendingIntent(context, NytheriaWidgetFullProvider::class.java, CMD_TAB_SEARCH, 308))
        views.setOnClickPendingIntent(R.id.widget_search_bar, searchPI)
        return views
    }
}
