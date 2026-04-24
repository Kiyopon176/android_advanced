package com.example.practice_3_1.ui.ocr

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import java.util.concurrent.Executors

/**
 * Root composable for the OCR screen.
 *
 * Handles the camera permission gate: automatically requests the permission on
 * first launch and shows a rationale UI if the user previously denied it.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TextRecognizerScreen(viewModel: TextRecognizerViewModel) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    // Auto-request on first composition
    LaunchedEffect(Unit) {
        if (cameraPermission.status is PermissionStatus.Denied) {
            cameraPermission.launchPermissionRequest()
        }
    }

    when (val status = cameraPermission.status) {
        is PermissionStatus.Granted -> CameraOcrContent(viewModel = viewModel)
        is PermissionStatus.Denied -> PermissionRationaleContent(
            shouldShowRationale = status.shouldShowRationale,
            onRequest = { cameraPermission.launchPermissionRequest() }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Camera + OCR content
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CameraOcrContent(viewModel: TextRecognizerViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val recognizedText by viewModel.recognizedText.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { cameraExecutor.shutdown() } }

    // Stable objects that survive recomposition
    val previewView = remember { PreviewView(context) }
    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }
    val cameraAnalyzer = remember {
        CameraAnalyzer { text -> viewModel.onTextDetected(text) }
    }

    // Bind camera once
    LaunchedEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                // Camera unavailable on this device — surface stays blank
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Toggle analyzer without rebinding the camera
    LaunchedEffect(isAnalyzing) {
        if (isAnalyzing) {
            imageAnalysis.setAnalyzer(cameraExecutor, cameraAnalyzer)
        } else {
            imageAnalysis.clearAnalyzer()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Camera preview ──────────────────────────────────────────────────
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        // ── Result panel ────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp, max = 300.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Распознанный текст",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.toggleAnalysis() }) {
                        Text(if (isAnalyzing) "Пауза" else "Старт")
                    }
                    OutlinedButton(onClick = { viewModel.clearText() }) {
                        Text("Очистить")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                tonalElevation = 2.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = recognizedText.ifBlank { "Наведите камеру на текст…" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = recognizedText.isNotBlank(),
                onClick = {
                    val clipboard =
                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("OCR Text", recognizedText)
                    )
                    Toast.makeText(context, "Текст скопирован", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("Копировать в буфер обмена")
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Permission rationale
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun PermissionRationaleContent(
    shouldShowRationale: Boolean,
    onRequest: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = if (shouldShowRationale)
                    "Для распознавания текста необходим доступ к камере. Пожалуйста, разрешите использование камеры."
                else
                    "Требуется разрешение на использование камеры.",
                style = MaterialTheme.typography.bodyLarge
            )
            Button(onClick = onRequest) {
                Text("Дать разрешение")
            }
        }
    }
}
