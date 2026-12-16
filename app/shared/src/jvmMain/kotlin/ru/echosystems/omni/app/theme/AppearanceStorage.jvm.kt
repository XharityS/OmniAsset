package ru.echosystems.omni.app.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.prefs.Preferences

@Composable
internal actual fun rememberAppearanceStorage(): AppearanceStorage = remember {
    object : AppearanceStorage {
        private val preferences = runCatching { Preferences.userRoot().node("ru/echosystems/omniasset") }.getOrNull()

        override fun load(): String? = runCatching { preferences?.get("appearance", null) }.getOrNull()

        override fun save(value: String) {
            preferences?.put("appearance", value)
        }
    }
}
