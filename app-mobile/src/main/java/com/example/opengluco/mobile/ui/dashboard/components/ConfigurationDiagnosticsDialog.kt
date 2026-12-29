package com.example.opengluco.mobile.ui.dashboard.components

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.opengluco.mobile.ui.theme.ClinicalTheme

data class SystemDiagnosticsState(
    val isBatteryIgnored: Boolean,
    val hasNotificationPermission: Boolean,
    val canScheduleExactAlarms: Boolean
) {
    val hasAnyIssue: Boolean
        get() = !isBatteryIgnored || !hasNotificationPermission || !canScheduleExactAlarms
}

object SystemDiagnosticsHelper {

    fun checkDiagnostics(context: Context): SystemDiagnosticsState {
        val isBatteryIgnored = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }

        val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val canScheduleExactAlarms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.canScheduleExactAlarms() == true
        } else {
            true
        }

        return SystemDiagnosticsState(
            isBatteryIgnored = isBatteryIgnored,
            hasNotificationPermission = hasNotificationPermission,
            canScheduleExactAlarms = canScheduleExactAlarms
        )
    }

    @SuppressLint("BatteryLife")
    fun requestIgnoreBatteryOptimization(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                try {
                    val fallbackIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(fallbackIntent)
                } catch (_: Exception) {
                    openAppSettings(context)
                }
            }
        }
    }

    fun openNotificationSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                openAppSettings(context)
            }
        } else {
            openAppSettings(context)
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                openAppSettings(context)
            }
        }
    }

    fun openAppSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }
}

@Composable
fun ConfigurationDiagnosticsDialog(
    diagnostics: SystemDiagnosticsState,
    onDismiss: () -> Unit,
    onRefreshState: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val context = LocalContext.current
    val accentColor = if (diagnostics.hasAnyIssue) colors.highAmber else colors.mint
    val dismissInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (colors.isDark) 0.74f else 0.44f))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 700.dp)
                    .clickable(
                        interactionSource = sheetInteraction,
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.hairlineDivider)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        val centerAlpha = if (colors.isDark) 0.22f else 0.13f
                        val midAlpha = if (colors.isDark) 0.06f else 0.04f
                        val brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to accentColor.copy(alpha = centerAlpha),
                                0.50f to accentColor.copy(alpha = midAlpha),
                                1.0f to Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.85f
                        )
                        drawRect(brush = brush)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Permisos del sistema",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (diagnostics.hasAnyIssue) "Ajustes recomendados para alertas en reposo" else "Todo configurado correctamente",
                                    fontSize = 12.sp,
                                    color = if (diagnostics.hasAnyIssue) colors.highAmber else colors.mint
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DiagnosticItemRow(
                                isCorrect = diagnostics.isBatteryIgnored,
                                icon = Icons.Default.Power,
                                title = "Optimización de batería",
                                description = if (diagnostics.isBatteryIgnored) {
                                    "Exclusión activa para monitorización en reposo."
                                } else {
                                    "Android podría pausar lecturas con la pantalla apagada."
                                },
                                actionButtonText = "Activar",
                                onActionClick = { SystemDiagnosticsHelper.requestIgnoreBatteryOptimization(context) }
                            )

                            DiagnosticItemRow(
                                isCorrect = diagnostics.hasNotificationPermission,
                                icon = Icons.Default.Notifications,
                                title = "Notificaciones del sistema",
                                description = if (diagnostics.hasNotificationPermission) {
                                    "Autorizadas para telemetría en vivo y alertas."
                                } else {
                                    "Necesario para mostrar la glucosa y alertas sonoras."
                                },
                                actionButtonText = "Permitir",
                                onActionClick = { SystemDiagnosticsHelper.openNotificationSettings(context) }
                            )

                            DiagnosticItemRow(
                                isCorrect = diagnostics.canScheduleExactAlarms,
                                icon = Icons.Default.Tune,
                                title = "Alarmas de alta precisión",
                                description = if (diagnostics.canScheduleExactAlarms) {
                                    "Comprobaciones exactas habilitadas sin retardos."
                                } else {
                                    "Necesario para evaluar eventos de hipo e hiperglucemia."
                                },
                                actionButtonText = "Habilitar",
                                onActionClick = { SystemDiagnosticsHelper.openExactAlarmSettings(context) }
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                    .clickable { SystemDiagnosticsHelper.openAppSettings(context) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ajustes Android",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                            }

                            Button(
                                onClick = {
                                    onRefreshState()
                                    onDismiss()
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
                                Text("Finalizar", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticItemRow(
    isCorrect: Boolean,
    icon: ImageVector,
    title: String,
    description: String,
    actionButtonText: String,
    onActionClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val rowAccent = if (isCorrect) colors.mint else colors.highAmber

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isCorrect) colors.surfaceSubtle
                else colors.highAmber.copy(alpha = if (colors.isDark) 0.10f else 0.08f)
            )
            .border(
                1.dp,
                if (isCorrect) colors.hairlineDivider else colors.highAmber.copy(alpha = 0.40f),
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(rowAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.Check else icon,
                contentDescription = null,
                tint = rowAccent,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = description,
                fontSize = 11.5.sp,
                color = colors.textSecondary,
                lineHeight = 15.sp
            )
        }

        if (!isCorrect) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(colors.highAmber)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionButtonText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}
