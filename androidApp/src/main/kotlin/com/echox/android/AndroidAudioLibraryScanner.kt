package com.echox.android

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.echox.app.model.Track

/**
 * Reads audio rows visible through Android's MediaStore.
 * Call from a worker thread and request READ_MEDIA_AUDIO (API 33+) or
 * READ_EXTERNAL_STORAGE (older Android versions) before scanning.
 */
class AndroidAudioLibraryScanner(context: Context) {
    private val resolver = context.applicationContext.contentResolver

    fun scan(): List<Track> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val cursor = resolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        ) ?: return emptyList()

        return cursor.use { rows ->
            val idColumn = rows.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = rows.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = rows.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = rows.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = rows.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val tracks = mutableListOf<Track>()

            while (rows.moveToNext()) {
                val id = rows.getLong(idColumn)
                val title = rows.getString(titleColumn)?.takeIf { it.isNotBlank() } ?: continue
                val artist = rows.getString(artistColumn)
                    ?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown artist"
                val album = rows.getString(albumColumn)
                    ?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown album"
                val durationMs = rows.getLong(durationColumn).coerceAtLeast(0L)
                val contentUri = ContentUris.withAppendedId(collection, id)

                tracks += Track(
                    id = "android-media-$id",
                    title = title,
                    artist = artist,
                    album = album,
                    durationLabel = formatDuration(durationMs),
                    sourceUri = contentUri.toString(),
                    durationMs = durationMs
                )
            }
            tracks
        }
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1_000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}
