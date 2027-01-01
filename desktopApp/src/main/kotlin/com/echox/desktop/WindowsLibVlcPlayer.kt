package com.echox.desktop

import com.echox.app.model.Track
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import java.io.File
import java.net.URI
import java.nio.file.Paths

/**
 * Small JNA binding to the stable LibVLC C API.
 *
 * Development currently expects a matching 64-bit VLC installation.
 * Packaging the LibVLC runtime and its plugins is a separate release task.
 */
class WindowsLibVlcPlayer {
    interface LibVlc : Library {
        fun libvlc_get_version(): String?
        fun libvlc_new(argc: Int, argv: Array<String>): Pointer?
        fun libvlc_release(instance: Pointer)
        fun libvlc_media_new_path(instance: Pointer, path: String): Pointer?
        fun libvlc_media_release(media: Pointer)
        fun libvlc_media_player_new_from_media(media: Pointer): Pointer?
        fun libvlc_media_player_release(player: Pointer)
        fun libvlc_media_player_play(player: Pointer): Int
        fun libvlc_media_player_pause(player: Pointer)
        fun libvlc_media_player_is_playing(player: Pointer): Int
        fun libvlc_media_player_stop(player: Pointer)
    }

    private var api: LibVlc? = null
    private var instance: Pointer? = null
    private var mediaPlayer: Pointer? = null
    private var currentTrackId: String? = null

    @Synchronized
    fun toggle(track: Track) {
        val source = track.sourceUri ?: throw IllegalArgumentException("This track has no local file URI.")
        val native = ensureInitialized()
        val currentPlayer = mediaPlayer

        if (currentPlayer != null && currentTrackId == track.id) {
            if (native.libvlc_media_player_is_playing(currentPlayer) == 1) {
                native.libvlc_media_player_pause(currentPlayer)
            } else {
                native.libvlc_media_player_play(currentPlayer)
            }
            return
        }

        releaseCurrentPlayer()
        val nativeInstance = checkNotNull(instance)
        val path = toLocalPath(source)
        val media = native.libvlc_media_new_path(nativeInstance, path)
            ?: throw IllegalStateException("LibVLC could not open this audio file.")

        val nextPlayer = try {
            native.libvlc_media_player_new_from_media(media)
                ?: throw IllegalStateException("LibVLC could not create a media player.")
        } finally {
            native.libvlc_media_release(media)
        }

        mediaPlayer = nextPlayer
        currentTrackId = track.id
        if (native.libvlc_media_player_play(nextPlayer) < 0) {
            releaseCurrentPlayer()
            throw IllegalStateException("LibVLC could not start playback for this file.")
        }
    }

    @Synchronized
    fun release() {
        releaseCurrentPlayer()
        val native = api
        val nativeInstance = instance
        if (native != null && nativeInstance != null) {
            native.libvlc_release(nativeInstance)
        }
        instance = null
        api = null
    }

    private fun ensureInitialized(): LibVlc {
        api?.let { return it }
        val vlcDirectory = locateVlcDirectory()
        NativeLibrary.addSearchPath("libvlc", vlcDirectory.absolutePath)
        System.setProperty("jna.library.path", vlcDirectory.absolutePath)
        val options = mapOf(Library.OPTION_STRING_ENCODING to "UTF-8")
        val loaded = try {
            Native.load("libvlc", LibVlc::class.java, options)
        } catch (error: LinkageError) {
            throw IllegalStateException(
                "Could not load 64-bit LibVLC. Install the 64-bit VLC desktop application.",
                error
            )
        }

        val vlcVersion = loaded.libvlc_get_version().orEmpty()
        if (!vlcVersion.startsWith("3.")) {
            throw IllegalStateException("EchoX currently targets LibVLC 3.x; detected '$vlcVersion'.")
        }

        val pluginDirectory = File(vlcDirectory, "plugins")
        val arguments = arrayOf(
            "--no-video",
            "--quiet",
            "--plugin-path=${pluginDirectory.absolutePath}"
        )
        val createdInstance = loaded.libvlc_new(arguments.size, arguments)
            ?: throw IllegalStateException("LibVLC could not initialize. Check the VLC installation.")

        api = loaded
        instance = createdInstance
        return loaded
    }

    private fun locateVlcDirectory(): File {
        val candidates = listOfNotNull(
            System.getenv("VLC_HOME")?.let(::File),
            System.getenv("ProgramFiles")?.let { File(it, "VideoLAN/VLC") },
            System.getenv("ProgramFiles(x86)")?.let { File(it, "VideoLAN/VLC") }
        )

        return candidates.firstOrNull {
            File(it, "libvlc.dll").isFile && File(it, "plugins").isDirectory
        } ?: throw IllegalStateException(
            "VLC was not found. Install 64-bit VLC or set VLC_HOME to its installation folder."
        )
    }

    private fun toLocalPath(source: String): String {
        val uri = URI(source)
        require(uri.scheme.equals("file", ignoreCase = true)) {
            "The Windows player currently supports local file tracks only."
        }
        return Paths.get(uri).toAbsolutePath().normalize().toString()
    }

    private fun releaseCurrentPlayer() {
        val native = api
        val player = mediaPlayer
        if (native != null && player != null) {
            native.libvlc_media_player_stop(player)
            native.libvlc_media_player_release(player)
        }
        mediaPlayer = null
        currentTrackId = null
    }
}
