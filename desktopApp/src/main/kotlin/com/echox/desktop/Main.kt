package com.echox.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.echox.app.EchoXApp
import com.echox.app.model.Track
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.Executors
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileSystemView

private val scanExecutor = Executors.newSingleThreadExecutor()
private val playbackEngine = WindowsLibVlcPlayer()
private val supportedAudioExtensions = setOf("mp3", "flac", "wav", "m4a", "aac", "ogg", "opus", "wma", "aiff", "aif", "dsf")

fun main() = application {
    Window(
        onCloseRequest = {
            scanExecutor.shutdownNow()
            playbackEngine.release()
            exitApplication()
        },
        title = "EchoX"
    ) {
        EchoXApp(
            onScanLibrary = ::chooseAndScanFolder,
            onTogglePlayback = ::togglePlayback
        )
    }
}

private fun togglePlayback(track: Track) {
    try {
        playbackEngine.toggle(track)
    } catch (error: Exception) {
        JOptionPane.showMessageDialog(
            null,
            error.message ?: "Windows playback could not be started.",
            "EchoX playback",
            JOptionPane.WARNING_MESSAGE
        )
    } catch (error: LinkageError) {
        JOptionPane.showMessageDialog(
            null,
            "LibVLC could not be loaded. Install the 64-bit VLC desktop application.",
            "EchoX playback",
            JOptionPane.WARNING_MESSAGE
        )
    }
}

private fun chooseAndScanFolder(onResult: (List<Track>) -> Unit) {
    val chooser = JFileChooser(FileSystemView.getFileSystemView().defaultDirectory).apply {
        dialogTitle = "Choose your music folder"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        isAcceptAllFileFilterUsed = false
    }

    if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return

    val root = chooser.selectedFile.toPath()
    scanExecutor.execute {
        val tracks = scanAudioFiles(root)
        SwingUtilities.invokeLater { onResult(tracks) }
    }
}

private fun scanAudioFiles(root: Path): List<Track> {
    if (!Files.isDirectory(root)) return emptyList()

    val found = mutableListOf<Track>()
    return try {
        Files.walk(root).use { paths ->
            paths.filter { path ->
                Files.isRegularFile(path) &&
                    path.fileName.toString().substringAfterLast('.', "").lowercase() in supportedAudioExtensions
            }.forEach { path ->
                found += readTrack(path)
            }
        }
        found.sortedBy { it.title.lowercase() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun readTrack(path: Path): Track {
    val fallbackTitle = path.fileName.toString().substringBeforeLast('.')
    val fallbackAlbum = path.parent?.fileName?.toString() ?: "Local files"
    val parsed = try {
        AudioFileIO.read(path.toFile())
    } catch (_: Exception) {
        null
    }

    val tag = parsed?.tag
    val durationMs = (parsed?.audioHeader?.trackLength?.toLong() ?: 0L) * 1_000L
    val title = tag?.getFirst(FieldKey.TITLE)?.takeIf { it.isNotBlank() } ?: fallbackTitle
    val artist = tag?.getFirst(FieldKey.ARTIST)?.takeIf { it.isNotBlank() } ?: "Unknown artist"
    val album = tag?.getFirst(FieldKey.ALBUM)?.takeIf { it.isNotBlank() } ?: fallbackAlbum

    return Track(
        id = path.toAbsolutePath().normalize().toString(),
        title = title,
        artist = artist,
        album = album,
        durationLabel = formatDuration(durationMs),
        sourceUri = path.toUri().toString(),
        durationMs = durationMs
    )
}

private fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "—"
    val totalSeconds = durationMs / 1_000L
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
