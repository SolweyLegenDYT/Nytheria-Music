package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.playback.NytheriaPlaybackManager
import com.example.ui.components.AiDjDialog
import com.example.ui.components.AuraDynamicIsland
import com.example.ui.components.EqualizerDialog
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.LiveBackground
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NytheriaTab
import com.example.ui.components.SleepTimerDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LockScreenPreview
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WidgetsScreen
import com.example.ui.theme.NytheriaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        NytheriaPlaybackManager.init(this)

        setContent {
            NytheriaAppRoot()
        }
    }
}

@Composable
private fun NytheriaAppRoot(vm: NytheriaViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val playback by vm.playbackState.collectAsStateWithLifecycle()
    val aiMood by vm.aiMood.collectAsStateWithLifecycle()
    val aiMoodLoading by vm.aiMoodLoading.collectAsStateWithLifecycle()
    val aiPlaylistState by vm.aiPlaylistState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(NytheriaTab.HOME) }
    var showSearch by remember { mutableStateOf(false) }
    var showLockPreview by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showAiDjDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker for custom gallery image & video wallpapers
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.setCustomBackground(it, isVideo = false) }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.setCustomBackground(it, isVideo = true) }
    }

    // Zero-permission SAF document importer for any audio/video file
    val documentImporter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            runCatching { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            vm.importDocument(it)
        }
    }

    // Runtime permission launcher for MediaStore device scanning
    val scanPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        vm.scanDeviceMedia()
    }

    // Runtime permission launcher for Android 13+ notification panel & lock screen card
    val notifPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.showNotificationPanelNow()
    }

    val requestShowNotification = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (granted) vm.showNotificationPanelNow() else notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.showNotificationPanelNow()
        }
    }

    val requestScan = {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val allGranted = perms.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
        if (allGranted) vm.scanDeviceMedia() else scanPermissionLauncher.launch(perms)
    }

    NytheriaTheme(
        themeMode = settings.themeMode,
        accentHex = settings.accentHex,
        secondaryHex = settings.visualThemePreset.secondaryHex,
        fontChoice = settings.fontChoice,
        buttonShape = settings.buttonShape
    ) {
        if (showLockPreview) {
            LockScreenPreview(
                settings = settings,
                playback = playback,
                onPlayPause = { NytheriaPlaybackManager.togglePlayPause() },
                onNext = { NytheriaPlaybackManager.next() },
                onPrev = { NytheriaPlaybackManager.previous() },
                onToggleLike = { NytheriaPlaybackManager.toggleLike() },
                onClose = { showLockPreview = false }
            )
            return@NytheriaTheme
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Persistent Live Parallax Background applied everywhere in the app
            LiveBackground(
                settings = settings,
                aiMood = aiMood,
                bassLevel = playback.bassLevel,
                reduceMotion = settings.lockReduceMotion
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (showSearch) {
                    SearchScreen(
                        playback = playback,
                        onBack = { showSearch = false },
                        onPlayTrack = { track ->
                            NytheriaPlaybackManager.playTrack(track)
                        },
                        onOpenAiDj = { showAiDjDialog = true }
                    )
                } else {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content"
                    ) { tab ->
                        when (tab) {
                            NytheriaTab.HOME -> HomeScreen(
                                playback = playback,
                                onOpenSearch = { showSearch = true },
                                onOpenAiDj = { showAiDjDialog = true },
                                onOpenWidgets = { currentTab = NytheriaTab.WIDGETS },
                                onOpenSettings = { currentTab = NytheriaTab.SETTINGS },
                                onScanDevice = requestScan,
                                onPlayTrack = { NytheriaPlaybackManager.playTrack(it) },
                                onToggleLike = { NytheriaPlaybackManager.toggleLike(it) },
                                onOpenPlayer = { currentTab = NytheriaTab.PLAYER }
                            )
                            NytheriaTab.LIBRARY -> LibraryScreen(
                                playback = playback,
                                onScanDevice = requestScan,
                                onImportFile = { documentImporter.launch(arrayOf("audio/*", "video/*")) },
                                onPlayTrack = { NytheriaPlaybackManager.playTrack(it) },
                                onOpenPlayer = { currentTab = NytheriaTab.PLAYER }
                            )
                            NytheriaTab.PLAYER -> PlayerScreen(
                                playback = playback,
                                settings = settings,
                                aiMood = aiMood,
                                aiMoodLoading = aiMoodLoading,
                                onBack = { currentTab = NytheriaTab.HOME },
                                onPlayPause = { NytheriaPlaybackManager.togglePlayPause() },
                                onNext = { NytheriaPlaybackManager.next() },
                                onPrev = { NytheriaPlaybackManager.previous() },
                                onSeek = { NytheriaPlaybackManager.seekTo(it) },
                                onToggleLike = { NytheriaPlaybackManager.toggleLike() },
                                onToggleShuffle = { NytheriaPlaybackManager.toggleShuffle() },
                                onCycleRepeat = { NytheriaPlaybackManager.cycleRepeat() },
                                onToggleVideoMode = { NytheriaPlaybackManager.toggleVideoMode() },
                                onSelectSpeed = { spd, label -> NytheriaPlaybackManager.setPlaybackSpeed(spd, label) },
                                onSelectTrack = { NytheriaPlaybackManager.playTrack(it) },
                                onAnalyzeAiMood = { vm.analyzeCurrentTrackMood() },
                                onOpenEq = { showEqDialog = true },
                                onOpenTimer = { showTimerDialog = true }
                            )
                            NytheriaTab.WIDGETS -> WidgetsScreen(
                                playback = playback,
                                settings = settings,
                                onUpdateSettings = { vm.updateSettings(it) },
                                onPinWidget = { vm.pinWidget(it) },
                                onPlayPause = { NytheriaPlaybackManager.togglePlayPause() },
                                onNext = { NytheriaPlaybackManager.next() },
                                onPrev = { NytheriaPlaybackManager.previous() },
                                onToggleLike = { NytheriaPlaybackManager.toggleLike() },
                                onToggleShuffle = { NytheriaPlaybackManager.toggleShuffle() },
                                onJumpToIndex = { NytheriaPlaybackManager.jumpToIndex(it, true) }
                            )
                            NytheriaTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                playback = playback,
                                onUpdateSettings = { vm.updateSettings(it) },
                                onPickImage = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                onPickVideo = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                                onOpenLockPreview = { showLockPreview = true },
                                onLaunchRealLockScreen = {
                                    context.startActivity(Intent(context, LockScreenActivity::class.java))
                                },
                                onShowNotification = requestShowNotification,
                                onOpenEq = { showEqDialog = true },
                                onOpenTimer = { showTimerDialog = true },
                                onApplyChanges = {
                                    vm.updateSettings(settings)
                                    requestShowNotification()
                                }
                            )
                        }
                    }
                }
            }

            // Floating Aura Dynamic Island when playing on non-player screens
            if ((currentTab != NytheriaTab.PLAYER || showSearch) && playback.isPlaying) {
                playback.currentTrack?.let { track ->
                    AuraDynamicIsland(
                        track = track,
                        isPlaying = playback.isPlaying,
                        bassLevel = playback.bassLevel,
                        lyricText = playback.currentLyricText,
                        speedLabel = playback.speedLabel,
                        onClickOpenPlayer = {
                            showSearch = false
                            currentTab = NytheriaTab.PLAYER
                        },
                        onTogglePlay = { NytheriaPlaybackManager.togglePlayPause() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 6.dp)
                    )
                }
            }

            // Floating Mini-Player (hidden on full cinematic PlayerScreen)
            if (currentTab != NytheriaTab.PLAYER || showSearch) {
                playback.currentTrack?.let { track ->
                    MiniPlayerBar(
                        track = track,
                        isPlaying = playback.isPlaying,
                        progress = playback.progress,
                        onClickOpen = {
                            showSearch = false
                            currentTab = NytheriaTab.PLAYER
                        },
                        onPrev = { NytheriaPlaybackManager.previous() },
                        onPlayPause = { NytheriaPlaybackManager.togglePlayPause() },
                        onNext = { NytheriaPlaybackManager.next() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 114.dp)
                    )
                }
            }

            // Custom Floating Glass Bottom Navigation Bar
            if (currentTab != NytheriaTab.PLAYER || showSearch) {
                FloatingGlassBottomBar(
                    currentTab = currentTab,
                    isPlaying = playback.isPlaying,
                    onSelectTab = { tab ->
                        showSearch = false
                        currentTab = tab
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        if (showEqDialog) {
            EqualizerDialog(
                bands = settings.eqBands,
                onUpdateBand = { idx, v -> vm.updateEqBand(idx, v) },
                onDismiss = { showEqDialog = false }
            )
        }
        if (showTimerDialog) {
            SleepTimerDialog(
                remainingSec = playback.sleepTimerRemainingSec,
                onSelectMinutes = { NytheriaPlaybackManager.setSleepTimerMinutes(it) },
                onDismiss = { showTimerDialog = false }
            )
        }
        if (showAiDjDialog) {
            AiDjDialog(
                state = aiPlaylistState,
                catalog = playback.queue,
                onGenerate = { vm.generateAiPlaylist(it) },
                onPlayPlaylist = { tracks ->
                    vm.playTracks(tracks)
                    showSearch = false
                    currentTab = NytheriaTab.PLAYER
                },
                onDismiss = { showAiDjDialog = false }
            )
        }
    }
}
