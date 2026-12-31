package com.example.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DeviceMediaScanner {

    private val supportedAudioExt = setOf("mp3", "flac", "wav", "m4a", "ogg", "aac")
    private val supportedVideoExt = setOf("mp4", "mkv", "mov", "webm")

    suspend fun scanAllMedia(context: Context): List<MediaItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<MediaItem>()
        items.addAll(queryAudio(context))
        items.addAll(queryVideos(context))
        items
    }

    private fun queryAudio(context: Context): List<MediaItem> {
        val results = mutableListOf<MediaItem>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.DURATION} > 5000",
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = cursor.getString(nameCol).orEmpty()
                    val ext = displayName.substringAfterLast('.', "mp3").lowercase()
                    if (ext !in supportedAudioExt) continue
                    val path = cursor.getString(dataCol).orEmpty()
                    val folder = path.substringBeforeLast('/', "Música").substringAfterLast('/', "Música")
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)

                    results.add(
                        MediaItem(
                            id = "local_audio_$id",
                            title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: displayName,
                            artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() } ?: "<unknown>",
                            album = cursor.getString(albumCol)?.takeIf { it.isNotBlank() } ?: "Dispositivo",
                            folder = folder,
                            format = ext.uppercase(),
                            kind = MediaKind.AUDIO,
                            durationMs = cursor.getLong(durCol).coerceAtLeast(1000L),
                            sizeBytes = cursor.getLong(sizeCol),
                            contentUri = uri.toString(),
                            coverRes = pickCover(id),
                            isLocalDevice = true,
                            moodTag = "chill"
                        )
                    )
                }
            }
        }
        return results
    }

    private fun queryVideos(context: Context): List<MediaItem> {
        val results = mutableListOf<MediaItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DISPLAY_NAME
        )
        runCatching {
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Video.Media.DURATION} > 2000",
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = cursor.getString(nameCol).orEmpty()
                    val ext = displayName.substringAfterLast('.', "mp4").lowercase()
                    if (ext !in supportedVideoExt) continue
                    val path = cursor.getString(dataCol).orEmpty()
                    val folder = path.substringBeforeLast('/', "Videos").substringAfterLast('/', "Videos")
                    val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)

                    results.add(
                        MediaItem(
                            id = "local_video_$id",
                            title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: displayName,
                            artist = "Video Local",
                            album = folder,
                            folder = folder,
                            format = ext.uppercase(),
                            kind = MediaKind.VIDEO,
                            durationMs = cursor.getLong(durCol).coerceAtLeast(1000L),
                            sizeBytes = cursor.getLong(sizeCol),
                            contentUri = uri.toString(),
                            coverRes = pickCover(id + 2L),
                            isLocalDevice = true,
                            moodTag = "hype"
                        )
                    )
                }
            }
        }
        return results
    }

    fun fromPickedDocument(context: Context, uri: Uri): MediaItem? {
        var name = "Archivo local"
        var size = 0L
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                if (c.moveToFirst()) {
                    if (nameIdx >= 0) name = c.getString(nameIdx) ?: name
                    if (sizeIdx >= 0) size = c.getLong(sizeIdx)
                }
            }
        }
        val mime = context.contentResolver.getType(uri).orEmpty()
        val ext = name.substringAfterLast('.', if (mime.startsWith("video")) "mp4" else "mp3").lowercase()
        val isVideo = mime.startsWith("video") || ext in supportedVideoExt
        return MediaItem(
            id = "picked_${uri.toString().hashCode()}",
            title = name.substringBeforeLast('.').ifBlank { name },
            artist = if (isVideo) "Video Importado" else "Audio Importado",
            album = "En el Dispositivo",
            folder = "Importados",
            format = ext.uppercase(),
            kind = if (isVideo) MediaKind.VIDEO else MediaKind.AUDIO,
            durationMs = 180_000L,
            sizeBytes = size,
            contentUri = uri.toString(),
            coverRes = if (isVideo) R.drawable.img_bg_neon_city else R.drawable.img_cover_midnight,
            isLocalDevice = true,
            moodTag = if (isVideo) "hype" else "chill"
        )
    }

    private fun pickCover(seed: Long): Int = when ((seed % 5L).toInt().let { if (it < 0) -it else it }) {
        0 -> R.drawable.img_cover_midnight
        1 -> R.drawable.img_bg_neon_city
        2 -> R.drawable.img_bg_cosmic_drift
        3 -> R.drawable.img_bg_aurora_flow
        else -> R.drawable.img_bg_ocean_sunset
    }
}
