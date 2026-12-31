package com.example.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class NytheriaPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "nytheria_playback"
        const val NOTIFICATION_ID = 1001
        const val ACTION_SYNC = "com.example.nytheria.SYNC"
        const val ACTION_UPDATE_NOTIFICATION = "com.example.nytheria.UPDATE_NOTIFICATION"
        const val ACTION_PLAY_PAUSE = "com.example.nytheria.PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.nytheria.NEXT"
        const val ACTION_PREV = "com.example.nytheria.PREV"
        const val ACTION_LIKE = "com.example.nytheria.LIKE"
    }

    override fun onCreate() {
        super.onCreate()
        NytheriaPlaybackManager.init(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> NytheriaPlaybackManager.togglePlayPause()
            ACTION_NEXT -> NytheriaPlaybackManager.next()
            ACTION_PREV -> NytheriaPlaybackManager.previous()
            ACTION_LIKE -> NytheriaPlaybackManager.toggleLike()
        }
        val notification = buildNotification()
        if (NytheriaPlaybackManager.state.value.isPlaying) {
            startForeground(NOTIFICATION_ID, notification)
        } else {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, notification)
            stopForeground(STOP_FOREGROUND_DETACH)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
                description = "Controles de reproducción en segundo plano"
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
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_w_play)
            .setContentTitle(track?.title ?: "Nytheria")
            .setContentText(track?.artist ?: "Reproductor cinematográfico")
            .setContentIntent(openAppIntent)
            .setOngoing(state.isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(R.drawable.ic_w_prev, "Anterior", servicePendingIntent(ACTION_PREV, 1))
            .addAction(
                if (state.isPlaying) R.drawable.ic_w_pause else R.drawable.ic_w_play,
                if (state.isPlaying) "Pausa" else "Reproducir",
                servicePendingIntent(ACTION_PLAY_PAUSE, 2)
            )
            .addAction(R.drawable.ic_w_next, "Siguiente", servicePendingIntent(ACTION_NEXT, 3))
            .build()
    }
}
