package ru.echosystems.omni.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import ru.echosystems.omni.app.theme.OmniStyle

@Composable
fun OmniFilter(
    label: String,
    selectedId: Long?,
    options: List<Pair<Long, String>>,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    clearLabel: String? = "Все",
    enabled: Boolean = true,
    valueLabel: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = remember { FocusRequester() }
    val available = enabled && options.isNotEmpty()
    val value = options.firstOrNull { it.first == selectedId }?.second
    val choices = if (clearLabel == null) options else listOf(null to clearLabel) + options
    fun close() {
        expanded = false
        if (available) anchor.requestFocus()
    }

    Box(modifier) {
        FilledTonalButton(
            onClick = { expanded = true },
            enabled = available,
            modifier = Modifier.fillMaxWidth().heightIn(min = OmniStyle.target)
                .focusRequester(anchor).omniFocus(),
            shape = OmniStyle.control
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OmniStyle.spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (valueLabel == null) value ?: label else "$label · ${value ?: valueLabel}",
                    Modifier.weight(1f)
                )
                if (available) Icon(Lucide.ChevronDown, null, Modifier.size(16.dp))
            }
        }
        DropdownMenu(
            expanded = expanded && available,
            onDismissRequest = ::close,
            shape = OmniStyle.control,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            choices.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    modifier = Modifier.semantics { selected = id == selectedId },
                    trailingIcon = if (id == selectedId) ({ Icon(Lucide.Check, null) }) else null,
                    onClick = { close(); onSelect(id) }
                )
            }
        }
    }
}
