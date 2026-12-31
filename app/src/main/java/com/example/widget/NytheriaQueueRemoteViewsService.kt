package com.example.widget

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.R
import com.example.data.MediaItem
import com.example.playback.NytheriaPlaybackManager

class NytheriaQueueRemoteViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return QueueRemoteViewsFactory(applicationContext)
    }
}

private class QueueRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private var displayedItems: List<Pair<Int, MediaItem>> = emptyList()

    override fun onCreate() {
        loadItems()
    }

    override fun onDataSetChanged() {
        loadItems()
    }

    private fun loadItems() {
        val s = NytheriaPlaybackManager.state.value
        val indexed = s.queue.mapIndexed { idx, item -> idx to item }
        displayedItems = if (s.widgetTabSearch && s.widgetSearchQuery.isNotBlank()) {
            val q = s.widgetSearchQuery.trim().lowercase()
            indexed.filter { (_, item) ->
                item.title.lowercase().contains(q) ||
                    item.artist.lowercase().contains(q) ||
                    item.album.lowercase().contains(q)
            }
        } else {
            indexed
        }
    }

    override fun onDestroy() {
        displayedItems = emptyList()
    }

    override fun getCount(): Int = displayedItems.size

    override fun getViewAt(position: Int): RemoteViews? {
        val (originalIdx, item) = displayedItems.getOrNull(position) ?: return null
        val currentIdx = NytheriaPlaybackManager.state.value.currentIndex
        val isCurrent = originalIdx == currentIdx

        val rv = RemoteViews(context.packageName, R.layout.widget_queue_row)
        rv.setTextViewText(R.id.row_number, if (isCurrent) "ılıl" else "${position + 1}")
        rv.setTextColor(R.id.row_number, if (isCurrent) Color.parseColor("#FFC084FC") else Color.parseColor("#CCFFFFFF"))
        rv.setImageViewResource(R.id.row_cover, item.coverRes)
        rv.setTextViewText(R.id.row_title, item.title)
        rv.setTextViewText(R.id.row_artist, item.artist)
        rv.setTextViewText(R.id.row_duration, item.durationText)
        rv.setInt(R.id.row_root, "setBackgroundResource", if (isCurrent) R.drawable.bg_widget_row_active else 0)

        val fillIntent = Intent().apply {
            putExtra(WidgetStateHelper.EXTRA_CMD, WidgetStateHelper.CMD_JUMP)
            putExtra(WidgetStateHelper.EXTRA_INDEX, originalIdx)
        }
        rv.setOnClickFillInIntent(R.id.row_root, fillIntent)
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = false
}
