package com.smartexpense.designsystems

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------
// Shared "lively" accent palette — blue / white / black only.
// ---------------------------------------------------------------------------
val LivelyIndigo: Color = Color(0xFF2563EB)
val LivelyViolet: Color = Color(0xFF1D4ED8)
val LivelyPink: Color = Color(0xFF60A5FA)
val LivelyBlue: Color = Color(0xFF1E40AF)
val LivelyCyan: Color = Color(0xFF93C5FD)
val LivelyOrange: Color = Color(0xFF1D4ED8)
val LivelyAmber: Color = Color(0xFF2563EB)
val LivelyGreen: Color = Color(0xFF1E40AF)
val LivelyTeal: Color = Color(0xFF60A5FA)
val LivelyRose: Color = Color(0xFF1E3A8A)

/**
 * Accent color tuned for text and icons on the current surface.
 *
 * The shared palette is designed for light backgrounds; several of its blue
 * stops (e.g. [LivelyRose], [LivelyBlue]) are too dark to read on the dark
 * theme's surfaces. In dark mode this blends the accent toward the theme's
 * light primary blue so labels stay legible while keeping their hue, and it
 * leaves light mode untouched.
 */
@Composable
fun livelyTextColor(accent: Color): Color {
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.5f
    return if (isDarkTheme) {
        lerp(accent, colorScheme.primary, 0.8f)
    } else {
        accent
    }
}

/**
 * Small gradient-backed icon chip used by lively cards and list rows.
 */
@Composable
fun LivelyIconBadge(
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    size: Dp = 40.dp,
    shape: Shape = RoundedCornerShape(13.dp),
    iconTint: Color = Color.White
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.82f), accentEnd)
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(size * 0.5f),
            tint = iconTint
        )
    }
}

/**
 * Accent-tinted gradient card with an optional icon/title header.
 *
 * Used as the building block for settings groups, profile identity, and the
 * about feature list so those screens match the dashboard and reports cards.
 */
@Composable
fun LivelySectionCard(
    accent: Color,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector? = null,
    compact: Boolean = false,
    contentPadding: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 16.dp else 24.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.12f),
                            colorScheme.surface,
                            accent.copy(alpha = 0.02f)
                        )
                    )
                )
                .padding(
                    contentPadding ?: if (compact) {
                        PaddingValues(8.dp)
                    } else {
                        PaddingValues(16.dp)
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            if (icon != null || title != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        LivelyIconBadge(
                            icon = icon,
                            accent = accent,
                            accentEnd = accentEnd,
                            size = 34.dp,
                            shape = RoundedCornerShape(11.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (title != null) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )
                        }
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            content()
        }
    }
}

/**
 * Lively list row with a gradient icon badge, supporting an optional click
 * action or a custom trailing composable. Pass [compact] to reduce vertical
 * padding and icon size for smaller list items (e.g. category rows).
 */
@Composable
fun LivelyInfoRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    compact: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(
                vertical = if (compact) 2.dp else 8.dp,
                horizontal = if (compact) 4.dp else 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LivelyIconBadge(
            icon = icon,
            accent = accent,
            accentEnd = accentEnd,
            size = if (compact) 28.dp else 40.dp,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(if (compact) 14.dp else 20.dp),
                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

/**
 * Lively row with a gradient icon badge and a Material switch.
 */
@Composable
fun LivelyToggleRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LivelyIconBadge(
            icon = icon,
            accent = accent,
            accentEnd = accentEnd,
            size = 40.dp,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
                checkedBorderColor = accent,
                uncheckedThumbColor = colorScheme.outline,
                uncheckedTrackColor = colorScheme.surfaceVariant
            )
        )
    }
}

/**
 * Rounded selectable pill. Gradient-filled when selected, tinted outline when
 * not. Used for theme choices and budget alert thresholds.
 */
@Composable
fun LivelyChoicePill(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(percent = 50)

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.background(
                        Brush.horizontalGradient(colors = listOf(accent, accentEnd))
                    )
                } else {
                    Modifier
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(
                            width = 1.dp,
                            color = accent.copy(alpha = 0.25f),
                            shape = shape
                        )
                }
            )
            .then(
                if (role != null) {
                    Modifier.selectable(
                        selected = selected,
                        enabled = enabled,
                        role = role,
                        onClick = onClick
                    )
                } else {
                    Modifier.clickable(enabled = enabled, onClick = onClick)
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (selected) Color.White else livelyTextColor(accent)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (selected) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White
            )
        }
    }
}

/**
 * Full-width gradient action button used for the primary action on secondary
 * screens (save, sign out, etc.).
 */
@Composable
fun LivelyGradientButton(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
    accentEnd: Color = accent,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val start = if (enabled) accent else accent.copy(alpha = 0.5f)
    val end = if (enabled) accentEnd else accentEnd.copy(alpha = 0.5f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(colors = listOf(start, end))
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}
