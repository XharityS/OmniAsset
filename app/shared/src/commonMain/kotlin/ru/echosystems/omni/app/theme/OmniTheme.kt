package ru.echosystems.omni.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

internal object OmniStyle {
    val panel = RoundedCornerShape(24.dp)
    val control = RoundedCornerShape(12.dp)
    val pill = RoundedCornerShape(50)
    val spacing = 8.dp
    val inset = 16.dp
    val target = 48.dp
}

internal val LocalOmniDark = staticCompositionLocalOf { false }

@Composable
internal fun OmniTheme(appearance: Appearance, content: @Composable () -> Unit) {
    val dark = when (appearance.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val accent = appearance.accent.color(dark)
    val text = if (dark) Color(0xFFF1F4E9) else Color(0xFF202820)
    val muted = if (dark) Color(0xFFB4BDAF) else Color(0xFF596454)
    val surface = if (dark) Color(0xFF202620) else Color(0xFFFFFEF8)
    val controls = if (dark) Color(0xFF2C322B) else Color(0xFFE9EBE2)
    val selected = lerp(controls, accent, if (dark) 0.18f else 0.10f)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val palette = base.copy(
        background = if (dark) Color(0xFF141814) else Color(0xFFF4F4ED),
        surface = surface,
        surfaceBright = if (dark) Color(0xFF333B33) else Color.White,
        surfaceDim = if (dark) Color(0xFF141814) else Color(0xFFE1E5DA),
        surfaceContainerLowest = if (dark) Color(0xFF101410) else Color.White,
        surfaceContainerLow = surface,
        surfaceContainerHighest = controls,
        surfaceTint = accent,
        surfaceContainer = if (dark) Color(0xFF262D26) else Color(0xFFF0F1E9),
        surfaceContainerHigh = if (dark) Color(0xFF333B33) else Color.White,
        surfaceVariant = controls,
        onBackground = text,
        onSurface = text,
        onSurfaceVariant = muted,
        primary = accent,
        onPrimary = if (dark) Color(0xFF1E231E) else Color.White,
        primaryContainer = selected,
        onPrimaryContainer = text,
        inversePrimary = appearance.accent.color(!dark),
        inverseSurface = text,
        inverseOnSurface = surface,
        secondary = accent,
        onSecondary = if (dark) Color(0xFF1E231E) else Color.White,
        secondaryContainer = controls,
        onSecondaryContainer = text,
        tertiary = accent,
        onTertiary = if (dark) Color(0xFF1E231E) else Color.White,
        tertiaryContainer = selected,
        onTertiaryContainer = text,
        outline = if (dark) Color(0xFF879383) else Color(0xFF737F70),
        outlineVariant = if (dark) Color(0xFF434F42) else Color(0xFFD6DCD0),
        error = if (dark) Color(0xFFFFB5AA) else Color(0xFF9A3834),
        onError = if (dark) Color(0xFF521F1A) else Color.White,
        errorContainer = if (dark) Color(0xFF48302D) else Color(0xFFF9E5DF),
        onErrorContainer = if (dark) Color(0xFFFFDED7) else Color(0xFF702922)
    )
    MaterialTheme(
        colorScheme = palette,
        shapes = MaterialTheme.shapes.copy(
            medium = OmniStyle.control,
            large = OmniStyle.panel,
            extraLarge = OmniStyle.pill
        )
    ) {
        CompositionLocalProvider(LocalOmniDark provides dark, LocalContentColor provides text, content = content)
    }
}
