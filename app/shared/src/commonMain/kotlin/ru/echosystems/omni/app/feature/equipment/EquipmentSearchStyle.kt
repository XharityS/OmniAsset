package ru.echosystems.omni.app.feature.equipment

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal object EquipmentSearchStyle {
    val panel = RoundedCornerShape(24.dp)
    val control = RoundedCornerShape(12.dp)
    val pill = RoundedCornerShape(50)
    val spacing = 8.dp
    val inset = 16.dp
    val target = 48.dp
}

@Composable
internal fun EquipmentSearchTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    // The Iris accent and warm neutral surfaces are local to the equipment catalog.
    val accent = if (dark) Color(0xFFD4C8FF) else Color(0xFF60478C)
    val text = if (dark) Color(0xFFF1F4E9) else Color(0xFF202820)
    val muted = if (dark) Color(0xFFB4BDAF) else Color(0xFF596454)
    val surface = if (dark) Color(0xFF202620) else Color(0xFFFFFEF8)
    val controls = if (dark) Color(0xFF2C322B) else Color(0xFFE9EBE2)
    val selected = if (dark) Color(0xFF41384D) else Color(0xFFEDE7F4)
    val palette = MaterialTheme.colorScheme.copy(
        background = if (dark) Color(0xFF141814) else Color(0xFFF4F4ED),
        surface = surface,
        surfaceContainer = if (dark) Color(0xFF262D26) else Color(0xFFF0F1E9),
        surfaceContainerHigh = if (dark) Color(0xFF333B33) else Color.White,
        surfaceVariant = controls,
        onBackground = text,
        onSurface = text,
        onSurfaceVariant = muted,
        primary = accent,
        onPrimary = if (dark) Color(0xFF1E231E) else Color.White,
        primaryContainer = selected,
        onPrimaryContainer = if (dark) Color(0xFFF0E8FF) else Color(0xFF48316D),
        secondaryContainer = controls,
        onSecondaryContainer = text,
        outline = if (dark) Color(0xFF879383) else Color(0xFF737F70),
        outlineVariant = if (dark) Color(0xFF434F42) else Color(0xFFD6DCD0),
        error = if (dark) Color(0xFFFFB5AA) else Color(0xFF9A3834),
        errorContainer = if (dark) Color(0xFF48302D) else Color(0xFFF9E5DF),
        onErrorContainer = if (dark) Color(0xFFFFDED7) else Color(0xFF702922)
    )
    MaterialTheme(
        colorScheme = palette,
        shapes = MaterialTheme.shapes.copy(
            medium = EquipmentSearchStyle.control,
            large = EquipmentSearchStyle.panel,
            extraLarge = EquipmentSearchStyle.pill
        )
    ) {
        CompositionLocalProvider(LocalContentColor provides palette.onSurface, content = content)
    }
}
