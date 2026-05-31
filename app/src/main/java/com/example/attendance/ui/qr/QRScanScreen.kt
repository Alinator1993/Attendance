package com.example.attendance.ui.qr

import android.Manifest
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.attendance.ui.login.AccentTeal
import com.example.attendance.ui.login.ElectricBlue
import com.example.attendance.ui.login.ErrorRed
import com.example.attendance.ui.login.Navy
import com.example.attendance.ui.login.SoftWhite
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun QRScanScreen(
    viewModel: QRViewModel,
    onAttendanceMarked: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasLocationPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (hasCameraPermission) viewModel.startScanning()
    }

    LaunchedEffect(Unit) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasCameraPermission && hasLocationPermission) {
            viewModel.startScanning()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is QRUiState.Success) {
            kotlinx.coroutines.delay(2000)
            onAttendanceMarked()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Navy)) {

        if (hasCameraPermission && uiState is QRUiState.Scanning) {
            CameraPreview(
                onQRCodeDetected = { qrCode ->
                    viewModel.onQRCodeScanned(context, qrCode)
                }
            )

            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f))
            )

            Box(
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.Center)
                    .border(3.dp, AccentTeal, RoundedCornerShape(16.dp))
            )

            Text(
                text = "Align QR code within the frame",
                color = SoftWhite,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp)
            )
        }

        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(top = 48.dp, start = 16.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = SoftWhite)
        }

        AnimatedVisibility(
            visible = uiState !is QRUiState.Scanning,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            StatusOverlay(
                uiState = uiState,
                onRetry = { viewModel.startScanning() }
            )
        }
    }
}

@Composable
fun StatusOverlay(uiState: QRUiState, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
    ) {
        when (uiState) {
            is QRUiState.Idle -> {
                CircularProgressIndicator(color = AccentTeal)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Initializing camera...", color = SoftWhite, textAlign = TextAlign.Center)
            }
            is QRUiState.FetchingLocation -> {
                CircularProgressIndicator(color = AccentTeal)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Verifying location...", color = SoftWhite, textAlign = TextAlign.Center)
            }
            is QRUiState.MarkingAttendance -> {
                CircularProgressIndicator(color = AccentTeal)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Marking attendance...", color = SoftWhite, textAlign = TextAlign.Center)
            }
            is QRUiState.Success -> {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = AccentTeal,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Attendance marked!",
                    color = SoftWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Status: ${uiState.record.status.name}",
                    color = AccentTeal,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            }
            is QRUiState.InvalidQR -> {
                Text("❌", fontSize = 48.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Invalid QR Code", color = ErrorRed, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("This QR code doesn't belong to your organization.", color = SoftWhite.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                RetryButton(onRetry)
            }
            is QRUiState.LocationOutOfRange -> {
                Text("📍", fontSize = 48.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Out of Range", color = Color(0xFFFFD700), fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("You must be within the organization's premises to mark attendance.", color = SoftWhite.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                RetryButton(onRetry)
            }
            is QRUiState.Error -> {
                Text("⚠️", fontSize = 48.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Error", color = ErrorRed, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(uiState.message, color = SoftWhite.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                RetryButton(onRetry)
            }
            else -> {}
        }
    }
}

@Composable
fun RetryButton(onRetry: () -> Unit) {
    Button(
        onClick = onRetry,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
    ) {
        Text("Try Again", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CameraPreview(onQRCodeDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var isProcessing by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            if (!isProcessing) {
                                val buffer = imageProxy.planes[0].buffer
                                val bytes = ByteArray(buffer.remaining())
                                buffer.get(bytes)
                                try {
                                    val source = PlanarYUVLuminanceSource(
                                        bytes,
                                        imageProxy.width,
                                        imageProxy.height,
                                        0, 0,
                                        imageProxy.width,
                                        imageProxy.height,
                                        false
                                    )
                                    val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
                                    val result = MultiFormatReader().decode(binaryBitmap)
                                    isProcessing = true
                                    onQRCodeDetected(result.text)
                                } catch (_: Exception) {
                                } finally {
                                    imageProxy.close()
                                }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}
