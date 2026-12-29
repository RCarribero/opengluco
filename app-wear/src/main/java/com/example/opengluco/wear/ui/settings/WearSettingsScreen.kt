package com.example.opengluco.wear.ui.settings

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.example.opengluco.core.data.AlarmRepository
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.data.UserPreferencesRepository
import com.example.opengluco.core.data.UserSettings
import com.example.opengluco.core.model.AlarmSeverity
import com.example.opengluco.wear.notification.WearAlarmNotificationHelper
import com.example.opengluco.wear.updater.WearApkInstaller
import com.example.opengluco.wear.updater.WearUpdatePromptActivity
import com.example.opengluco.wear.ui.theme.ClinicalArcticCyan
import com.example.opengluco.wear.ui.theme.ClinicalBackground
import com.example.opengluco.wear.ui.theme.ClinicalLowCoral
import com.example.opengluco.wear.ui.theme.ClinicalMint
import com.example.opengluco.wear.ui.theme.ClinicalPillSurface
import com.example.opengluco.wear.ui.theme.ClinicalTextMuted
import com.example.opengluco.wear.ui.theme.ClinicalTextPrimary
import com.example.opengluco.wear.ui.theme.ClinicalTextSecondary
import com.example.opengluco.wear.ui.theme.ClinicalUrgentCrimson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WearSettingsScreen(
    preferencesRepository: UserPreferencesRepository,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by preferencesRepository.userSettingsFlow.collectAsState(initial = UserSettings())
    val scrollState = rememberScalingLazyListState()
    val scope = rememberCoroutineScope()
    var activeNotice by remember { mutableStateOf(WearLegalNoticeType.NONE) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val alarmRepository = remember { AlarmRepository(context) }
    val alarms by alarmRepository.alarmsFlow.collectAsState(initial = emptyList())
    val activeAlarmCount = alarms.count { it.enabled }
    val installedVersion = remember { WearApkInstaller.getCurrentVersionName(context) }
    var pendingOtaVersion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        pendingOtaVersion = withContext(Dispatchers.IO) {
            WearApkInstaller.getPendingUpdateVersion(context)
        }
        try {
            val nodeClient = com.google.android.gms.wearable.Wearable.getNodeClient(context)
            val messageClient = com.google.android.gms.wearable.Wearable.getMessageClient(context)
            nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                for (node in nodes) {
                    messageClient.sendMessage(node.id, "/opengluco_request_alarms_sync", byteArrayOf())
                }
            }
        } catch (_: Exception) {}
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClinicalBackground)
    ) {
        // Sombreado ambiental superior sutil coherente con el Lienzo Unificado
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.68f
            val brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to ClinicalMint.copy(alpha = 0.20f),
                    0.45f to ClinicalMint.copy(alpha = 0.08f),
                    0.82f to Color.Transparent,
                    1.0f to Color.Transparent
                ),
                center = Offset(size.width / 2f, size.height * 0.04f),
                radius = radius
            )
            drawRect(brush = brush)
        }

        TimeText {
            time()
        }

        ScalingLazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
            }

            // TITULO DE AJUSTES
            item {
                Text(
                    text = "Ajustes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ClinicalMint,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
            }

            pendingOtaVersion?.let { otaVer ->
                item {
                    CompactSettingsRow(
                        title = "Actualización lista",
                        value = "v$otaVer",
                        valueColor = ClinicalMint,
                        onClick = {
                            val promptIntent = Intent(context, WearUpdatePromptActivity::class.java).apply {
                                putExtra(WearUpdatePromptActivity.EXTRA_MODE, WearUpdatePromptActivity.MODE_INSTALL_READY)
                                putExtra(WearUpdatePromptActivity.EXTRA_VERSION_NAME, otaVer)
                            }
                            context.startActivity(promptIntent)
                        }
                    )
                }
            }

            item {
                CompactSettingsRow(
                    title = "Buscar actualización",
                    value = "v$installedVersion",
                    valueColor = ClinicalArcticCyan,
                    onClick = {
                        val checkIntent = Intent(context, WearUpdatePromptActivity::class.java).apply {
                            putExtra(WearUpdatePromptActivity.EXTRA_MODE, WearUpdatePromptActivity.MODE_CHECK_AND_UPDATE)
                        }
                        context.startActivity(checkIntent)
                    }
                )
            }

            // 1. PREFERENCIAS CLINICAS (Pills limpias)
            item {
                CompactSettingsRow(
                    title = "Unidad",
                    value = settings.unit.label,
                    valueColor = ClinicalMint,
                    onClick = {
                        val nextUnit = if (settings.unit == GlucoseUnit.MGDL) GlucoseUnit.MMOL else GlucoseUnit.MGDL
                        scope.launch { preferencesRepository.setUnit(nextUnit) }
                    }
                )
            }

            item {
                CompactSettingsRow(
                    title = "Vibración",
                    value = if (settings.hapticAlertsEnabled) "Activa" else "Inactiva",
                    valueColor = if (settings.hapticAlertsEnabled) ClinicalMint else ClinicalTextMuted,
                    onClick = {
                        scope.launch { preferencesRepository.setHapticAlerts(!settings.hapticAlertsEnabled) }
                    }
                )
            }

            item {
                CompactSettingsRow(
                    title = "Probar Háptica",
                    value = "Pulsar",
                    valueColor = ClinicalArcticCyan,
                    onClick = {
                        WearAlarmNotificationHelper.testHapticVibration(context, AlarmSeverity.URGENT)
                    }
                )
            }

            item {
                CompactSettingsRow(
                    title = "Alarmas",
                    value = if (activeAlarmCount > 0) "$activeAlarmCount activas" else "Sincronizar",
                    valueColor = if (activeAlarmCount > 0) ClinicalMint else ClinicalTextSecondary,
                    onClick = {
                        scope.launch {
                            try {
                                val nodeClient = com.google.android.gms.wearable.Wearable.getNodeClient(context)
                                val messageClient = com.google.android.gms.wearable.Wearable.getMessageClient(context)
                                nodeClient.connectedNodes.addOnSuccessListener { nodes ->
                                    for (node in nodes) {
                                        messageClient.sendMessage(node.id, "/opengluco_request_alarms_sync", byteArrayOf())
                                    }
                                }
                            } catch (_: Exception) {}
                        }
                    }
                )
            }

            // 2. SECCION LEGAL Y SESION (Fila compacta de 3 chips)
            item {
                Text(
                    text = "Legal y sesión",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ClinicalTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CompactLegalChip(
                        label = "MDR",
                        onClick = { activeNotice = WearLegalNoticeType.MEDICAL_DISCLAIMER },
                        modifier = Modifier.weight(1f)
                    )
                    CompactLegalChip(
                        label = "Marcas",
                        onClick = { activeNotice = WearLegalNoticeType.TRADEMARKS },
                        modifier = Modifier.weight(1f)
                    )
                    CompactLegalChip(
                        label = "RGPD",
                        onClick = { activeNotice = WearLegalNoticeType.PRIVACY_GDPR },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            item {
                CompactActionRow(
                    title = "Cerrar Sesión",
                    textColor = ClinicalLowCoral,
                    isDestructive = true,
                    onClick = {
                        scope.launch {
                            preferencesRepository.clearSession()
                            onLogoutSuccess()
                        }
                    }
                )
            }

            item {
                Text(
                    text = "Borrar datos locales",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = ClinicalLowCoral,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeNotice = WearLegalNoticeType.DELETE_CONFIRMATION }
                        .padding(vertical = 6.dp)
                )
            }

            // 3. PIE DE PAGINA LEGAL PASIVO
            item {
                Spacer(modifier = Modifier.height(4.dp))
                WearPassiveLegalFooter()
            }

            item {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // Modal emergente de descargos legales o confirmacion de borrado
        WearLegalNoticeDialog(
            type = activeNotice,
            onDismiss = { activeNotice = WearLegalNoticeType.NONE },
            onConfirmDelete = {
                scope.launch {
                    preferencesRepository.purgeAllLocalData()
                    onLogoutSuccess()
                }
            }
        )
    }
}

@Composable
private fun CompactSettingsRow(
    title: String,
    value: String,
    valueColor: Color = ClinicalMint,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(50))
            .background(ClinicalPillSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = ClinicalTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactLegalChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ClinicalPillSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = ClinicalTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CompactActionRow(
    title: String,
    textColor: Color = ClinicalTextPrimary,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isDestructive) ClinicalUrgentCrimson.copy(alpha = 0.16f) else ClinicalPillSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
