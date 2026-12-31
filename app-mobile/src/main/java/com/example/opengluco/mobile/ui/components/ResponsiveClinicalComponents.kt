package com.example.opengluco.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.opengluco.mobile.ui.theme.ClinicalTheme

/**
 * Boton principal en pildora con altura minima elastica (nunca fija) y padding horizontal
 * compacto para evitar recortes verticales en pantallas estrechas o con fuentes ampliadas.
 */
@Composable
fun ClinicalPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    containerColor: Color = ClinicalTheme.colors.mint,
    contentColor: Color = if (ClinicalTheme.colors.isDark) Color.Black else Color.White,
    icon: ImageVector? = null,
    fontSizeSp: Float = 13.5f
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textMuted
        ),
        modifier = modifier.heightIn(min = minHeight)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontSize = responsive.clampedSp(fontSizeSp, maxScale = 1.20f),
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Boton secundario en pildora con altura minima elastica y padding seguro para cualquier fontScale.
 */
@Composable
fun ClinicalSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    textColor: Color = ClinicalTheme.colors.textSecondary,
    icon: ImageVector? = null,
    iconTint: Color = textColor,
    fontSizeSp: Float = 13.5f
) {
    val colors = ClinicalTheme.colors
    val responsive = ClinicalTheme.responsive
    Row(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceSubtle)
            .border(1.dp, colors.hairlineDivider, RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontSize = responsive.clampedSp(fontSizeSp, maxScale = 1.20f),
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Pareja de acciones (secundaria + principal) que iguala alturas mediante IntrinsicSize.Min en
 * pantallas estandar y se apila automaticamente en vertical cuando coinciden pantalla estrecha
 * y fuente grande para evitar textos cortados o botones desproporcionados.
 */
@Composable
fun ClinicalActionButtonRow(
    secondaryText: String,
    onSecondaryClick: () -> Unit,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    primaryEnabled: Boolean = true,
    secondaryEnabled: Boolean = true,
    primaryContainerColor: Color = ClinicalTheme.colors.mint,
    primaryContentColor: Color = if (ClinicalTheme.colors.isDark) Color.Black else Color.White,
    primaryIcon: ImageVector? = null,
    secondaryWeight: Float = 1f,
    primaryWeight: Float = 1.28f
) {
    val responsive = ClinicalTheme.responsive
    if (responsive.shouldStackActionButtons) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClinicalPrimaryButton(
                text = primaryText,
                onClick = onPrimaryClick,
                enabled = primaryEnabled,
                containerColor = primaryContainerColor,
                contentColor = primaryContentColor,
                icon = primaryIcon,
                modifier = Modifier.fillMaxWidth()
            )
            ClinicalSecondaryButton(
                text = secondaryText,
                onClick = onSecondaryClick,
                enabled = secondaryEnabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClinicalSecondaryButton(
                text = secondaryText,
                onClick = onSecondaryClick,
                enabled = secondaryEnabled,
                modifier = Modifier
                    .weight(secondaryWeight)
                    .fillMaxHeight()
            )
            ClinicalPrimaryButton(
                text = primaryText,
                onClick = onPrimaryClick,
                enabled = primaryEnabled,
                containerColor = primaryContainerColor,
                contentColor = primaryContentColor,
                icon = primaryIcon,
                modifier = Modifier
                    .weight(primaryWeight)
                    .fillMaxHeight()
            )
        }
    }
}

/**
 * Fila clave-valor adaptativa que garantiza que la etiqueta izquierda nunca colisione
 * con el valor derecho y pasa limpiamente a vertical en fuentes extra grandes con textos largos.
 */
@Composable
fun ClinicalKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = ClinicalTheme.colors.textPrimary,
    labelColor: Color = ClinicalTheme.colors.textSecondary,
    valueFontWeight: FontWeight = FontWeight.SemiBold,
    fontSizeSp: Float = 12.5f
) {
    val responsive = ClinicalTheme.responsive
    val resolvedSize = responsive.clampedSp(fontSizeSp, maxScale = 1.25f)
    val shouldStack = responsive.isExtraLargeFont && (label.length + value.length > 26)

    if (shouldStack) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = resolvedSize,
                color = labelColor
            )
            Text(
                text = value,
                fontSize = resolvedSize,
                fontWeight = valueFontWeight,
                color = valueColor
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = resolvedSize,
                color = labelColor,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                fontSize = resolvedSize,
                fontWeight = valueFontWeight,
                color = valueColor,
                textAlign = TextAlign.End
            )
        }
    }
}
