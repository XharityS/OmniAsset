package ru.echosystems.omni.app.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberAppearanceStorage(): AppearanceStorage {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        object : AppearanceStorage {
            private val preferences = context.getSharedPreferences("omniasset", Context.MODE_PRIVATE)

            override fun load(): String? = preferences.getString("appearance", null)

            override fun save(value: String) {
                preferences.edit().putString("appearance", value).apply()
            }
        }
    }
}
