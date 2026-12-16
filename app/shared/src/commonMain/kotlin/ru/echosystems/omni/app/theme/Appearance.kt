package ru.echosystems.omni.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal enum class ThemeMode(val label: String) {
    SYSTEM("Системная"), LIGHT("Светлая"), DARK("Тёмная")
}

// The named accents are shared with the EchoUI palette.
internal enum class Accent(val label: String, private val light: Color, private val dark: Color) {
    IRIS("Ирис", Color(0xFF60478C), Color(0xFFD4C8FF)),
    JADE("Нефрит", Color(0xFF386047), Color(0xFFBEDEAA)),
    ROSE("Роза", Color(0xFF8F4A42), Color(0xFFFFBDAD)),
    OCEAN("Океан", Color(0xFF16548A), Color(0xFFA3CEFF)),
    AMBER("Янтарь", Color(0xFF795000), Color(0xFFF9CA77)),
    SLATE("Сланец", Color(0xFF44566E), Color(0xFFC1CEE0)),
    TEAL("Бирюза", Color(0xFF00665D), Color(0xFF75DACE));

    fun color(darkMode: Boolean): Color = if (darkMode) dark else light
}

internal enum class CatalogView(val label: String) {
    CARDS("Карточки"), TABLE("Таблица")
}

internal data class Appearance(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val accent: Accent = Accent.IRIS,
    val catalogView: CatalogView = CatalogView.CARDS
) {
    fun encode(): String = "$theme|$accent|$catalogView"

    companion object {
        fun decode(value: String?): Appearance {
            val parts = value.orEmpty().split('|')
            return Appearance(
                ThemeMode.entries.find { it.name == parts.getOrNull(0) } ?: ThemeMode.SYSTEM,
                Accent.entries.find { it.name == parts.getOrNull(1) } ?: Accent.IRIS,
                CatalogView.entries.find { it.name == parts.getOrNull(2) } ?: CatalogView.CARDS
            )
        }
    }
}

internal interface AppearanceStorage {
    fun load(): String?
    fun save(value: String)
}

@Composable
internal expect fun rememberAppearanceStorage(): AppearanceStorage
