package com.composemediafeed.feature.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.camera.compose.CameraXViewfinder
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composemediafeed.core.designsystem.component.MessageState
import java.io.File

@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onPublished: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnPublished by rememberUpdatedState(onPublished)
    val currentOnSignIn by rememberUpdatedState(onSignIn)
    LaunchedEffect(state.outcome) {
        val outcome = state.outcome ?: return@LaunchedEffect
        viewModel.onOutcomeHandled()
        when (outcome) {
            ReviewUiState.Outcome.PUBLISHED -> currentOnPublished()
            ReviewUiState.Outcome.NEEDS_SIGN_IN -> currentOnSignIn()
        }
    }

    Box(modifier.fillMaxSize().background(Color.Black)) {
        if (state.clip != null) {
            ReviewContent(state, viewModel::setCaption, viewModel::publish, viewModel::discard)
        } else {
            WithCameraPermission(onClose) {
                RecorderContent(newClip = viewModel::newClip, onRecorded = viewModel::onRecorded, onClose = onClose)
            }
        }
    }
}

@Composable
private fun WithCameraPermission(onClose: () -> Unit, content: @Composable () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    var denied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(RequestMultiplePermissions()) {
        granted = context.hasCameraPermission()
        denied = !granted
    }
    // El permiso puede haberse concedido desde los ajustes del sistema.
    LifecycleResumeEffect(Unit) {
        granted = context.hasCameraPermission()
        onPauseOrDispose { }
    }
    val request = { launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)) }

    if (granted) {
        content()
        return
    }
    MessageState(
        icon = Icons.Outlined.PhotoCamera,
        title = stringResource(R.string.camera_permission_title),
        body = stringResource(if (denied) R.string.camera_permission_denied else R.string.camera_permission_body),
        actionLabel = stringResource(if (denied) R.string.camera_open_settings else R.string.camera_allow),
        onAction = { if (denied) context.openAppSettings() else request() },
    )
    CloseButton(onClose)
}

@Composable
private fun RecorderContent(newClip: () -> File, onRecorded: (File) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val recorder = remember { ClipRecorder(context.applicationContext) }
    var useFront by rememberSaveable { mutableStateOf(false) }
    val recordedMillis = recorder.recordedMillis
    val isRecording = recordedMillis != null

    LaunchedEffect(owner, useFront) { recorder.bind(owner, useFront) }

    if (recorder.isUnavailable) {
        MessageState(
            icon = Icons.Outlined.NoPhotography,
            title = stringResource(R.string.camera_unavailable_title),
            body = stringResource(R.string.camera_unavailable_body),
        )
        CloseButton(onClose)
        return
    }

    Box(Modifier.fillMaxSize()) {
        recorder.surfaceRequest?.let { CameraXViewfinder(it, Modifier.fillMaxSize()) }

        if (isRecording) {
            Text(
                formatDuration(recordedMillis),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
                    .background(RecordingRed, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        } else {
            CloseButton(onClose)
            if (recorder.canSwitchCamera) {
                IconButton(
                    onClick = { useFront = !useFront },
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp),
                ) {
                    Icon(Icons.Outlined.Cameraswitch, stringResource(R.string.camera_switch), tint = Color.White)
                }
            }
        }

        RecordButton(
            isRecording = isRecording,
            onClick = {
                if (isRecording) recorder.stop() else recorder.start(newClip()) { clip -> clip?.let(onRecorded) }
            },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp),
        )
    }
}

@Composable
private fun RecordButton(isRecording: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(if (isRecording) R.string.camera_stop else R.string.camera_record)
    val innerSize by animateDpAsState(if (isRecording) 32.dp else 64.dp, label = "tamaño del botón")
    val corner by animateDpAsState(if (isRecording) 8.dp else 32.dp, label = "esquina del botón")
    Box(
        modifier
            .size(84.dp)
            .border(4.dp, Color.White, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(innerSize).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(corner)))
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    IconButton(onClick = onClose, Modifier.statusBarsPadding().padding(8.dp)) {
        Icon(Icons.Outlined.Close, stringResource(R.string.camera_close), tint = Color.White)
    }
}

private val RecordingRed = Color(0xFFC62828)

private fun Context.hasCameraPermission() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() =
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
