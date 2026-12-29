package com.example.opengluco.mobile.ui.qr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.opengluco.core.data.QrAuthHelper
import com.example.opengluco.core.model.QrDeviceType
import com.example.opengluco.core.model.QrPairingPayload
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors

@Composable
fun QrScannerScreen(
    userEmail: String,
    userToken: String,
    userId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colors = ClinicalTheme.colors

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    var scannedPayload by remember { mutableStateOf<QrPairingPayload?>(null) }
    var syncSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (hasCameraPermission && scannedPayload == null) {
            CameraPreview(
                onQrDetected = { rawQr ->
                    Log.d("QrScanner", "Código QR detectado en cámara, procesando validación.")
                    val payload = QrAuthHelper.parsePairingPayload(rawQr)
                    if (payload != null && scannedPayload == null) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scannedPayload = payload
                    }
                }
            )

            // Marco de escaneo clinico limpio
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.Center)
                    .border(BorderStroke(2.5.dp, colors.mint), RoundedCornerShape(26.dp))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Apunta al código QR en tu reloj Wear OS o coche",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Sombreado radial superior edge-to-edge cuando no esta la camara activa
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                val centerAlpha = if (colors.isDark) 0.22f else 0.13f
                val midAlpha = if (colors.isDark) 0.07f else 0.04f
                val brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to colors.mint.copy(alpha = centerAlpha),
                        0.50f to colors.mint.copy(alpha = midAlpha),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.90f
                )
                drawRect(brush = brush)
            }
        }

        // Barra superior flotante edge-to-edge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasCameraPermission && scannedPayload == null) Color.Black.copy(alpha = 0.65f)
                        else colors.surfaceSubtle
                    )
                    .border(
                        1.dp,
                        if (hasCameraPermission && scannedPayload == null) Color.White.copy(alpha = 0.20f)
                        else colors.hairlineDivider,
                        CircleShape
                    )
                    .clickable(onClick = onNavigateBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Atrás",
                    tint = if (hasCameraPermission && scannedPayload == null) Color.White else colors.textPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Vincular dispositivo",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasCameraPermission && scannedPayload == null) Color.White else colors.textPrimary
            )
        }

        if (hasCameraPermission && scannedPayload != null && !syncSuccess) {
            // Verificacion numerica (SAS) anclada estilo Bottom Sheet Lienzo Unificado
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.hairlineDivider),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(colors.mint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (scannedPayload?.deviceType == QrDeviceType.WEAR_OS) Icons.Default.Watch else Icons.Default.DirectionsCar,
                            contentDescription = "Dispositivo",
                            tint = colors.mint,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Text(
                        text = "Código de verificación",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = scannedPayload?.verificationCode?.takeIf { it.isNotBlank() } ?: "--- ---",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.mint,
                            letterSpacing = 2.sp
                        )
                    }

                    Text(
                        text = "Comprueba que este código coincide con el mostrado en tu dispositivo para iniciar la transferencia cifrada.",
                        fontSize = 12.5.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                .clickable { scannedPayload = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Rechazar", fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                        }

                        Button(
                            onClick = {
                                val payload = scannedPayload
                                if (payload != null) {
                                    transferSessionToDevice(context, payload, userEmail, userToken, userId) { ok ->
                                        if (ok) {
                                            syncSuccess = true
                                        } else {
                                            android.widget.Toast.makeText(
                                                context,
                                                "No se pudo entregar la vinculación al dispositivo.",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.mint,
                                contentColor = if (colors.isDark) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                        ) {
                            Text("Autorizar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (hasCameraPermission && syncSuccess) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.mint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (scannedPayload?.deviceType == QrDeviceType.WEAR_OS) Icons.Default.Watch else Icons.Default.DirectionsCar,
                        contentDescription = "Dispositivo",
                        tint = colors.mint,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "Dispositivo vinculado",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "Canal seguro establecido con ${scannedPayload?.deviceName}. Las lecturas se sincronizarán de forma continua.",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = if (colors.isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Volver al monitor", fontWeight = FontWeight.Bold)
                }
            }
        } else if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Permiso de cámara requerido",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Concede acceso a la cámara para escanear el código QR de vinculación en tu reloj o coche.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = if (colors.isDark) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Conceder permiso", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
                }
            }
        }
    }
}

private fun transferSessionToDevice(
    context: android.content.Context,
    payload: QrPairingPayload,
    email: String,
    token: String,
    userId: String,
    onResult: (Boolean) -> Unit
) {
    MobilePairingHelper.transferSessionToDevice(context, payload, email, token, userId, onResult = onResult)
}

@Composable
private fun CameraPreview(
    onQrDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val executor = Executors.newSingleThreadExecutor()

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                val hints = mapOf(
                    DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                    DecodeHintType.TRY_HARDER to true,
                    DecodeHintType.CHARACTER_SET to "UTF-8"
                )
                val reader = MultiFormatReader().apply { setHints(hints) }

                imageAnalysis.setAnalyzer(executor) { imageProxy ->
                    val qrCode = decodeQrFromImage(imageProxy, reader)
                    if (qrCode != null) {
                        previewView.post { onQrDetected(qrCode) }
                    }
                    imageProxy.close()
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
        modifier = modifier.fillMaxSize()
    )
}

private fun decodeQrFromImage(imageProxy: ImageProxy, reader: MultiFormatReader): String? {
    if (imageProxy.format !in listOf(ImageFormat.YUV_420_888, ImageFormat.YUV_422_888, ImageFormat.YUV_444_888)) {
        return null
    }

    val rotation = imageProxy.imageInfo.rotationDegrees
    val buffer = imageProxy.planes[0].buffer
    val data = ByteArray(buffer.remaining())
    buffer.get(data)

    val width = imageProxy.width
    val height = imageProxy.height

    val rotatedData = when (rotation) {
        90 -> rotateYUV420Degree90(data, width, height)
        180 -> rotateYUV420Degree180(data, width, height)
        270 -> rotateYUV420Degree270(data, width, height)
        else -> data
    }
    val rotatedWidth = if (rotation == 90 || rotation == 270) height else width
    val rotatedHeight = if (rotation == 90 || rotation == 270) width else height

    val source = PlanarYUVLuminanceSource(rotatedData, rotatedWidth, rotatedHeight, 0, 0, rotatedWidth, rotatedHeight, false)
    val bitmap = BinaryBitmap(HybridBinarizer(source))

    return try {
        val result = reader.decodeWithState(bitmap)
        result.text
    } catch (_: Exception) {
        null
    } finally {
        reader.reset()
    }
}

private fun rotateYUV420Degree90(data: ByteArray, imageWidth: Int, imageHeight: Int): ByteArray {
    val yuv = ByteArray(imageWidth * imageHeight)
    var i = 0
    for (x in 0 until imageWidth) {
        for (y in imageHeight - 1 downTo 0) {
            yuv[i++] = data[y * imageWidth + x]
        }
    }
    return yuv
}

private fun rotateYUV420Degree180(data: ByteArray, imageWidth: Int, imageHeight: Int): ByteArray {
    val yuv = ByteArray(imageWidth * imageHeight)
    var i = 0
    for (y in imageHeight - 1 downTo 0) {
        for (x in imageWidth - 1 downTo 0) {
            yuv[i++] = data[y * imageWidth + x]
        }
    }
    return yuv
}

private fun rotateYUV420Degree270(data: ByteArray, imageWidth: Int, imageHeight: Int): ByteArray {
    val yuv = ByteArray(imageWidth * imageHeight)
    var i = 0
    for (x in imageWidth - 1 downTo 0) {
        for (y in 0 until imageHeight) {
            yuv[i++] = data[y * imageWidth + x]
        }
    }
    return yuv
}
