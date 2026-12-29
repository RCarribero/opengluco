package com.example.opengluco.mobile.ui.dashboard.components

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.opengluco.core.model.GlucoseEventMarker
import com.example.opengluco.core.model.GlucoseEventType
import com.example.opengluco.mobile.ui.theme.ClinicalTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun GlucoseEventNotesMenuButton(
    markerCount: Int,
    onAddNote: () -> Unit,
    onViewNotes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }

    val pillBg by animateColorAsState(
        targetValue = when {
            expanded -> colors.mint.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
            markerCount > 0 -> colors.mint.copy(alpha = if (colors.isDark) 0.12f else 0.09f)
            else -> colors.surfaceSubtle
        },
        animationSpec = tween(180),
        label = "notesPillBg"
    )
    val pillBorder by animateColorAsState(
        targetValue = when {
            expanded -> colors.mint.copy(alpha = 0.55f)
            markerCount > 0 -> colors.mint.copy(alpha = 0.28f)
            else -> colors.hairlineDivider
        },
        animationSpec = tween(180),
        label = "notesPillBorder"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(pillBg)
                .border(1.dp, pillBorder, RoundedCornerShape(50))
                .clickable { expanded = !expanded }
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.EventNote,
                contentDescription = if (markerCount > 0) "Notas y eventos, $markerCount guardadas" else "Notas y eventos",
                tint = if (markerCount > 0 || expanded) colors.mint else colors.textSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (markerCount > 0) "Notas · $markerCount" else "Notas",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (markerCount > 0 || expanded) colors.mint else colors.textSecondary,
                maxLines = 1
            )
        }

        if (expanded) {
            val yOffsetPx = with(density) { 36.dp.roundToPx() }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, yOffsetPx),
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (colors.isDark) Color(0xFF0A0E14) else colors.background,
                    border = BorderStroke(1.dp, colors.hairlineDivider),
                    shadowElevation = if (colors.isDark) 14.dp else 10.dp,
                    modifier = Modifier.width(256.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "NOTAS CLÍNICAS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (markerCount > 0) colors.mint.copy(alpha = 0.14f)
                                        else colors.surfaceSubtle
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (markerCount == 1) "1 marca" else "$markerCount marcas",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (markerCount > 0) colors.mint else colors.textMuted
                                )
                            }
                        }

                        HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)

                        NotesPopoverActionRow(
                            icon = Icons.Default.Add,
                            accentColor = colors.mint,
                            title = "Añadir nota",
                            subtitle = "Al punto seleccionado del gráfico",
                            onClick = {
                                expanded = false
                                onAddNote()
                            }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = colors.hairlineDivider,
                            thickness = 1.dp
                        )

                        NotesPopoverActionRow(
                            icon = Icons.AutoMirrored.Filled.EventNote,
                            accentColor = colors.arcticCyan,
                            title = "Ver todas las notas",
                            subtitle = if (markerCount == 0) "Todavía no hay registros" else "Historial, búsqueda y filtros",
                            onClick = {
                                expanded = false
                                onViewNotes()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesPopoverActionRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun GlucoseEventEditorDialog(
    measurementTime: String,
    glucoseValue: String,
    canSave: Boolean,
    selectedType: GlucoseEventType,
    note: String,
    onTypeSelected: (GlucoseEventType) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val targetAccent = eventColor(selectedType)
    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(240),
        label = "noteEditorAccent"
    )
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
                )
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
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
                    // Sombreado clinico radial superior reactivo a la categoria elegida
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        val centerAlpha = if (colors.isDark) 0.20f else 0.13f
                        val midAlpha = if (colors.isDark) 0.06f else 0.04f
                        val brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to animatedAccent.copy(alpha = centerAlpha),
                                0.50f to animatedAccent.copy(alpha = midAlpha),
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Indicador superior minimalista
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        // Cabecera limpia
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Nueva nota",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Registra un evento vinculado a esta lectura",
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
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

                        // Lectura vinculada (franja sutil integrada en el lienzo)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.surfaceSubtle)
                                .border(1.dp, colors.hairlineDivider, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(animatedAccent)
                                )
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = measurementTime,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(animatedAccent.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = glucoseValue,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = animatedAccent
                                )
                            }
                        }

                        // Cuadricula 2x2 de categorias (sin cortes en scroll horizontal)
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(
                                text = "CATEGORÍA",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = colors.textMuted
                            )
                            val types = GlucoseEventType.entries
                            for (rowStart in types.indices step 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    for (col in 0..1) {
                                        val idx = rowStart + col
                                        if (idx < types.size) {
                                            val type = types[idx]
                                            EventCategoryTile(
                                                type = type,
                                                selected = selectedType == type,
                                                onClick = { onTypeSelected(type) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        // Campo de texto estilizado al tema clinico
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DETALLE OPCIONAL",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = colors.textMuted
                                )
                                Text(
                                    text = "${note.length}/250",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }

                            OutlinedTextField(
                                value = note,
                                onValueChange = { onNoteChanged(it.take(250)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                placeholder = {
                                    Text(
                                        text = "Ej. Desayuno ligero, caminata de 30 min...",
                                        fontSize = 13.sp,
                                        color = colors.textMuted
                                    )
                                },
                                minLines = 3,
                                maxLines = 4,
                                textStyle = TextStyle(
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = colors.textPrimary
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surfaceSubtle,
                                    unfocusedContainerColor = colors.surfaceSubtle,
                                    focusedBorderColor = animatedAccent.copy(alpha = 0.75f),
                                    unfocusedBorderColor = colors.hairlineDivider,
                                    cursorColor = animatedAccent,
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary
                                )
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Guardado cifrado localmente en este dispositivo.",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                        }

                        // Botonera inferior en pildoras limpias
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cancelar",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                            }

                            Button(
                                onClick = onSave,
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp),
                                enabled = canSave,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.mint,
                                    contentColor = if (colors.isDark) Color.Black else Color.White,
                                    disabledContainerColor = colors.surfaceSubtle,
                                    disabledContentColor = colors.textMuted
                                )
                            ) {
                                Text(
                                    text = "Guardar nota",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCategoryTile(
    type: GlucoseEventType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = ClinicalTheme.colors
    val accent = eventColor(type)
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = if (colors.isDark) 0.16f else 0.12f) else colors.surfaceSubtle,
        animationSpec = tween(180),
        label = "catTileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.72f) else colors.hairlineDivider,
        animationSpec = tween(180),
        label = "catTileBorder"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(if (selected) 1.2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (selected) 0.24f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = eventIcon(type),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = type.label,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlucoseEventListDialog(
    markers: List<GlucoseEventMarker>,
    onAddNote: () -> Unit,
    onDelete: (GlucoseEventMarker) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    var searchText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<GlucoseEventType?>(null) }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val filteredMarkers = remember(markers, searchText, selectedType) {
        val query = searchText.trim()
        markers.asSequence()
            .filter { selectedType == null || it.type == selectedType }
            .filter { marker ->
                query.isBlank() || listOf(
                    marker.type.label,
                    marker.note.orEmpty(),
                    dateFormatter.format(Date(marker.timestampMs)),
                    timeFormatter.format(Date(marker.timestampMs))
                ).any { it.contains(query, ignoreCase = true) }
            }
            .sortedByDescending { it.timestampMs }
            .toList()
    }

    val groupedByDay = remember(filteredMarkers) {
        filteredMarkers.groupBy { formatDayGroupHeader(it.timestampMs) }
    }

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
                .background(colors.background)
        ) {
            // Sombreado clinico radial superior (100% edge-to-edge detras de la barra de estado)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            ) {
                val centerAlpha = if (colors.isDark) 0.22f else 0.14f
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Barra superior limpia estilo Lienzo Unificado
                Row(
                    modifier = Modifier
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
                            .clickable(onClick = onDismiss),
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
                            text = "Notas y eventos",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = when (markers.size) {
                                0 -> "Sin anotaciones guardadas"
                                1 -> "1 marca registrada"
                                else -> "${markers.size} marcas registradas"
                            },
                            fontSize = 11.5.sp,
                            color = colors.textSecondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.mint)
                            .clickable(onClick = onAddNote)
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (colors.isDark) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Nueva",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (colors.isDark) Color.Black else Color.White
                        )
                    }
                }

                // Buscador pildora + filtros por categoria
                if (markers.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NotesSearchPill(
                            query = searchText,
                            onQueryChange = { searchText = it }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NotesFilterPill(
                                label = "Todas · ${markers.size}",
                                selected = selectedType == null,
                                accentColor = colors.mint,
                                onClick = { selectedType = null }
                            )
                            GlucoseEventType.entries.forEach { type ->
                                val count = markers.count { it.type == type }
                                if (count > 0) {
                                    NotesFilterPill(
                                        label = "${type.label} · $count",
                                        selected = selectedType == type,
                                        accentColor = eventColor(type),
                                        onClick = { selectedType = if (selectedType == type) null else type }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.hairlineDivider, thickness = 1.dp)
                }

                // Feed cronologico agrupado por dia o estado vacio
                if (filteredMarkers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyNotesState(
                            hasFilters = markers.isNotEmpty(),
                            onClearFilters = {
                                searchText = ""
                                selectedType = null
                            },
                            onAddNote = onAddNote
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 28.dp)
                    ) {
                        groupedByDay.forEach { (dayLabel, dayMarkers) ->
                            item(key = "header_$dayLabel") {
                                Text(
                                    text = dayLabel.uppercase(Locale.getDefault()),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = colors.textMuted,
                                    modifier = Modifier.padding(
                                        start = 18.dp,
                                        end = 18.dp,
                                        top = 18.dp,
                                        bottom = 6.dp
                                    )
                                )
                            }
                            itemsIndexed(
                                items = dayMarkers,
                                key = { _, m -> m.id }
                            ) { index, marker ->
                                EventNoteTimelineRow(
                                    marker = marker,
                                    onDelete = { onDelete(marker) }
                                )
                                if (index < dayMarkers.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 68.dp, end = 18.dp),
                                        color = colors.hairlineDivider,
                                        thickness = 1.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesSearchPill(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val colors = ClinicalTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = "Buscar por texto, fecha o categoría...",
                    fontSize = 13.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 13.5.sp,
                    color = colors.textPrimary
                ),
                cursorBrush = SolidColor(colors.mint),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Limpiar búsqueda",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun NotesFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val bgColor = if (selected) accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.13f) else colors.surfaceSubtle
    val borderColor = if (selected) accentColor.copy(alpha = 0.65f) else colors.hairlineDivider
    val textColor = if (selected) accentColor else colors.textSecondary

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun EventNoteTimelineRow(
    marker: GlucoseEventMarker,
    onDelete: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val markerColor = eventColor(marker.type)
    val formattedTime = remember(marker.timestampMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(marker.timestampMs))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 10.dp, top = 13.dp, bottom = 13.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(markerColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = eventIcon(marker.type),
                contentDescription = null,
                tint = markerColor,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = marker.type.label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surfaceSubtle)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = formattedTime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = marker.note?.takeIf { it.isNotBlank() } ?: "Sin comentario adicional",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = if (marker.note.isNullOrBlank()) colors.textMuted else colors.textSecondary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Eliminar ${marker.type.label.lowercase(Locale.getDefault())}",
                tint = colors.textMuted,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun GlucoseEventDeleteDialog(
    marker: GlucoseEventMarker,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = ClinicalTheme.colors
    val markerTime = remember(marker.timestampMs) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(marker.timestampMs))
    }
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
                            .height(170.dp)
                    ) {
                        val centerAlpha = if (colors.isDark) 0.22f else 0.13f
                        val midAlpha = if (colors.isDark) 0.06f else 0.04f
                        val brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to colors.lowCoral.copy(alpha = centerAlpha),
                                0.50f to colors.lowCoral.copy(alpha = midAlpha),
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
                            .navigationBarsPadding()
                            .padding(horizontal = 22.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.hairlineDivider)
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.lowCoral.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = colors.lowCoral,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Text(
                            text = "¿Eliminar esta nota?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Se eliminará la marca de ${marker.type.label.lowercase(Locale.getDefault())} del $markerTime.",
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.surfaceSubtle)
                                    .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cancelar",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textSecondary
                                )
                            }

                            Button(
                                onClick = onConfirm,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.lowCoral,
                                    contentColor = if (colors.isDark) Color.Black else Color.White
                                )
                            ) {
                                Text(
                                    text = "Eliminar",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotesState(
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
    onAddNote: () -> Unit
) {
    val colors = ClinicalTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.mint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.EventNote,
                contentDescription = null,
                tint = colors.mint,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = if (hasFilters) "Sin resultados" else "Tu diario clínico está vacío",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (hasFilters) {
                "Prueba con otra búsqueda o cambia la categoría seleccionada."
            } else {
                "Añade comidas, actividad o cambios de sensor sobre cualquier punto del gráfico."
            },
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = if (hasFilters) onClearFilters else onAddNote,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasFilters) colors.surfaceElevated else colors.mint,
                contentColor = if (hasFilters) colors.textPrimary else if (colors.isDark) Color.Black else Color.White
            )
        ) {
            Text(
                text = if (hasFilters) "Limpiar filtros" else "Añadir primera nota",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatDayGroupHeader(timestampMs: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestampMs }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> "Hoy"
        sameYear && dayDiff == 1 -> "Ayer"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestampMs))
    }
}

private fun eventIcon(type: GlucoseEventType): ImageVector = when (type) {
    GlucoseEventType.MEAL -> Icons.Default.Restaurant
    GlucoseEventType.ACTIVITY -> Icons.AutoMirrored.Filled.DirectionsRun
    GlucoseEventType.ILLNESS -> Icons.Default.MedicalServices
    GlucoseEventType.SENSOR_CHANGE -> Icons.Default.Sensors
}

@Composable
private fun eventColor(type: GlucoseEventType): Color {
    val colors = ClinicalTheme.colors
    return when (type) {
        GlucoseEventType.MEAL -> colors.arcticCyan
        GlucoseEventType.ACTIVITY -> colors.mint
        GlucoseEventType.ILLNESS -> colors.highAmber
        GlucoseEventType.SENSOR_CHANGE -> colors.textSecondary
    }
}
