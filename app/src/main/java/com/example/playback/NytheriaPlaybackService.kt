package com.example.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState as PlatformPlaybackState
import android.os.Build
import android.os.IBinder
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.LockScreenActivity
import com.example.MainActivity
import com.example.R
import com.example.data.formatDuration
import com.example.widget.WidgetStateHelper

class NytheriaPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "nytheria_playback"
        const val NOTIFICATION_ID = 1001
        const val ACTION_SYNC = "com.example.nytheria.SYNC"
        const val ACTION_SHOW_NOW = "com.example.nytheria.SHOW_NOW"
        const val ACTION_UPDATE_NOTIFICATION = "com.example.nytheria.UPDATE_NOTIFICATION"
        const val ACTION_PLAY_PAUSE = "com.example.nytheria.PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.nytheria.NEXT"
        const val ACTION_PREV = "com.example.nytheria.PREV"
        const val ACTION_LIKE = "com.example.nytheria.LIKE"
        const val ACTION_OPEN_LOCK = "com.example.nytheria.OPEN_LOCK"
    }

    private var mediaSession: MediaSession? = null
    private var screenOffReceiver: BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        NytheriaPlaybackManager.init(this)
        createChannel()
        initMediaSession()
        registerScreenOffReceiver()
    }

    override fun onDestroy() {
        screenOffReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenOffReceiver = null
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> NytheriaPlaybackManager.togglePlayPause()
            ACTION_NEXT -> NytheriaPlaybackManager.next()
            ACTION_PREV -> NytheriaPlaybackManager.previous()
            ACTION_LIKE -> NytheriaPlaybackManager.toggleLike()
            ACTION_OPEN_LOCK -> {
                val lockIntent = Intent(this, LockScreenActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                runCatching { startActivity(lockIntent) }
            }
        }
        updateMediaSession()
        val notification = buildNotification()
        if (NytheriaPlaybackManager.state.value.isPlaying) {
            runCatching { startForeground(NOTIFICATION_ID, notification) }
                .onFailure {
                    getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, notification)
                }
        } else {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, notification)
            stopForeground(STOP_FOREGROUND_DETACH)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun initMediaSession() {
        mediaSession = MediaSession(this, "NytheriaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = NytheriaPlaybackManager.togglePlayPause()
                override fun onPause() = NytheriaPlaybackManager.togglePlayPause()
                override fun onSkipToNext() = NytheriaPlaybackManager.next()
                override fun onSkipToPrevious() = NytheriaPlaybackManager.previous()
                override fun onSeekTo(pos: Long) = NytheriaPlaybackManager.seekTo(pos)
            })
            isActive = true
        }
    }

    private fun updateMediaSession() {
        val s = NytheriaPlaybackManager.state.value
        val track = s.currentTrack ?: return
        val art = runCatching { BitmapFactory.decodeResource(resources, track.coverRes) }.getOrNull()
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, track.album)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, s.durationMs)
            .apply { if (art != null) putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art) }
            .build()
        mediaSession?.setMetadata(metadata)

        val pbState = PlatformPlaybackState.Builder()
            .setActions(
                PlatformPlaybackState.ACTION_PLAY or
                    PlatformPlaybackState.ACTION_PAUSE or
                    PlatformPlaybackState.ACTION_PLAY_PAUSE or
                    PlatformPlaybackState.ACTION_SKIP_TO_NEXT or
                    PlatformPlaybackState.ACTION_SKIP_TO_PREVIOUS or
                    PlatformPlaybackState.ACTION_SEEK_TO
            )
            .setState(
                if (s.isPlaying) PlatformPlaybackState.STATE_PLAYING else PlatformPlaybackState.STATE_PAUSED,
                s.positionMs,
                s.playbackSpeed
            )
            .build()
        mediaSession?.setPlaybackState(pbState)
    }

    private fun registerScreenOffReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_SCREEN_OFF) {
                    val s = NytheriaPlaybackManager.state.value
                    if (s.lockScreenEnabled && s.isPlaying) {
                        val lockIntent = Intent(context, LockScreenActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        runCatching { context.startActivity(lockIntent) }
                    }
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(receiver, filter)
            }
            screenOffReceiver = receiver
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                description = "Controles cinematográficos en notificaciones y pantalla de bloqueo"
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun servicePendingIntent(action: String, code: Int): PendingIntent {
        val intent = Intent(this, NytheriaPlaybackService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildNotification(): Notification {
        val state = NytheriaPlaybackManager.state.value
        val track = state.currentTrack
        val wallpaperRes = WidgetStateHelper.getWallpaperDrawable(this)

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val smallViews = RemoteViews(packageName, R.layout.notification_nytheria_small).apply {
            setImageViewResource(R.id.notif_bg, wallpaperRes)
            setImageViewResource(R.id.notif_cover, track?.coverRes ?: R.drawable.img_cover_midnight)
            setTextViewText(R.id.notif_title, track?.title ?: "Nytheria")
            setTextViewText(R.id.notif_artist, "${track?.artist ?: "<unknown>"} • NYTHERIA")
            setProgressBar(R.id.notif_progress, 100, (state.progress * 100).toInt(), false)
            setImageViewResource(R.id.notif_btn_like, if (track?.isLiked == true) R.drawable.ic_w_like_filled else R.drawable.ic_w_like)
            setImageViewResource(R.id.notif_btn_play, if (state.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play)
            setOnClickPendingIntent(R.id.notif_btn_like, servicePendingIntent(ACTION_LIKE, 11))
            setOnClickPendingIntent(R.id.notif_btn_prev, servicePendingIntent(ACTION_PREV, 12))
            setOnClickPendingIntent(R.id.notif_btn_play, servicePendingIntent(ACTION_PLAY_PAUSE, 13))
            setOnClickPendingIntent(R.id.notif_btn_next, servicePendingIntent(ACTION_NEXT, 14))
        }

        val bigViews = RemoteViews(packageName, R.layout.notification_nytheria_big).apply {
            setImageViewResource(R.id.notif_bg, wallpaperRes)
            setImageViewResource(R.id.notif_cover, track?.coverRes ?: R.drawable.img_cover_midnight)
            setTextViewText(R.id.notif_title, track?.title ?: "Nytheria")
            setTextViewText(R.id.notif_artist, track?.artist ?: "<unknown>")
            setTextViewText(R.id.notif_speed_badge, "LOSSLESS • ${state.speedLabel}")
            val lyric = state.currentLyricText.ifBlank { "Vibra con fondo vivo y audio espacial" }
            setTextViewText(R.id.notif_lyric, "♪ $lyric")
            setProgressBar(R.id.notif_progress, 100, (state.progress * 100).toInt(), false)
            setTextViewText(R.id.notif_time_pos, formatDuration(state.positionMs))
            setTextViewText(R.id.notif_time_dur, formatDuration(state.durationMs))
            setImageViewResource(R.id.notif_btn_like, if (track?.isLiked == true) R.drawable.ic_w_like_filled else R.drawable.ic_w_like)
            setImageViewResource(R.id.notif_btn_play, if (state.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play)
            setOnClickPendingIntent(R.id.notif_btn_like, servicePendingIntent(ACTION_LIKE, 21))
            setOnClickPendingIntent(R.id.notif_btn_prev, servicePendingIntent(ACTION_PREV, 22))
            setOnClickPendingIntent(R.id.notif_btn_play, servicePendingIntent(ACTION_PLAY_PAUSE, 23))
            setOnClickPendingIntent(R.id.notif_btn_next, servicePendingIntent(ACTION_NEXT, 24))
            setOnClickPendingIntent(R.id.notif_btn_lock, servicePendingIntent(ACTION_OPEN_LOCK, 25))
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_w_play)
            .setContentTitle(track?.title ?: "Nytheria")
            .setContentText(track?.artist ?: "Reproductor cinematográfico")
            .setContentIntent(openAppIntent)
            .setOngoing(state.isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCustomContentView(smallViews)
            .setCustomBigContentView(bigViews)
            .setCustomHeadsUpContentView(smallViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .build()
    }
}
