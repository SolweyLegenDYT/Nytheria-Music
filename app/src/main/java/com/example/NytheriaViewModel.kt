package com.example

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiMoodVisual
import com.example.data.AiPlaylistResult
import com.example.data.DeviceMediaScanner
import com.example.data.MediaItem
import com.example.data.NytheriaAiRepository
import com.example.data.NytheriaSettings
import com.example.data.SettingsDataStore
import com.example.data.WidgetSizeType
import com.example.playback.NytheriaPlaybackManager
import com.example.ui.components.AiUiState
import com.example.widget.NytheriaWidgetAdvancedProvider
import com.example.widget.NytheriaWidgetCompactProvider
import com.example.widget.NytheriaWidgetFullProvider
import com.example.widget.WidgetStateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NytheriaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsDataStore(application)
    private val aiRepository = NytheriaAiRepository()

    val playbackState = NytheriaPlaybackManager.state

    val settings: StateFlow<NytheriaSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NytheriaSettings())

    private val _aiMood = MutableStateFlow<AiMoodVisual?>(null)
    val aiMood: StateFlow<AiMoodVisual?> = _aiMood.asStateFlow()

    private val _aiMoodLoading = MutableStateFlow(false)
    val aiMoodLoading: StateFlow<Boolean> = _aiMoodLoading.asStateFlow()

    private val _aiPlaylistState = MutableStateFlow<AiUiState<AiPlaylistResult>>(AiUiState.Idle)
    val aiPlaylistState: StateFlow<AiUiState<AiPlaylistResult>> = _aiPlaylistState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        NytheriaPlaybackManager.init(application)
    }

    fun updateSettings(newSettings: NytheriaSettings) {
        viewModelScope.launch {
            settingsStore.save(newSettings)
            NytheriaPlaybackManager.setLockScreenEnabled(newSettings.lockScreenControls)
            WidgetStateHelper.saveWallpaperPrefs(getApplication(), newSettings.backgroundPreset, newSettings.widgetOpacity)
            if (newSettings.lockScreenControls) {
                NytheriaPlaybackManager.showNotificationNow(getApplication())
            }
        }
    }

    fun showNotificationPanelNow() {
        NytheriaPlaybackManager.showNotificationNow(getApplication())
        toast("Controles enviados al panel de notificaciones")
    }

    fun updateEqBand(index: Int, value: Float) {
        val current = settings.value
        val updated = current.eqBands.toMutableList()
        if (index in updated.indices) {
            updated[index] = value.coerceIn(0f, 1f)
            updateSettings(current.copy(eqBands = updated))
        }
    }

    fun scanDeviceMedia() {
        viewModelScope.launch {
            val found = DeviceMediaScanner.scanAllMedia(getApplication())
            if (found.isNotEmpty()) {
                NytheriaPlaybackManager.mergeDeviceMedia(found)
                toast("Escaneados ${found.size} archivos de tu celular")
            } else {
                toast("No se hallaron archivos locales aún. Usa Importar archivo.")
            }
        }
    }

    fun importDocument(uri: Uri) {
        val item = DeviceMediaScanner.fromPickedDocument(getApplication(), uri) ?: return
        NytheriaPlaybackManager.playTrack(item)
        toast("Añadido: ${item.title}")
    }

    fun setCustomBackground(uri: Uri, isVideo: Boolean) {
        updateSettings(
            settings.value.copy(
                customBgUri = uri.toString(),
                customBgIsVideo = isVideo
            )
        )
        toast(if (isVideo) "Fondo de video vivo aplicado" else "Fondo personalizado aplicado")
    }

    fun analyzeCurrentTrackMood() {
        val track = playbackState.value.currentTrack ?: return
        viewModelScope.launch {
            _aiMoodLoading.value = true
            aiRepository.analyzeTrackMood(track)
                .onSuccess { mood ->
                    _aiMood.value = mood
                    toast("Fondo AI: ${mood.sceneName}")
                }
                .onFailure { err ->
                    toast("IA no disponible: ${err.localizedMessage ?: "reintenta"}")
                }
            _aiMoodLoading.value = false
        }
    }

    fun generateAiPlaylist(prompt: String) {
        viewModelScope.launch {
            _aiPlaylistState.value = AiUiState.Loading
            aiRepository.generatePlaylist(prompt, playbackState.value.queue)
                .onSuccess { result ->
                    _aiPlaylistState.value = AiUiState.Success(result)
                }
                .onFailure { err ->
                    _aiPlaylistState.value = AiUiState.Error(err.localizedMessage ?: "No se pudo conectar con DJ AI.")
                }
        }
    }

    fun playTracks(tracks: List<MediaItem>) {
        if (tracks.isEmpty()) return
        NytheriaPlaybackManager.setQueue(tracks, 0, autoPlay = true)
    }

    fun pinWidget(type: WidgetSizeType) {
        val ctx = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(ctx)
        val provider = when (type) {
            WidgetSizeType.COMPACT -> ComponentName(ctx, NytheriaWidgetCompactProvider::class.java)
            WidgetSizeType.ADVANCED -> ComponentName(ctx, NytheriaWidgetAdvancedProvider::class.java)
            WidgetSizeType.FULL -> ComponentName(ctx, NytheriaWidgetFullProvider::class.java)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(provider, null, null)
            toast("Solicitando fijar Widget ${type.sizeLabel} en inicio")
        } else {
            toast("Añade Nytheria ${type.sizeLabel} desde el menú de Widgets de tu launcher")
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun toast(msg: String) {
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }
}
