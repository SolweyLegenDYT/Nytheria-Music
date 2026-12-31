package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "NytheriaAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class NytheriaAiRepository {

    private val moodSchema = Schema.obj(
        properties = mapOf(
            "mood" to Schema.enumeration(listOf("sad", "hype", "chill", "cosmic")),
            "sceneName" to Schema.string("Short poetic visual scene name in Spanish"),
            "accentHex" to Schema.string("Vibrant neon hex color e.g. #9B5CFF"),
            "secondaryHex" to Schema.string("Secondary neon hex color e.g. #22D3EE"),
            "description" to Schema.string("1 short atmospheric sentence in Spanish")
        )
    )

    private val playlistSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Playlist title in Spanish"),
            "djIntro" to Schema.string("Short energetic DJ intro line in Spanish"),
            "transitionNote" to Schema.string("How the DJ mixes these tracks in Spanish"),
            "trackIds" to Schema.array(Schema.string("Exact IDs from the provided catalog"))
        )
    )

    private fun moodConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = moodSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun playlistConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = playlistSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryMoodModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = moodConfig(ThinkingLevel.LOW))
    }
    private val fallbackMoodModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = moodConfig(ThinkingLevel.MINIMAL))
    }

    private val primaryPlaylistModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = playlistConfig(ThinkingLevel.LOW))
    }
    private val fallbackPlaylistModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = playlistConfig(ThinkingLevel.MINIMAL))
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeTrackMood(track: MediaItem): Result<AiMoodVisual> = try {
        val prompt = """
            Analiza la vibra visual cinematográfica de esta canción para generar su fondo LIVE en Nytheria:
            Título: ${track.title}
            Artista: ${track.artist}
            Álbum: ${track.album}
            Formato: ${track.format}
            Reglas: triste = "sad" (lluvia neón), hype/energética = "hype" (ciudad futurista), chill/relajada = "chill" (atardecer), espacial/misteriosa = "cosmic".
        """.trimIndent()

        val jsonText = runWithFallback(primaryMoodModel, fallbackMoodModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        if (jsonText.isBlank()) {
            Result.failure(IllegalStateException("El modelo devolvió una respuesta vacía."))
        } else {
            val json = JSONObject(jsonText)
            Result.success(
                AiMoodVisual(
                    mood = json.optString("mood", "chill"),
                    sceneName = json.optString("sceneName", "Lluvia Neón"),
                    accentHex = json.optString("accentHex", "#9B5CFF"),
                    secondaryHex = json.optString("secondaryHex", "#22D3EE"),
                    description = json.optString("description", "Escena visual adaptada al ritmo.")
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "analyzeTrackMood failed", e)
        Result.failure(e)
    }

    suspend fun generatePlaylist(userPrompt: String, catalog: List<MediaItem>): Result<AiPlaylistResult> = try {
        val listing = catalog.take(40).joinToString("\n") {
            "- id=${it.id} | title=${it.title} | artist=${it.artist} | format=${it.format} | kind=${it.kind} | mood=${it.moodTag}"
        }
        val prompt = """
            Eres DJ AI de NYTHERIA, un reproductor cinematográfico nocturno.
            Petición del usuario: "$userPrompt"
            Catálogo local disponible:
            $listing
            Selecciona entre 3 y 6 trackIds EXACTOS del catálogo que mejor combinen para la petición y describe brevemente la mezcla en español.
        """.trimIndent()

        val jsonText = runWithFallback(primaryPlaylistModel, fallbackPlaylistModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        if (jsonText.isBlank()) {
            Result.failure(IllegalStateException("El DJ AI devolvió una respuesta vacía."))
        } else {
            val json = JSONObject(jsonText)
            val arr = json.optJSONArray("trackIds")
            val validIds = catalog.map { it.id }.toSet()
            val ids = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i)
                        if (id in validIds) add(id)
                    }
                }
            }
            Result.success(
                AiPlaylistResult(
                    title = json.optString("title", "Mix Nocturno AI"),
                    djIntro = json.optString("djIntro", "Preparando tu sesión cinematográfica."),
                    transitionNote = json.optString("transitionNote", "Crossfade suave sincronizado al BPM."),
                    trackIds = ids
                )
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "generatePlaylist failed", e)
        Result.failure(e)
    }
}
