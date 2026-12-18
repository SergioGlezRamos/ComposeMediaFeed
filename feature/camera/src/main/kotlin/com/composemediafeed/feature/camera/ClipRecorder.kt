package com.composemediafeed.feature.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File
import kotlinx.coroutines.awaitCancellation

internal const val MAX_CLIP_MILLIS = 60_000L

/** Vista previa y grabación con CameraX. Su estado es observable desde Compose. */
internal class ClipRecorder(private val context: Context) {
    var surfaceRequest by mutableStateOf<SurfaceRequest?>(null)
        private set
    var canSwitchCamera by mutableStateOf(false)
        private set
    var isUnavailable by mutableStateOf(false)
        private set

    /** Duración grabada, o `null` si no se está grabando. */
    var recordedMillis by mutableStateOf<Long?>(null)
        private set

    private val preview = Preview.Builder().build().apply { setSurfaceProvider { surfaceRequest = it } }
    private val videoCapture = VideoCapture.withOutput(
        Recorder.Builder()
            .setQualitySelector(
                QualitySelector.from(Quality.HD, FallbackStrategy.lowerQualityOrHigherThan(Quality.HD)),
            )
            .build(),
    )
    private var recording: Recording? = null

    /** Mantiene la cámara abierta hasta que se cancele la corrutina. */
    suspend fun bind(owner: LifecycleOwner, useFront: Boolean) {
        val provider = ProcessCameraProvider.awaitInstance(context)
        val front = CameraSelector.DEFAULT_FRONT_CAMERA
        val back = CameraSelector.DEFAULT_BACK_CAMERA
        canSwitchCamera = provider.hasCamera(front) && provider.hasCamera(back)
        val selector = listOf(if (useFront) front else back, back, front).firstOrNull(provider::hasCamera)
        if (selector == null) {
            isUnavailable = true
            return
        }
        try {
            provider.bindToLifecycle(owner, selector, preview, videoCapture)
            awaitCancellation()
        } catch (_: IllegalArgumentException) {
            isUnavailable = true
        } finally {
            stop()
            provider.unbind(preview, videoCapture)
        }
    }

    @SuppressLint("MissingPermission") // El audio solo se activa si el permiso está concedido.
    fun start(file: File, onFinished: (File?) -> Unit) {
        if (recording != null) return
        val options = FileOutputOptions.Builder(file).setDurationLimitMillis(MAX_CLIP_MILLIS).build()
        val hasAudio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        recordedMillis = 0
        recording = videoCapture.output.prepareRecording(context, options)
            .apply { if (hasAudio) withAudioEnabled() }
            .start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Status -> recordedMillis = event.recordingStats.recordedDurationNanos / 1_000_000
                    is VideoRecordEvent.Finalize -> {
                        recording = null
                        recordedMillis = null
                        val reachedLimit = event.error == VideoRecordEvent.Finalize.ERROR_DURATION_LIMIT_REACHED
                        val usable = !event.hasError() || reachedLimit
                        if (!usable) file.delete()
                        onFinished(file.takeIf { usable })
                    }
                }
            }
    }

    fun stop() {
        recording?.stop()
    }
}

internal fun formatDuration(millis: Long): String {
    val seconds = millis / 1_000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
