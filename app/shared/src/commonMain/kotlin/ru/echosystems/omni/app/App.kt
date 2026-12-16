package ru.echosystems.omni.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.echosystems.omni.app.navigation.AppNavigation
import ru.echosystems.omni.app.theme.Appearance
import ru.echosystems.omni.app.theme.OmniTheme
import ru.echosystems.omni.app.theme.rememberAppearanceStorage

@Composable
fun OmniAssetApp() {
    val storage = rememberAppearanceStorage()
    var appearance by remember(storage) { mutableStateOf(Appearance.decode(storage.load())) }
    OmniTheme(appearance) {
        AppNavigation(appearance) { updated ->
            appearance = updated
            storage.save(updated.encode())
        }
    }
}
