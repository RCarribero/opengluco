package com.example.opengluco.mobile.ui.dashboard.components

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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.opengluco.mobile.ui.theme.ClinicalTheme

enum class LegalNoticeType {
    NONE,
    MEDICAL_DISCLAIMER,
    TRADEMARKS,
    PRIVACY_GDPR,
    DELETE_CONFIRMATION
}

@Composable
fun LegalNoticeDialog(
    type: LegalNoticeType,
    onDismiss: () -> Unit,
    onConfirmDelete: (() -> Unit)? = null
) {
    if (type == LegalNoticeType.NONE) return
    val colors = ClinicalTheme.colors
    val accentColor = if (type == LegalNoticeType.DELETE_CONFIRMATION) colors.lowCoral else colors.mint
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
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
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
                            val headerTitle = when (type) {
                                LegalNoticeType.MEDICAL_DISCLAIMER -> "Descargo de Responsabilidad Médica"
                                LegalNoticeType.TRADEMARKS -> "Propiedad Intelectual y Marcas"
                                LegalNoticeType.PRIVACY_GDPR -> "Protección de Datos Sanitarios (RGPD)"
                                LegalNoticeType.DELETE_CONFIRMATION -> "Eliminar Historial Local"
                                LegalNoticeType.NONE -> ""
                            }

                            Text(
                                text = headerTitle,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )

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
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        when (type) {
                            LegalNoticeType.MEDICAL_DISCLAIMER -> {
                                LegalSectionBox(
                                    badge = "MDR UE 2017/745 / FDA MDDS",
                                    title = "Visualizador Secundario de Conveniencia",
                                    content = "OpenGluco opera como un visor secundario pasivo desarrollado exclusivamente para monitorización informativa y de seguimiento personal.\n\n" +
                                            "1. Marco Regulatorio: No constituye un dispositivo médico certificado bajo el Reglamento Europeo MDR UE 2017/745 ni directrices FDA MDDS.\n\n" +
                                            "2. Prohibido para Dosificación: Está estrictamente prohibido utilizar lecturas, curvas o estimaciones para calcular dosis de insulina o pautas terapéuticas críticas.\n\n" +
                                            "3. Comprobación Capilar Obligatoria: Ante cualquier síntoma de malestar, sospecha o variación brusca, confirme siempre sus niveles mediante una prueba capilar de glucosa en sangre o lector oficial FreeStyle Libre."
                                )
                            }

                            LegalNoticeType.TRADEMARKS -> {
                                LegalSectionBox(
                                    badge = "Uso Legítimo Nominativo",
                                    title = "Titularidad de Marcas",
                                    content = "FreeStyle, Libre, LibreLink, LibreLinkUp, LibreView y logotipos asociados son marcas registradas de Abbott Laboratories y/o Abbott Diabetes Care Inc.\n\n" +
                                            "• OpenGluco es un proyecto independiente y NO está patrocinado, afiliado, autorizado ni respaldado en forma alguna por Abbott Laboratories.\n\n" +
                                            "• Las referencias a dichas marcas se realizan conforme a la doctrina de Uso Legítimo Nominativo para describir la interoperabilidad técnica con el servicio del usuario."
                                )
                            }

                            LegalNoticeType.PRIVACY_GDPR -> {
                                LegalSectionBox(
                                    badge = "RGPD Art. 9 / LOPDGDD",
                                    title = "Tratamiento y Protección de Datos de Salud",
                                    content = "Las lecturas de telemetría constituyen datos sensibles relativos a la salud amparados por el RGPD Art. 9 y normativas aplicables.\n\n" +
                                            "1. Arquitectura 100% Local (Local-First): Credenciales y mediciones se custodian exclusivamente en su dispositivo mediante Android Keystore con cifrado de hardware.\n\n" +
                                            "2. Cero Servidores Intermediarios: La comunicación se establece de forma directa con los servidores de Abbott. Ninguna infraestructura externa recopila ni almacena sus lecturas.\n\n" +
                                            "3. Control y Portabilidad: Puede exportar su histórico íntegro en formato CSV o destruirlo permanentemente en cualquier instante."
                                )
                            }

                            LegalNoticeType.DELETE_CONFIRMATION -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colors.lowCoral.copy(alpha = 0.12f))
                                        .border(1.dp, colors.lowCoral.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "[Aviso] Acción Destructiva Irreversible",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = colors.lowCoral
                                    )
                                    Text(
                                        text = "Se suprimirán de manera definitiva todas las lecturas de glucosa de los últimos 90 días, las sesiones y la caché de cifrado local almacenadas en este dispositivo.\n\n¿Desea proceder con la eliminación completa?",
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = colors.textPrimary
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
                                            .clickable { onDismiss() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Cancelar", fontSize = 13.5.sp, color = colors.textSecondary, fontWeight = FontWeight.SemiBold)
                                    }

                                    Button(
                                        onClick = {
                                            onDismiss()
                                            onConfirmDelete?.invoke()
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.lowCoral,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(48.dp)
                                    ) {
                                        Text("Borrar Todo", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            LegalNoticeType.NONE -> {}
                        }

                        if (type != LegalNoticeType.DELETE_CONFIRMATION) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.mint,
                                    contentColor = if (colors.isDark) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp, bottom = 6.dp)
                                    .height(48.dp)
                            ) {
                                Text("Cerrar", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalSectionBox(
    badge: String,
    title: String,
    content: String
) {
    val colors = ClinicalTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.mint.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = badge,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = colors.mint
            )
        }

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Text(
            text = content,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = colors.textSecondary
        )
    }
}
