package ru.echosystems.omni.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import ru.echosystems.omni.app.theme.Accent
import ru.echosystems.omni.app.theme.Appearance
import ru.echosystems.omni.app.theme.CatalogView
import ru.echosystems.omni.app.theme.LocalOmniDark
import ru.echosystems.omni.app.theme.OmniStyle
import ru.echosystems.omni.app.theme.ThemeMode
import ru.echosystems.omni.app.ui.OmniCard
import ru.echosystems.omni.app.ui.OmniPageHeader
import ru.echosystems.omni.app.ui.omniFocus

@Composable
internal fun SettingsScreen(appearance: Appearance, onChange: (Appearance) -> Unit, onBack: () -> Unit) {
    val dark = LocalOmniDark.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(OmniStyle.inset),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 880.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OmniPageHeader("Настройки", onBack)
            OmniCard(Modifier.fillMaxWidth()) {
                Text("Тема", style = MaterialTheme.typography.titleMedium)
                SettingChoices(ThemeMode.entries, appearance.theme, ThemeMode::label) {
                    onChange(appearance.copy(theme = it))
                }
            }
            OmniCard(Modifier.fillMaxWidth()) {
                Text("Акцент", style = MaterialTheme.typography.titleMedium)
                SettingChoices(Accent.entries, appearance.accent, Accent::label, { it.color(dark) }) {
                    onChange(appearance.copy(accent = it))
                }
            }
            OmniCard(Modifier.fillMaxWidth()) {
                Text("Каталог техники", style = MaterialTheme.typography.titleMedium)
                Text("На узком экране техника всегда отображается карточками.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                SettingChoices(CatalogView.entries, appearance.catalogView, CatalogView::label) {
                    onChange(appearance.copy(catalogView = it))
                }
            }
        }
    }
}

@Composable
private fun <T> SettingChoices(
    options: List<T>,
    selection: T,
    label: (T) -> String,
    swatch: ((T) -> Color)? = null,
    onSelect: (T) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(OmniStyle.spacing),
        verticalArrangement = Arrangement.spacedBy(OmniStyle.spacing)
    ) {
        options.forEach { option ->
            val selected = option == selection
            Row(
                Modifier.heightIn(min = OmniStyle.target).omniFocus(OmniStyle.pill).clip(OmniStyle.pill)
                    .background(if (selected) colors.primaryContainer else colors.surfaceVariant)
                    .selectable(selected, role = Role.RadioButton, onClick = { onSelect(option) })
                    .padding(horizontal = 13.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                swatch?.let { Box(Modifier.size(14.dp).background(it(option), CircleShape)) }
                Text(label(option), color = if (selected) colors.onPrimaryContainer else colors.onSurface)
                if (selected) Icon(Lucide.Check, null, Modifier.size(16.dp), tint = colors.primary)
            }
        }
    }
}
