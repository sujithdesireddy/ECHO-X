package com.echox.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.echox.app.EchoXApp
import com.echox.app.model.Track
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.Executors
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileSystemView

private val scanExecutor = Executors.newSingleThreadExecutor()
private val supportedAudioExtensions = setOf("mp3", "flac", "wav", "m4a", "aac", "ogg", "opus", "wma")

fun main() = application {
    Window(
        onCloseRequest = {
            scanExecutor.shutdownNow()
            exitApplication()
        },
        title = "EchoX"
    ) {
        EchoXApp(onScanLibrary = ::chooseAndScanFolder)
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
                val fileName = path.fileName.toString()
                found += Track(
                    id = path.toAbsolutePath().normalize().toString(),
                    title = fileName.substringBeforeLast('.'),
                    artist = "Unknown artist",
                    album = path.parent?.fileName?.toString() ?: "Local files",
                    durationLabel = "—",
                    sourceUri = path.toUri().toString()
                )
            }
        }
        found.sortedBy { it.title.lowercase() }
    } catch (_: Exception) {
        emptyList()
    }
}
