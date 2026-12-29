package com.example.opengluco.mobile.ui.settings

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.core.data.AlarmRepository
import com.example.opengluco.core.data.GlucoseUnit
import com.example.opengluco.core.model.AlarmSeverity
import com.example.opengluco.core.model.AlarmSoundType
import com.example.opengluco.core.model.AlarmType
import com.example.opengluco.core.model.GlucoseAlarm
import com.example.opengluco.mobile.notification.MobileAlarmNotificationHelper
import com.example.opengluco.mobile.service.MobileAlarmSyncHelper
import com.example.opengluco.mobile.ui.components.ClinicalActionButtonRow
import com.example.opengluco.mobile.ui.components.ClinicalPrimaryButton
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Seccion de configuracion de alarmas adaptada a Lienzo Unificado (OLED oscuro y modo claro)
 * con soporte bidireccional mg/dL y mmol/L y sincronizacion con Wear OS.
 */
@Composable
fun AlarmConfigSection(
    alarmRepository: AlarmRepository,
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    targetLow: Int = 70,
    targetHigh: Int = 180,
    onConfigureTargetRange: (() -> Unit)? = null,
    createTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val alarms by alarmRepository.alarmsFlow.collectAsState(initial = emptyList())

    LaunchedEffect(alarms) {
        if (alarms.isNotEmpty()) {
            MobileAlarmSyncHelper.syncAlarmsToWear(context, alarmRepository)
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedAlarmTypeForCreation by remember { mutableStateOf(AlarmType.LOW) }
    var alarmToEdit by remember { mutableStateOf<GlucoseAlarm?>(null) }

    val lowAlarms = alarms.filter { it.type == AlarmType.LOW }.sortedBy { it.thresholdMgDl }
    val highAlarms = alarms.filter { it.type == AlarmType.HIGH }.sortedBy { it.thresholdMgDl }

    LaunchedEffect(createTrigger) {
        if (createTrigger > 0 && alarms.size < 10) {
            selectedAlarmTypeForCreation = if (lowAlarms.size <= highAlarms.size) AlarmType.LOW else AlarmType.HIGH
            showCreateDialog = true
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Franja compacta de rango objetivo y estado de cupo
        ClinicalRangeSummaryStrip(
            unit = unit,
            targetLow = targetLow,
            targetHigh = targetHigh,
            alarmsCount = alarms.size,
            onConfigureClick = onConfigureTargetRange
        )

        // 2. Bloque de Alarmas de Glucosa Baja (token clinico lowCoral)
        AlarmGroupSection(
            overline = "GLUCOSA BAJA",
            subtitle = "Alertas por debajo de tu rango objetivo",
            accentColor = colors.lowCoral,
            icon = Icons.Default.WarningAmber,
            alarms = lowAlarms,
            unit = unit,
            onToggle = { id -> coroutineScope.launch { alarmRepository.toggleAlarm(id) } },
            onDelete = { id -> coroutineScope.launch { alarmRepository.deleteAlarm(id) } },
            onEdit = { alarm -> alarmToEdit = alarm },
            onAddClick = {
                selectedAlarmTypeForCreation = AlarmType.LOW
                showCreateDialog = true
            }
        )

        // 3. Bloque de Alarmas de Glucosa Alta (token clinico highAmber)
        AlarmGroupSection(
            overline = "GLUCOSA ALTA",
            subtitle = "Alertas por encima de tu rango objetivo",
            accentColor = colors.highAmber,
            icon = Icons.Default.NotificationsActive,
            alarms = highAlarms,
            unit = unit,
            onToggle = { id -> coroutineScope.launch { alarmRepository.toggleAlarm(id) } },
            onDelete = { id -> coroutineScope.launch { alarmRepository.deleteAlarm(id) } },
            onEdit = { alarm -> alarmToEdit = alarm },
            onAddClick = {
                selectedAlarmTypeForCreation = AlarmType.HIGH
                showCreateDialog = true
            }
        )

        if (alarms.size < 10) {
            ClinicalPrimaryButton(
                text = "Añadir nueva alarma",
                icon = Icons.Default.Add,
                onClick = {
                    selectedAlarmTypeForCreation = if (lowAlarms.size <= highAlarms.size) AlarmType.LOW else AlarmType.HIGH
                    showCreateDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showCreateDialog) {
        AlarmCreationDialog(
            existingAlarm = null,
            initialType = selectedAlarmTypeForCreation,
            unit = unit,
            onDismiss = { showCreateDialog = false },
            onSave = { newAlarm ->
                coroutineScope.launch { alarmRepository.addAlarm(newAlarm) }
                showCreateDialog = false
            }
        )
    }

    if (alarmToEdit != null) {
        AlarmCreationDialog(
            existingAlarm = alarmToEdit,
            initialType = alarmToEdit!!.type,
            unit = unit,
            onDismiss = { alarmToEdit = null },
            onSave = { updatedAlarm ->
                coroutineScope.launch { alarmRepository.updateAlarm(updatedAlarm) }
                alarmToEdit = null
            }
        )
    }
}

@Composable
private fun ClinicalRangeSummaryStrip(
    unit: GlucoseUnit,
    targetLow: Int,
    targetHigh: Int,
    alarmsCount: Int,
    onConfigureClick: (() -> Unit)?
) {
    val colors = ClinicalTheme.colors
    val targetLabel = if (unit == GlucoseUnit.MMOL) {
        String.format(Locale.US, "%.1f – %.1f mmol/L", targetLow / 18.0182, targetHigh / 18.0182)
    } else {
        "$targetLow – $targetHigh mg/dL"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val responsiveStrip = ClinicalTheme.responsive
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "RANGO OBJETIVO · $alarmsCount/10 ALARMAS",
                    fontSize = responsiveStrip.clampedSp(10f, maxScale = 1.15f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = targetLabel,
                    fontSize = responsiveStrip.clampedSp(15f, maxScale = 1.18f),
                    fontWeight = FontWeight.Bold,
                    color = colors.mint,
                    maxLines = 1
                )
            }
            if (onConfigureClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.mint.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
                        .clickable(onClick = onConfigureClick)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Ajustar",
                        fontSize = responsiveStrip.clampedSp(11.5f, maxScale = 1.15f),
                        fontWeight = FontWeight.Bold,
                        color = colors.mint,
                        maxLines = 1
                    )
                }
            }
        }

        // Barra oficial de 5 zonas clinicas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.urgentCrimson))
            Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.lowCoral))
            Box(modifier = Modifier.weight(0.44f).fillMaxHeight().background(colors.mint))
            Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.highAmber))
            Box(modifier = Modifier.weight(0.14f).fillMaxHeight().background(colors.veryHighOrange))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (unit == GlucoseUnit.MMOL) "<= 3.0 Muy bajo" else "<= 55 Muy bajo",
                fontSize = responsiveStrip.clampedSp(10f, maxScale = 1.12f),
                color = colors.urgentCrimson,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "En rango",
                fontSize = responsiveStrip.clampedSp(10f, maxScale = 1.12f),
                color = colors.mint,
                maxLines = 1
            )
            Text(
                text = if (unit == GlucoseUnit.MMOL) ">= 13.9 Muy alto" else ">= 250 Muy alto",
                fontSize = responsiveStrip.clampedSp(10f, maxScale = 1.12f),
                color = colors.veryHighOrange,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AlarmGroupSection(
    overline: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    alarms: List<GlucoseAlarm>,
    unit: GlucoseUnit,
    onToggle: (String) -> Unit,
    onDelete: (String) -> Unit,
    onEdit: (GlucoseAlarm) -> Unit,
    onAddClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Column {
                    Text(
                        text = overline,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        color = colors.textMuted
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
            }

            if (alarms.size < GlucoseAlarm.MAX_ALARMS_PER_TYPE) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
                        .clickable(onClick = onAddClick)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Añadir",
                        tint = accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Añadir",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceSubtle)
                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
        ) {
            if (alarms.isEmpty()) {
                Text(
                    text = "Sin alarmas configuradas en esta categoría.",
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            } else {
                alarms.forEachIndexed { idx, alarm ->
                    AlarmUnifiedRow(
                        alarm = alarm,
                        unit = unit,
                        onToggle = { onToggle(alarm.id) },
                        onDelete = { onDelete(alarm.id) },
                        onClick = { onEdit(alarm) }
                    )
                    if (idx < alarms.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = colors.hairlineDivider,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmUnifiedRow(
    alarm: GlucoseAlarm,
    unit: GlucoseUnit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val haptic = LocalHapticFeedback.current
    val isLow = alarm.type == AlarmType.LOW

    val severityColor = when (alarm.severity) {
        AlarmSeverity.URGENT -> colors.urgentCrimson
        AlarmSeverity.ALERT -> if (isLow) colors.lowCoral else colors.veryHighOrange
        AlarmSeverity.INFORMATIVE -> colors.arcticCyan
    }

    val severityLabel = when (alarm.severity) {
        AlarmSeverity.URGENT -> "Urgente"
        AlarmSeverity.ALERT -> "Alerta"
        AlarmSeverity.INFORMATIVE -> "Informativa"
    }

    val valueDisplay = if (unit == GlucoseUnit.MMOL) {
        String.format(Locale.US, "%.1f %s", alarm.thresholdMgDl / 18.0182, unit.label)
    } else {
        "${alarm.thresholdMgDl} ${unit.label}"
    }

    val cooldownText = when (alarm.cooldownMinutes) {
        0 -> "Sin repetir"
        1 -> "Cada 1 min"
        else -> "Cada ${alarm.cooldownMinutes} min"
    }

    val scheduleText = if (alarm.isAllDay) {
        "24h"
    } else {
        "${alarm.activeStartHour.toString().padStart(2, '0')}:${alarm.activeStartMinute.toString().padStart(2, '0')}–${alarm.activeEndHour.toString().padStart(2, '0')}:${alarm.activeEndMinute.toString().padStart(2, '0')}"
    }

    val soundTag = if (alarm.soundType != AlarmSoundType.DEFAULT) {
        if (alarm.soundType == AlarmSoundType.CUSTOM && !alarm.customSoundName.isNullOrBlank()) {
            alarm.customSoundName
        } else {
            alarm.soundType.label
        }
    } else null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(50))
                .background(if (alarm.enabled) severityColor else colors.textMuted.copy(alpha = 0.45f))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = valueDisplay,
                    color = if (alarm.enabled) colors.textPrimary else colors.textMuted,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(severityColor.copy(alpha = if (alarm.enabled) 0.16f else 0.08f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = severityLabel,
                        color = if (alarm.enabled) severityColor else colors.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(11.5.dp)
                )
                Text(
                    text = "$scheduleText · $cooldownText" + (if (soundTag != null) " · $soundTag" else ""),
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Switch(
            checked = alarm.enabled,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (colors.isDark) Color.Black else Color.White,
                checkedTrackColor = severityColor,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.surfaceElevated,
                uncheckedBorderColor = colors.hairlineDivider
            )
        )

        IconButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDelete()
            },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Eliminar alarma",
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun copyCustomAudioToInternalStorage(context: android.content.Context, sourceUri: Uri): Uri? {
    return try {
        val alarmsDir = File(context.filesDir, "custom_alarms").apply { if (!exists()) mkdirs() }
        val displayName = getFileNameFromUri(context, sourceUri) ?: "custom_alarm_${System.currentTimeMillis()}.mp3"
        val cleanName = displayName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val destFile = File(alarmsDir, "alarm_${System.currentTimeMillis()}_$cleanName")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(destFile)
    } catch (_: Exception) {
        null
    }
}

private fun getFileNameFromUri(context: android.content.Context, uri: Uri): String? {
    if (uri.scheme == "content") {
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        return cursor.getString(nameIndex)
                    }
                }
            }
        } catch (_: Exception) {}
    }
    return uri.path?.substringAfterLast('/')
}

/**
 * Pantalla completa edge-to-edge de creacion / edicion de alarma en Lienzo Unificado:
 * - Halo radial dinamico segun severidad
 * - Repeticion por pildoras de un toque (sin ExposedDropdownMenuBox)
 * - Sonido mediante Bottom Sheet con vista previa Play/Stop por tono y audio propio
 * - Selector horario 24h con controles +/- sin fallos de cursor
 */
@Composable
fun AlarmCreationDialog(
    existingAlarm: GlucoseAlarm?,
    initialType: AlarmType = AlarmType.LOW,
    unit: GlucoseUnit = GlucoseUnit.MGDL,
    onDismiss: () -> Unit,
    onSave: (GlucoseAlarm) -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var alarmType by remember { mutableStateOf(existingAlarm?.type ?: initialType) }
    val isMmol = unit == GlucoseUnit.MMOL

    var thresholdMgDl by remember {
        mutableFloatStateOf(
            existingAlarm?.thresholdMgDl?.toFloat()
                ?: if (initialType == AlarmType.LOW) 70f else 180f
        )
    }

    var textInput by remember(thresholdMgDl, unit) {
        mutableStateOf(
            if (isMmol) {
                String.format(Locale.US, "%.1f", thresholdMgDl / 18.0182)
            } else {
                thresholdMgDl.roundToInt().toString()
            }
        )
    }

    var severity by remember { mutableStateOf(existingAlarm?.severity ?: AlarmSeverity.ALERT) }
    var soundType by remember { mutableStateOf(existingAlarm?.soundType ?: AlarmSoundType.DEFAULT) }
    var customSoundUri by remember { mutableStateOf(existingAlarm?.customSoundUri) }
    var customSoundName by remember { mutableStateOf(existingAlarm?.customSoundName) }
    var cooldownMinutes by remember { mutableIntStateOf(existingAlarm?.cooldownMinutes ?: 15) }
    var isAllDay by remember { mutableStateOf(existingAlarm?.isAllDay ?: true) }
    var startHour by remember { mutableIntStateOf(existingAlarm?.activeStartHour ?: 22) }
    var startMinute by remember { mutableIntStateOf(existingAlarm?.activeStartMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(existingAlarm?.activeEndHour ?: 8) }
    var endMinute by remember { mutableIntStateOf(existingAlarm?.activeEndMinute ?: 0) }

    var showSoundPickerSheet by remember { mutableStateOf(false) }
    var previewingSound by remember { mutableStateOf<AlarmSoundType?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val localUri = copyCustomAudioToInternalStorage(context, uri)
            if (localUri != null) {
                val name = getFileNameFromUri(context, uri) ?: "audio_personalizado"
                customSoundUri = localUri.toString()
                customSoundName = name
                soundType = AlarmSoundType.CUSTOM
                MobileAlarmNotificationHelper.previewSound(
                    context = context,
                    soundType = AlarmSoundType.CUSTOM,
                    severity = severity,
                    customSoundUri = customSoundUri
                )
                previewingSound = AlarmSoundType.CUSTOM
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            MobileAlarmNotificationHelper.stopPreview()
        }
    }

    val rawDynamicColor = when (severity) {
        AlarmSeverity.URGENT -> colors.urgentCrimson
        AlarmSeverity.ALERT -> if (alarmType == AlarmType.LOW) colors.lowCoral else colors.veryHighOrange
        AlarmSeverity.INFORMATIVE -> colors.arcticCyan
    }
    val dynamicColor by animateColorAsState(
        targetValue = rawDynamicColor,
        animationSpec = tween(240),
        label = "alarmEditorWash"
    )

    val categoryTag = when {
        thresholdMgDl <= 55f -> "Hipoglucemia urgente"
        thresholdMgDl < 70f -> "Glucosa baja"
        thresholdMgDl <= 180f -> "Rango objetivo"
        thresholdMgDl < 250f -> "Glucosa elevada"
        else -> "Hiperglucemia muy alta"
    }

    val cooldownOptions = remember {
        listOf(
            1 to "1 min",
            3 to "3 min",
            5 to "5 min",
            10 to "10 min",
            15 to "15 min",
            30 to "30 min",
            0 to "No repetir"
        )
    }

    val displaySoundText = if (soundType == AlarmSoundType.CUSTOM && !customSoundName.isNullOrBlank()) {
        customSoundName ?: soundType.label
    } else {
        soundType.label
    }

    Dialog(
        onDismissRequest = {
            MobileAlarmNotificationHelper.stopPreview()
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            // Sombreado clinico radial superior edge-to-edge
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                val centerAlpha = if (colors.isDark) 0.24f else 0.14f
                val midAlpha = if (colors.isDark) 0.08f else 0.04f
                val brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to dynamicColor.copy(alpha = centerAlpha),
                        0.50f to dynamicColor.copy(alpha = midAlpha),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.90f
                )
                drawRect(brush = brush)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar limpia Lienzo Unificado
                Row(
                    modifier = Modifier
                        .widthIn(max = responsive.settingsMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.hairlineDivider, CircleShape)
                            .clickable {
                                MobileAlarmNotificationHelper.stopPreview()
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (existingAlarm == null) "Nueva alarma" else "Editar alarma",
                            color = colors.textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Configuración de umbral y sonido (${unit.label})",
                            color = colors.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = responsive.settingsMaxWidth)
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Selector Baja vs Alta en pildora segmentada
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val isLowSelected = alarmType == AlarmType.LOW
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (isLowSelected) colors.lowCoral.copy(alpha = 0.20f) else Color.Transparent)
                                .clickable {
                                    alarmType = AlarmType.LOW
                                    if (thresholdMgDl > 100f) {
                                        thresholdMgDl = 70f
                                        textInput = if (isMmol) String.format(Locale.US, "%.1f", 70f / 18.0182) else "70"
                                    }
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Glucosa baja",
                                fontSize = responsive.clampedSp(13f, maxScale = 1.18f),
                                fontWeight = FontWeight.Bold,
                                color = if (isLowSelected) colors.lowCoral else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (!isLowSelected) colors.highAmber.copy(alpha = 0.20f) else Color.Transparent)
                                .clickable {
                                    alarmType = AlarmType.HIGH
                                    if (thresholdMgDl < 140f) {
                                        thresholdMgDl = 180f
                                        textInput = if (isMmol) String.format(Locale.US, "%.1f", 180f / 18.0182) else "180"
                                    }
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Glucosa alta",
                                fontSize = responsive.clampedSp(13f, maxScale = 1.18f),
                                fontWeight = FontWeight.Bold,
                                color = if (!isLowSelected) colors.highAmber else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 2. Hero de Umbral editable + Slider sincronizado
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, dynamicColor.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "UMBRAL DE DISPARO",
                            color = colors.textMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 122.dp, max = 168.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surfaceElevated)
                                    .border(1.dp, dynamicColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                BasicTextField(
                                    value = textInput,
                                    onValueChange = { input ->
                                        textInput = input.take(5)
                                        if (isMmol) {
                                            val parsed = input.replace(',', '.').toDoubleOrNull()
                                            if (parsed != null && parsed in 2.2..22.2) {
                                                thresholdMgDl = (parsed * 18.0182).toFloat().coerceIn(40f, 400f)
                                            }
                                        } else {
                                            val parsed = input.toIntOrNull()
                                            if (parsed != null && parsed in 40..400) {
                                                thresholdMgDl = parsed.toFloat()
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (isMmol) KeyboardType.Decimal else KeyboardType.Number
                                    ),
                                    textStyle = TextStyle(
                                        fontSize = responsive.clampedSp(34f, maxScale = 1.15f),
                                        fontWeight = FontWeight.Bold,
                                        color = dynamicColor,
                                        textAlign = TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(dynamicColor),
                                    modifier = Modifier.widthIn(min = 96.dp, max = 140.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = unit.label,
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(dynamicColor.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = categoryTag,
                                color = dynamicColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isMmol) {
                            val currentMmol = thresholdMgDl / 18.0182f
                            Slider(
                                value = currentMmol.coerceIn(2.2f, 22.2f),
                                onValueChange = { newMmol ->
                                    val rounded = (newMmol * 10).roundToInt() / 10f
                                    thresholdMgDl = (rounded * 18.0182f).coerceIn(40f, 400f)
                                    textInput = String.format(Locale.US, "%.1f", rounded)
                                },
                                valueRange = 2.2f..22.2f,
                                steps = 199,
                                colors = SliderDefaults.colors(
                                    thumbColor = dynamicColor,
                                    activeTrackColor = dynamicColor,
                                    inactiveTrackColor = colors.hairlineDivider
                                )
                            )
                        } else {
                            Slider(
                                value = thresholdMgDl.coerceIn(40f, 400f),
                                onValueChange = { newMg ->
                                    val rounded = newMg.roundToInt()
                                    thresholdMgDl = rounded.toFloat()
                                    textInput = rounded.toString()
                                },
                                valueRange = 40f..400f,
                                steps = 359,
                                colors = SliderDefaults.colors(
                                    thumbColor = dynamicColor,
                                    activeTrackColor = dynamicColor,
                                    inactiveTrackColor = colors.hairlineDivider
                                )
                            )
                        }
                    }

                    // 3. Preajustes rapidos (etiquetas en espanol limpio)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "PREAJUSTES RÁPIDOS",
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val presets = if (alarmType == AlarmType.LOW) {
                                listOf(
                                    Triple(55f, "Urgente", AlarmSeverity.URGENT),
                                    Triple(70f, "Alerta", AlarmSeverity.ALERT),
                                    Triple(80f, "Informativa", AlarmSeverity.INFORMATIVE)
                                )
                            } else {
                                listOf(
                                    Triple(160f, "Informativa", AlarmSeverity.INFORMATIVE),
                                    Triple(180f, "Alerta", AlarmSeverity.ALERT),
                                    Triple(240f, "Urgente", AlarmSeverity.URGENT)
                                )
                            }
                            presets.forEach { (mgVal, sevLabel, sev) ->
                                val isPresetActive = thresholdMgDl.roundToInt() == mgVal.roundToInt()
                                val valLabel = if (isMmol) String.format(Locale.US, "%.1f", mgVal / 18.0182) else mgVal.roundToInt().toString()
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isPresetActive) dynamicColor.copy(alpha = 0.14f) else colors.surfaceSubtle)
                                        .border(
                                            if (isPresetActive) 1.2.dp else 1.dp,
                                            if (isPresetActive) dynamicColor.copy(alpha = 0.70f) else colors.hairlineDivider,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            thresholdMgDl = mgVal
                                            severity = sev
                                            textInput = valLabel
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "$valLabel ${unit.label}",
                                        color = if (isPresetActive) dynamicColor else colors.textPrimary,
                                        fontSize = responsive.clampedSp(12f, maxScale = 1.12f),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = sevLabel,
                                        color = colors.textSecondary,
                                        fontSize = responsive.clampedSp(10f, maxScale = 1.12f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 4. Severidad y comportamiento
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SEVERIDAD Y COMPORTAMIENTO",
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        val severityCards = listOf(
                            Triple(AlarmSeverity.URGENT, "Urgente", "Vibración continua y aviso de máxima prioridad"),
                            Triple(AlarmSeverity.ALERT, "Alerta", "Aviso sonoro prioritario en móvil y reloj"),
                            Triple(AlarmSeverity.INFORMATIVE, "Informativa", "Notificación discreta y menos intrusiva")
                        )
                        severityCards.forEach { (sev, title, desc) ->
                            val isSelected = severity == sev
                            val sColor = when (sev) {
                                AlarmSeverity.URGENT -> colors.urgentCrimson
                                AlarmSeverity.ALERT -> if (alarmType == AlarmType.LOW) colors.lowCoral else colors.veryHighOrange
                                AlarmSeverity.INFORMATIVE -> colors.arcticCyan
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) sColor.copy(alpha = 0.14f) else colors.surfaceSubtle)
                                    .border(
                                        if (isSelected) 1.2.dp else 1.dp,
                                        if (isSelected) sColor.copy(alpha = 0.72f) else colors.hairlineDivider,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        severity = sev
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) sColor else sColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (colors.isDark) Color.Black else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = desc,
                                        color = colors.textMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // 5. Repeticion mediante pildoras de un toque (sin ExposedDropdownMenuBox)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "INTERVALO DE REPETICIÓN",
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cooldownOptions.forEach { (mins, label) ->
                                val selected = cooldownMinutes == mins
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) colors.mint.copy(alpha = 0.16f) else colors.surfaceSubtle)
                                        .border(
                                            if (selected) 1.2.dp else 1.dp,
                                            if (selected) colors.mint.copy(alpha = 0.70f) else colors.hairlineDivider,
                                            RoundedCornerShape(50)
                                        )
                                        .clickable {
                                            cooldownMinutes = mins
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        .padding(horizontal = 13.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) colors.mint else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 6. Sonido de la alarma: fila tactil que abre Bottom Sheet con preview Play/Stop
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SONIDO DE LA ALARMA",
                            color = colors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                                .clickable { showSoundPickerSheet = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.arcticCyan.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = colors.arcticCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displaySoundText,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Toca para elegir tono o audio del móvil",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                            if (soundType != AlarmSoundType.SILENT) {
                                val isPlayingCurrent = previewingSound == soundType
                                IconButton(
                                    onClick = {
                                        if (isPlayingCurrent) {
                                            MobileAlarmNotificationHelper.stopPreview()
                                            previewingSound = null
                                        } else {
                                            MobileAlarmNotificationHelper.previewSound(
                                                context = context,
                                                soundType = soundType,
                                                severity = severity,
                                                customSoundUri = customSoundUri
                                            )
                                            previewingSound = soundType
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingCurrent) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlayingCurrent) "Detener prueba" else "Probar sonido",
                                        tint = if (isPlayingCurrent) colors.lowCoral else colors.mint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // 7. Horario activo (24 horas vs franja horaria 24h con controles +/-)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceSubtle)
                            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = colors.mint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Activa 24 horas",
                                        color = colors.textPrimary,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Monitorización continua todo el día",
                                        color = colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isAllDay,
                                onCheckedChange = { isAllDay = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (colors.isDark) Color.Black else Color.White,
                                    checkedTrackColor = colors.mint,
                                    uncheckedThumbColor = colors.textMuted,
                                    uncheckedTrackColor = colors.surfaceElevated,
                                    uncheckedBorderColor = colors.hairlineDivider
                                )
                            )
                        }

                        if (!isAllDay) {
                            HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                            if (responsive.isLargeFont || responsive.isNarrowPhone) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TimeStepperBlock(
                                        label = "Inicio (24h)",
                                        hour = startHour,
                                        minute = startMinute,
                                        onChange = { h, m -> startHour = h; startMinute = m },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    TimeStepperBlock(
                                        label = "Fin (24h)",
                                        hour = endHour,
                                        minute = endMinute,
                                        onChange = { h, m -> endHour = h; endMinute = m },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    TimeStepperBlock(
                                        label = "Inicio (24h)",
                                        hour = startHour,
                                        minute = startMinute,
                                        onChange = { h, m -> startHour = h; startMinute = m },
                                        modifier = Modifier.weight(1f)
                                    )
                                    TimeStepperBlock(
                                        label = "Fin (24h)",
                                        hour = endHour,
                                        minute = endMinute,
                                        onChange = { h, m -> endHour = h; endMinute = m },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Footer fijo con pildoras Cancelar / Guardar adaptativas
                HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                ClinicalActionButtonRow(
                    secondaryText = "Cancelar",
                    onSecondaryClick = {
                        MobileAlarmNotificationHelper.stopPreview()
                        onDismiss()
                    },
                    primaryText = "Guardar alarma",
                    onPrimaryClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        MobileAlarmNotificationHelper.stopPreview()
                        val finalThresholdMgDl = thresholdMgDl.roundToInt().coerceIn(40, 400)
                        val alarmToSave = GlucoseAlarm(
                            id = existingAlarm?.id ?: UUID.randomUUID().toString(),
                            type = alarmType,
                            thresholdMgDl = finalThresholdMgDl,
                            severity = severity,
                            cooldownMinutes = cooldownMinutes,
                            enabled = existingAlarm?.enabled ?: true,
                            activeStartHour = startHour,
                            activeStartMinute = startMinute,
                            activeEndHour = endHour,
                            activeEndMinute = endMinute,
                            isAllDay = isAllDay,
                            soundType = soundType,
                            customSoundUri = if (soundType == AlarmSoundType.CUSTOM) customSoundUri else null,
                            customSoundName = if (soundType == AlarmSoundType.CUSTOM) customSoundName else null
                        )
                        onSave(alarmToSave)
                    },
                    primaryContainerColor = dynamicColor,
                    primaryContentColor = if (colors.isDark && severity != AlarmSeverity.URGENT) Color.Black else Color.White,
                    primaryWeight = 1.35f,
                    modifier = Modifier
                        .widthIn(max = responsive.settingsMaxWidth)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }
    }

    if (showSoundPickerSheet) {
        AlarmSoundPickerSheet(
            selectedSound = soundType,
            severity = severity,
            customSoundName = customSoundName,
            previewingSound = previewingSound,
            onTogglePreview = { target ->
                if (previewingSound == target) {
                    MobileAlarmNotificationHelper.stopPreview()
                    previewingSound = null
                } else {
                    MobileAlarmNotificationHelper.previewSound(
                        context = context,
                        soundType = target,
                        severity = severity,
                        customSoundUri = customSoundUri
                    )
                    previewingSound = target
                }
            },
            onSelectSound = { chosen ->
                soundType = chosen
                MobileAlarmNotificationHelper.stopPreview()
                previewingSound = null
                if (chosen == AlarmSoundType.CUSTOM && customSoundUri == null) {
                    showSoundPickerSheet = false
                    audioPickerLauncher.launch("audio/*")
                } else {
                    showSoundPickerSheet = false
                }
            },
            onPickCustomFile = {
                MobileAlarmNotificationHelper.stopPreview()
                previewingSound = null
                showSoundPickerSheet = false
                audioPickerLauncher.launch("audio/*")
            },
            onDismiss = {
                MobileAlarmNotificationHelper.stopPreview()
                previewingSound = null
                showSoundPickerSheet = false
            }
        )
    }
}

@Composable
private fun TimeStepperBlock(
    label: String,
    hour: Int,
    minute: Int,
    onChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val formatted = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    fun stepMinutes(delta: Int) {
        val total = (hour * 60 + minute + delta + 1440) % 1440
        onChange(total / 60, total % 60)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceElevated)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textMuted
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.hairlineDivider, CircleShape)
                    .clickable { stepMinutes(-30) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Restar 30 min", tint = colors.textPrimary, modifier = Modifier.size(15.dp))
            }
            Text(
                text = formatted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSubtle)
                    .border(1.dp, colors.hairlineDivider, CircleShape)
                    .clickable { stepMinutes(30) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Sumar 30 min", tint = colors.textPrimary, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun AlarmSoundPickerSheet(
    selectedSound: AlarmSoundType,
    severity: AlarmSeverity,
    customSoundName: String?,
    previewingSound: AlarmSoundType?,
    onTogglePreview: (AlarmSoundType) -> Unit,
    onSelectSound: (AlarmSoundType) -> Unit,
    onPickCustomFile: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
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
                    .widthIn(max = responsive.dialogMaxWidth)
                    .fillMaxWidth()
                    .heightIn(max = responsive.sheetMaxHeight)
                    .clickable(
                        interactionSource = sheetInteraction,
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.background,
                border = BorderStroke(1.dp, colors.hairlineDivider)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                text = "Sonido de alarma",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Pulsa el icono de reproducir para probar cada tono",
                                fontSize = 11.5.sp,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlarmSoundType.entries.forEach { st ->
                            val isSelected = selectedSound == st
                            val isPlaying = previewingSound == st
                            val detail = when (st) {
                                AlarmSoundType.DEFAULT -> "Según severidad: " + when (severity) {
                                    AlarmSeverity.URGENT -> "Sirena extrema"
                                    AlarmSeverity.ALERT -> "Sirena médica"
                                    AlarmSeverity.INFORMATIVE -> "Alerta estándar"
                                }
                                AlarmSoundType.CUSTOM -> if (!customSoundName.isNullOrBlank()) "Archivo: $customSoundName" else "Elegir MP3, WAV u OGG del móvil"
                                AlarmSoundType.URGENT_EXTREME -> "Tono de alta intensidad para máxima urgencia"
                                AlarmSoundType.URGENT_MEDICAL -> "Sirena clínica de monitorización"
                                AlarmSoundType.ALERT_STANDARD -> "Doble tono clínico fuera de rango"
                                AlarmSoundType.DISCRETE_CHIME -> "Aviso breve y suave"
                                AlarmSoundType.SILENT -> "Sin audio, solo notificación y vibración"
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) colors.mint.copy(alpha = 0.14f) else colors.surfaceSubtle)
                                    .border(
                                        if (isSelected) 1.2.dp else 1.dp,
                                        if (isSelected) colors.mint.copy(alpha = 0.70f) else colors.hairlineDivider,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectSound(st) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = st.label,
                                        fontSize = 13.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) colors.mint else colors.textPrimary
                                    )
                                    Text(
                                        text = detail,
                                        fontSize = 11.sp,
                                        color = colors.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (st != AlarmSoundType.SILENT && (st != AlarmSoundType.CUSTOM || !customSoundName.isNullOrBlank())) {
                                    IconButton(
                                        onClick = { onTogglePreview(st) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = if (isPlaying) "Detener" else "Probar",
                                            tint = if (isPlaying) colors.lowCoral else colors.arcticCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, if (isSelected) colors.mint else colors.textMuted.copy(alpha = 0.5f), CircleShape)
                                        .background(if (isSelected) colors.mint else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = if (colors.isDark) Color.Black else Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(colors.arcticCyan.copy(alpha = 0.14f))
                            .border(1.dp, colors.arcticCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable(onClick = onPickCustomFile)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = colors.arcticCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (customSoundName.isNullOrBlank()) "Elegir archivo de audio del móvil" else "Cambiar audio ($customSoundName)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.arcticCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}
