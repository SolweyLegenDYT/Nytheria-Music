package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NytheriaSettings
import com.example.playback.NytheriaPlaybackManager
import com.example.ui.screens.LockScreenPreview
import com.example.ui.theme.NytheriaTheme

class LockScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NytheriaPlaybackManager.init(this)

        setContent {
            val playback by NytheriaPlaybackManager.state.collectAsStateWithLifecycle()
            NytheriaTheme {
                LockScreenPreview(
                    settings = NytheriaSettings(),
                    playback = playback,
                    onPlayPause = { NytheriaPlaybackManager.togglePlayPause() },
                    onNext = { NytheriaPlaybackManager.next() },
                    onPrev = { NytheriaPlaybackManager.previous() },
                    onToggleLike = { NytheriaPlaybackManager.toggleLike() },
                    onClose = { finish() }
                )
            }
        }
    }
}
