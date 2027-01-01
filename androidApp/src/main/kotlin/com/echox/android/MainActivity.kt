package com.echox.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.echox.app.EchoXApp
import com.echox.app.model.Track
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private val scanExecutor = Executors.newSingleThreadExecutor()
    private var pendingScanCallback: ((List<Track>) -> Unit)? = null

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
            EchoXApp(onScanLibrary = ::requestLibraryScan)
        }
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
