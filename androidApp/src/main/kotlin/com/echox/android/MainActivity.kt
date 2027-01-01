package com.echox.android

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.echox.app.EchoXApp
import com.echox.app.model.Track
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private val scanExecutor = Executors.newSingleThreadExecutor()
    private val mainExecutor = Executor { command -> runOnUiThread(command) }
    private var pendingScanCallback: ((List<Track>) -> Unit)? = null
    private var pendingTrack: Track? = null
    private var mediaController: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val audioPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val callback = pendingScanCallback
            pendingScanCallback = null
            if (granted && callback != null) {
                scanLibrary(callback)
            } else {
                callback?.invoke(emptyList())
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EchoXApp(
                onScanLibrary = ::requestLibraryScan,
                onTogglePlayback = ::toggleTrack
            )
        }
    }

    override fun onStart() {
        super.onStart()
        connectPlaybackController()
    }

    private fun connectPlaybackController() {
        if (controllerFuture != null) return
        val token = SessionToken(this, ComponentName(this, EchoXPlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                mediaController = future.get()
                pendingTrack?.let(::startTrack)
            } catch (_: Exception) {
                pendingTrack = null
            }
        }, mainExecutor)
    }

    private fun toggleTrack(track: Track) {
        val uri = track.sourceUri ?: return
        val controller = mediaController
        if (controller?.currentMediaItem?.localConfiguration?.uri?.toString() == uri) {
            if (controller.isPlaying) controller.pause() else controller.play()
            return
        }

        pendingTrack = track
        if (controller != null) {
            startTrack(track)
        } else {
            connectPlaybackController()
        }
    }

    private fun startTrack(track: Track) {
        val uri = track.sourceUri ?: return
        val controller = mediaController ?: return
        val mediaItem = MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setAlbumTitle(track.album)
                    .build()
            )
            .build()
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
        pendingTrack = null
    }

    override fun onStop() {
        mediaController = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onStop()
    }

    private fun requestLibraryScan(onResult: (List<Track>) -> Unit) {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
            scanLibrary(onResult)
        } else {
            pendingScanCallback = onResult
            audioPermissionRequest.launch(permission)
        }
    }

    private fun scanLibrary(onResult: (List<Track>) -> Unit) {
        scanExecutor.execute {
            val tracks = AndroidAudioLibraryScanner(this).scan()
            runOnUiThread { onResult(tracks) }
        }
    }

    override fun onDestroy() {
        scanExecutor.shutdownNow()
        super.onDestroy()
    }
}
