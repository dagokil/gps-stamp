package app.gpsstamp.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import app.gpsstamp.camera.CaptureSaver
import app.gpsstamp.location.Fix
import app.gpsstamp.location.LocationSource
import app.gpsstamp.location.MAX_FIX_AGE_MS
import app.gpsstamp.ui.theme.Tokens

private val NEEDED = arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasAll(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = hasAll(context)
    }

    Box(Modifier.fillMaxSize().background(Tokens.Bg)) {
        if (granted) CameraContent() else PermissionExplainer(
            onAsk = { launcher.launch(NEEDED) },
            onOpenSettings = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
            },
        )
    }
}

private fun hasAll(c: android.content.Context) = NEEDED.all {
    ContextCompat.checkSelfPermission(c, it) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun PermissionExplainer(onAsk: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Camera and location", style = MaterialTheme.typography.headlineSmall, color = Tokens.Text)
        Spacer(Modifier.height(12.dp))
        Text(
            "The camera takes the photo. Your location is written onto it as text. " +
                "Nothing is uploaded; photos stay on this phone.",
            color = Tokens.TextMuted,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAsk,
            colors = ButtonDefaults.buttonColors(containerColor = Tokens.Accent, contentColor = Tokens.OnAccent),
            modifier = Modifier.heightIn(min = Tokens.MinTarget),
        ) { Text("Allow access") }
        TextButton(onClick = onOpenSettings, modifier = Modifier.heightIn(min = Tokens.MinTarget)) {
            Text("Open app settings", color = Tokens.Accent)
        }
    }
}

@Composable
private fun CameraContent() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build() }
    var useFront by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var fix by remember { mutableStateOf<Fix?>(null) }

    LaunchedEffect(Unit) {
        LocationSource(context).updates().collect { fix = it }
    }

    LaunchedEffect(useFront) {
        val provider = ProcessCameraProvider.getInstance(context).get()
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        val selector = if (useFront) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        provider.unbindAll()
        provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
    }

    val usable = fix?.takeIf { System.currentTimeMillis() - it.timeMillis <= MAX_FIX_AGE_MS }

    Box(Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        AccuracyChip(usable, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp))

        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.size(Tokens.MinTarget))
            Shutter(enabled = !busy) {
                busy = true
                CaptureSaver.capture(context, imageCapture, usable) { result ->
                    busy = false
                    val msg = result.fold({ "Saved to Pictures/GpsStamp" }, { "Save failed: ${it.message}" })
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
            IconButton(
                onClick = { useFront = !useFront },
                modifier = Modifier.size(Tokens.MinTarget),
            ) {
                Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Switch camera", tint = Tokens.Text)
            }
        }
    }
}

@Composable
private fun Shutter(enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(Tokens.Shutter)
            .border(3.dp, Tokens.Text, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(if (enabled) Tokens.Text else Tokens.TextMuted)
            .semantics { contentDescription = "Take photo" }
            .clickable(enabled = enabled, onClick = onClick),
    )
}

@Composable
private fun AccuracyChip(fix: Fix?, modifier: Modifier = Modifier) {
    val (label, color) = when {
        fix == null -> "No GPS" to Tokens.Danger
        fix.accuracyMeters > 50f -> "±${Math.round(fix.accuracyMeters)} m" to Tokens.Warning
        else -> "±${Math.round(fix.accuracyMeters)} m" to Tokens.Success
    }
    Row(
        modifier.clip(CircleShape).background(Tokens.Surface.copy(alpha = 0.7f)).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelLarge)
    }
}
