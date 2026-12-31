package com.example.ui.components

import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.AiMoodVisual
import com.example.data.BackgroundPreset
import com.example.data.NytheriaSettings
import com.example.ui.theme.LocalNytheriaTokens
import com.example.ui.theme.NytheriaObsidian
import com.example.ui.theme.parseHexColor
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveBackground(
    settings: NytheriaSettings,
    aiMood: AiMoodVisual?,
    bassLevel: Float,
    modifier: Modifier = Modifier,
    overrideVideoUri: String? = null,
    reduceMotion: Boolean = false
) {
    val tokens = LocalNytheriaTokens.current
    val effectiveMood = if (settings.aiLiveBgEnabled) aiMood?.mood else null
    val fallbackPreset = when (effectiveMood) {
        "sad" -> BackgroundPreset.COSMIC_DRIFT
        "hype" -> BackgroundPreset.NEON_CITY
        "chill" -> BackgroundPreset.OCEAN_SUNSET
        "cosmic" -> BackgroundPreset.AURORA_FLOW
        else -> settings.backgroundPreset
    }

    val motionEnabled = !reduceMotion
    val transition = rememberInfiniteTransition(label = "bg_parallax")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
        label = "bg_phase"
    )
    val driftX = if (motionEnabled) sin(phase * Math.PI * 2.0).toFloat() * 18f else 0f
    val driftY = if (motionEnabled) cos(phase * Math.PI * 2.0).toFloat() * 12f else 0f
    val scaleFactor = if (motionEnabled) 1.09f + (bassLevel * 0.025f) else 1.04f

    val blurDp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (settings.bgBlur * 26f).dp
    } else 0.dp

    val accentGlow = aiMood?.let { parseHexColor(it.accentHex, tokens.accent) } ?: tokens.accent
    val secondaryGlow = aiMood?.let { parseHexColor(it.secondaryHex, tokens.secondary) } ?: tokens.secondary

    Box(modifier = modifier.fillMaxSize().background(if (tokens.isDark) NytheriaObsidian else Color(0xFFEEE8FF))) {
        val videoUriToPlay = overrideVideoUri ?: settings.customBgUri.takeIf { settings.customBgIsVideo }
        val imageUri = if (settings.customBgIsVideo) null else settings.customBgUri

        val mediaModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = driftX
                translationY = driftY
                scaleX = scaleFactor
                scaleY = scaleFactor
            }
            .blur(blurDp)
            .alpha(settings.bgOpacity.coerceIn(0.18f, 1f))

        if (videoUriToPlay != null) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            mp.setVolume(0f, 0f)
                            start()
                        }
                        setOnErrorListener { _, _, _ -> true }
                    }
                },
                update = { vv ->
                    val parsed = Uri.parse(videoUriToPlay)
                    if (vv.tag != videoUriToPlay) {
                        vv.tag = videoUriToPlay
                        runCatching {
                            vv.setVideoURI(parsed)
                            vv.start()
                        }
                    }
                },
                modifier = mediaModifier
            )
        } else {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(fallbackPreset.drawableRes)
            } else null

            AsyncImage(
                model = imageUri ?: fallbackPreset.drawableRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = mediaModifier
            )
        }

        // Brightness + dim scrim
        val darkness = ((1f - settings.bgBrightness) * 0.5f + settings.bgDim * 0.65f).coerceIn(0.12f, 0.88f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (tokens.isDark) {
                            listOf(
                                NytheriaObsidian.copy(alpha = darkness * 0.75f),
                                NytheriaObsidian.copy(alpha = darkness * 0.55f),
                                NytheriaObsidian.copy(alpha = (darkness + 0.18f).coerceAtMost(0.95f))
                            )
                        } else {
                            listOf(
                                Color(0xFFF6F3FF).copy(alpha = (0.72f - settings.bgBrightness * 0.25f).coerceIn(0.35f, 0.85f)),
                                Color(0xFFEDE8FF).copy(alpha = 0.68f)
                            )
                        }
                    )
                )
        )

        // Subtle animated AI Mood layer (rain / city flares / bokeh / aurora)
        if (motionEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlow.copy(alpha = 0.20f + bassLevel * 0.16f), Color.Transparent),
                        center = Offset(w * 0.22f + driftX * 2f, h * 0.18f + driftY),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.22f + driftX * 2f, h * 0.18f + driftY),
                    radius = w * 0.75f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryGlow.copy(alpha = 0.14f + bassLevel * 0.12f), Color.Transparent),
                        center = Offset(w * 0.84f - driftX, h * 0.58f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.84f - driftX, h * 0.58f),
                    radius = w * 0.65f
                )

                when (effectiveMood ?: fallbackPreset.defaultMood) {
                    "sad" -> {
                        // Neon rain streaks
                        for (i in 0 until 28) {
                            val x = ((i * 73f + phase * 180f) % w)
                            val y = ((i * 131f + phase * h * 2.2f) % h)
                            drawLine(
                                color = secondaryGlow.copy(alpha = 0.22f),
                                start = Offset(x, y),
                                end = Offset(x - 6f, y + 34f),
                                strokeWidth = 1.6f
                            )
                        }
                    }
                    "hype" -> {
                        // Vertical laser aura streaks
                        for (i in 0 until 12) {
                            val x = ((i * 119f + phase * 90f) % w)
                            val alpha = (0.08f + bassLevel * 0.12f)
                            drawLine(
                                color = if (i % 2 == 0) accentGlow.copy(alpha = alpha) else secondaryGlow.copy(alpha = alpha),
                                start = Offset(x, h * 0.1f),
                                end = Offset(x + 14f, h * 0.85f),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                    else -> {
                        // Soft bokeh / cosmic stars
                        for (i in 0 until 18) {
                            val cx = (w * ((i * 0.193f) % 1f)) + sin(phase * 6.28f + i) * 14f
                            val cy = (h * ((i * 0.271f + phase * 0.25f) % 1f))
                            drawCircle(
                                color = (if (i % 2 == 0) accentGlow else secondaryGlow).copy(alpha = 0.18f),
                                radius = (2.5f + (i % 4) * 2.2f),
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }
            }
        }
    }
}
