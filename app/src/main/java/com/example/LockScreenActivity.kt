package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NytheriaSettings
import com.example.data.SettingsDataStore
import com.example.playback.NytheriaPlaybackManager
import com.example.ui.screens.LockScreenPreview
import com.example.ui.theme.NytheriaTheme

class LockScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure activity wakes and displays above the device keyguard on all Android versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        enableEdgeToEdge()
        NytheriaPlaybackManager.init(this)
        val settingsStore = SettingsDataStore(this)

        setContent {
            val playback by NytheriaPlaybackManager.state.collectAsStateWithLifecycle()
            val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle(initialValue = NytheriaSettings())
            NytheriaTheme(
                themeMode = settings.themeMode,
                accentHex = settings.accentHex,
                secondaryHex = settings.visualThemePreset.secondaryHex,
                fontChoice = settings.fontChoice,
                buttonShape = settings.buttonShape
            ) {
                LockScreenPreview(
                    settings = settings,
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
