package com.example.playback

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.data.MediaItem
import com.example.data.SampleCatalog
import com.example.widget.WidgetStateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val queue: List<MediaItem> = SampleCatalog.demoTracks,
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 84_000L,
    val durationMs: Long = SampleCatalog.demoTracks.firstOrNull()?.durationMs ?: 410_000L,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0, // 0 off, 1 all, 2 one
    val isVideoMode: Boolean = false,
    val bassLevel: Float = 0.35f,
    val playbackSpeed: Float = 1.0f,
    val speedLabel: String = "1.0x",
    val lockScreenEnabled: Boolean = true,
    val sleepTimerRemainingSec: Int? = null,
    val widgetTabSearch: Boolean = false,
    val widgetSearchQuery: String = ""
) {
    val currentTrack: MediaItem? get() = queue.getOrNull(currentIndex)
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val currentLyricText: String
        get() {
            val lyrics = currentTrack?.lyrics ?: return ""
            if (lyrics.isEmpty()) return ""
            val cycle = (lyrics.last().timestampMs + 8000L).coerceAtLeast(1L)
            val looped = positionMs % cycle
            return lyrics.lastOrNull { it.timestampMs <= looped }?.text ?: lyrics.first().text
        }
}

object NytheriaPlaybackManager {
    private const val TAG = "NytheriaPlayback"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var appContext: Context? = null
    private var tickerJob: Job? = null
    private var lastWidgetPushMs = 0L

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun setQueue(tracks: List<MediaItem>, startIndex: Int = 0, autoPlay: Boolean = true) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        _state.update {
            it.copy(
                queue = tracks,
                currentIndex = safeIdx,
                positionMs = 0L,
                durationMs = tracks[safeIdx].durationMs,
                isPlaying = autoPlay
            )
        }
        prepareAndPlayCurrent(autoPlay)
        pushWidgetsAndService(force = true)
    }

    fun mergeDeviceMedia(deviceTracks: List<MediaItem>) {
        if (deviceTracks.isEmpty()) return
        val currentId = _state.value.currentTrack?.id
        val combined = deviceTracks + SampleCatalog.demoTracks.filter { demo ->
            deviceTracks.none { it.title.equals(demo.title, ignoreCase = true) && it.artist.equals(demo.artist, ignoreCase = true) }
        }
        val idx = combined.indexOfFirst { it.id == currentId }.takeIf { it >= 0 } ?: 0
        _state.update { it.copy(queue = combined, currentIndex = idx) }
        pushWidgetsAndService(force = true)
    }

    fun playTrack(track: MediaItem) {
        val currentQueue = _state.value.queue
        val idx = currentQueue.indexOfFirst { it.id == track.id }
        if (idx >= 0) {
            jumpToIndex(idx, autoPlay = true)
        } else {
            val newQueue = listOf(track) + currentQueue
            setQueue(newQueue, startIndex = 0, autoPlay = true)
        }
    }

    fun jumpToIndex(index: Int, autoPlay: Boolean = true) {
        val q = _state.value.queue
        if (q.isEmpty()) return
        val safeIdx = index.coerceIn(0, q.lastIndex)
        _state.update {
            it.copy(
                currentIndex = safeIdx,
                positionMs = 0L,
                durationMs = q[safeIdx].durationMs,
                isPlaying = autoPlay
            )
        }
        prepareAndPlayCurrent(autoPlay)
        pushWidgetsAndService(force = true)
    }

    fun togglePlayPause() {
        val nowPlaying = !_state.value.isPlaying
        _state.update { it.copy(isPlaying = nowPlaying) }
        val mp = mediaPlayer
        if (mp != null && _state.value.currentTrack?.contentUri != null) {
            runCatching {
                if (nowPlaying) mp.start() else mp.pause()
            }
        }
        if (nowPlaying) startTicker() else stopTicker()
        pushWidgetsAndService(force = true)
    }

    fun next() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        val nextIdx = if (s.shuffle && s.queue.size > 1) {
            generateSequence { (0 until s.queue.size).random() }.first { it != s.currentIndex }
        } else {
            (s.currentIndex + 1) % s.queue.size
        }
        jumpToIndex(nextIdx, autoPlay = true)
    }

    fun previous() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        if (s.positionMs > 5000L) {
            seekTo(0L)
            return
        }
        val prevIdx = if (s.currentIndex - 1 < 0) s.queue.lastIndex else s.currentIndex - 1
        jumpToIndex(prevIdx, autoPlay = true)
    }

    fun seekTo(positionMs: Long) {
        val dur = _state.value.durationMs.coerceAtLeast(1L)
        val clamped = positionMs.coerceIn(0L, dur)
        _state.update { it.copy(positionMs = clamped) }
        runCatching {
            if (_state.value.currentTrack?.contentUri != null) {
                mediaPlayer?.seekTo(clamped.toInt())
            }
        }
        pushWidgetsAndService(force = true)
    }

    fun toggleLike(trackId: String? = null) {
        val targetId = trackId ?: _state.value.currentTrack?.id ?: return
        _state.update { s ->
            s.copy(
                queue = s.queue.map {
                    if (it.id == targetId) it.copy(isLiked = !it.isLiked) else it
                }
            )
        }
        pushWidgetsAndService(force = true)
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffle = !it.shuffle) }
        pushWidgetsAndService(force = true)
    }

    fun cycleRepeat() {
        _state.update { it.copy(repeatMode = (it.repeatMode + 1) % 3) }
    }

    fun toggleVideoMode(enabled: Boolean? = null) {
        _state.update { it.copy(isVideoMode = enabled ?: !it.isVideoMode) }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        _state.update { it.copy(sleepTimerRemainingSec = minutes?.let { m -> m * 60 }) }
    }

    fun setPlaybackSpeed(speed: Float, label: String) {
        val clamped = speed.coerceIn(0.6f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped, speedLabel = label) }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.playbackParams = mp.playbackParams.setSpeed(clamped).setPitch(clamped)
                    }
                }
            }
        }
        pushWidgetsAndService(force = true)
    }

    fun setLockScreenEnabled(enabled: Boolean) {
        _state.update { it.copy(lockScreenEnabled = enabled) }
        val ctx = appContext ?: return
        if (enabled) {
            showNotificationNow(ctx)
        }
    }

    fun showNotificationNow(context: Context) {
        init(context)
        runCatching {
            val intent = Intent(context, NytheriaPlaybackService::class.java).apply {
                action = NytheriaPlaybackService.ACTION_SHOW_NOW
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && _state.value.isPlaying) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    fun setWidgetTabSearch(searchMode: Boolean) {
        _state.update { it.copy(widgetTabSearch = searchMode) }
        pushWidgetsAndService(force = true)
    }

    fun setWidgetSearchQuery(query: String) {
        _state.update { it.copy(widgetSearchQuery = query, widgetTabSearch = true) }
        pushWidgetsAndService(force = true)
    }

    private fun prepareAndPlayCurrent(autoPlay: Boolean) {
        releasePlayer()
        val track = _state.value.currentTrack ?: return
        val uriString = track.contentUri
        val ctx = appContext
        if (uriString != null && ctx != null) {
            runCatching {
                mediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(ctx, Uri.parse(uriString))
                    setOnPreparedListener { mp ->
                        _state.update { it.copy(durationMs = mp.duration.toLong().coerceAtLeast(1000L)) }
                        if (autoPlay) {
                            mp.start()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val spd = _state.value.playbackSpeed
                                if (spd != 1.0f) {
                                    runCatching { mp.playbackParams = mp.playbackParams.setSpeed(spd).setPitch(spd) }
                                }
                            }
                        }
                        pushWidgetsAndService(force = true)
                    }
                    setOnCompletionListener {
                        when (_state.value.repeatMode) {
                            2 -> jumpToIndex(_state.value.currentIndex, true)
                            else -> next()
                        }
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.w(TAG, "MediaPlayer error $what/$extra")
                        false
                    }
                    prepareAsync()
                }
            }.onFailure {
                Log.w(TAG, "Could not prepare local URI playback, keeping clock mode", it)
            }
        }
        if (autoPlay) startTicker() else stopTicker()
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            var tick = 0L
            while (isActive && _state.value.isPlaying) {
                delay(200L)
                tick += 1
                val s = _state.value
                val track = s.currentTrack
                val hasRealPlayer = track?.contentUri != null && mediaPlayer != null
                val nextPos = if (hasRealPlayer) {
                    runCatching { mediaPlayer?.currentPosition?.toLong() ?: s.positionMs }.getOrDefault(s.positionMs)
                } else {
                    s.positionMs + (200L * s.playbackSpeed).toLong()
                }

                // Bass envelope synced loosely to track BPM and speed preset
                val bpm = ((track?.bpm ?: 118) * s.playbackSpeed).toInt().coerceIn(55, 220)
                val beatPhase = ((nextPos * bpm) / 60_000.0) % 1.0
                val bass = (Math.pow(1.0 - beatPhase, 2.2) * 0.85 + 0.15).toFloat().coerceIn(0f, 1f)

                var remaining = s.sleepTimerRemainingSec
                if (tick % 5L == 0L && remaining != null) {
                    remaining = (remaining - 1).coerceAtLeast(0)
                    if (remaining == 0) {
                        _state.update { it.copy(isPlaying = false, sleepTimerRemainingSec = null) }
                        runCatching { mediaPlayer?.pause() }
                        pushWidgetsAndService(force = true)
                        break
                    }
                }

                if (!hasRealPlayer && nextPos >= s.durationMs) {
                    if (s.repeatMode == 2) {
                        _state.update { it.copy(positionMs = 0L, bassLevel = bass, sleepTimerRemainingSec = remaining) }
                    } else {
                        next()
                        continue
                    }
                } else {
                    _state.update { it.copy(positionMs = nextPos, bassLevel = bass, sleepTimerRemainingSec = remaining) }
                }

                if (tick % 5L == 0L) {
                    pushWidgetsAndService(force = false)
                }
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
        _state.update { it.copy(bassLevel = 0.2f) }
    }

    fun pushWidgetsAndService(force: Boolean) {
        val ctx = appContext ?: return
        val now = System.currentTimeMillis()
        if (!force && now - lastWidgetPushMs < 1000L) return
        lastWidgetPushMs = now

        WidgetStateHelper.updateAllWidgets(ctx)
        if (_state.value.isPlaying) {
            runCatching {
                val intent = Intent(ctx, NytheriaPlaybackService::class.java).apply {
                    action = NytheriaPlaybackService.ACTION_SYNC
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ctx.startForegroundService(intent)
                } else {
                    ctx.startService(intent)
                }
            }
        } else {
            runCatching {
                val intent = Intent(ctx, NytheriaPlaybackService::class.java).apply {
                    action = NytheriaPlaybackService.ACTION_UPDATE_NOTIFICATION
                }
                ctx.startService(intent)
            }
        }
    }
}
