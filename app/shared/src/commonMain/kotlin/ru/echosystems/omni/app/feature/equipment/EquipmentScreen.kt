package ru.echosystems.omni.app.feature.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X
import ru.echosystems.omni.app.ui.OmniStatusChip

@Composable
fun EquipmentScreen(
    state: EquipmentUiState,
    wide: Boolean,
    onSearchChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetryFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onStatus: (Long?) -> Unit,
    onCategory: (Long?) -> Unit,
    onLocation: (Long?) -> Unit,
    onAdd: (() -> Unit)? = null,
    onItemClick: (Long) -> Unit
) = EquipmentSearchTheme {
    LaunchedEffect(Unit) { onRefresh() }
    val hasFilters = state.search.isNotEmpty() || state.categoryId != null ||
        state.locationId != null || state.statusIndex != null
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        EquipmentTopBar(state.isLoading, onRefresh)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val table = wide && maxWidth >= 740.dp
            val inlineControls = maxWidth >= 640.dp
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = EquipmentSearchStyle.inset),
                verticalArrangement = Arrangement.spacedBy(if (table) 0.dp else EquipmentSearchStyle.spacing)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = EquipmentSearchStyle.spacing),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            Modifier.padding(EquipmentSearchStyle.inset),
                            verticalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing)
                            ) {
                                EquipmentSearch(state.search, onSearchChanged, Modifier.weight(1f))
                                if (inlineControls && onAdd != null) AddEquipmentButton(onAdd)
                            }
                            if (!inlineControls && onAdd != null) AddEquipmentButton(onAdd)
                            EquipmentFilters(state, inlineControls, onCategory, onLocation, onStatus)
                            if (hasFilters) TextButton(onClick = onClearFilters) { Text("Сбросить поиск и фильтры") }
                            state.filterError?.let {
                                EquipmentFeedback(it, error = true, onAction = onRetryFilters, action = "Повторить загрузку фильтров")
                            }
                        }
                    }
                }
                when {
                    state.isLoading -> item {
                        Column(
                            Modifier.fillMaxWidth().padding(EquipmentSearchStyle.inset)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            verticalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing)
                        ) {
                            Text("Загрузка техники…")
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        }
                    }
                    state.errorMessage != null -> item {
                        EquipmentFeedback(state.errorMessage, error = true, onAction = onRefresh, action = "Повторить поиск")
                    }
                    state.items.isEmpty() -> item {
                        EquipmentFeedback(
                            if (hasFilters) "По этим условиям ничего не найдено" else "В списке пока нет техники",
                            onAction = if (hasFilters) onClearFilters else null,
                            action = "Сбросить условия"
                        )
                    }
                    else -> {
                        if (table) item { EquipmentTableHeader() }
                        items(state.items, key = { it.id }) { equipment ->
                            if (table) EquipmentTableRow(equipment) { onItemClick(equipment.id) }
                            else EquipmentListCard(equipment) { onItemClick(equipment.id) }
                        }
                        if (state.hasMore) item {
                            val error = state.loadMoreError
                            if (error != null) {
                                EquipmentFeedback(error, error = true, onAction = onLoadMore, action = "Повторить загрузку страницы")
                            } else {
                                FilledTonalButton(
                                    onClick = onLoadMore, enabled = !state.isLoadingMore,
                                    modifier = Modifier.padding(vertical = EquipmentSearchStyle.spacing)
                                ) { Text(if (state.isLoadingMore) "Загрузка следующей страницы…" else "Загрузить ещё") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentFilters(
    state: EquipmentUiState,
    inline: Boolean,
    onCategory: (Long?) -> Unit,
    onLocation: (Long?) -> Unit,
    onStatus: (Long?) -> Unit
) {
    val controls: @Composable (Modifier) -> Unit = { modifier ->
        EquipmentFilter("Категория", state.categoryId, state.categories.map { it.id to it.name }, onCategory, modifier)
        EquipmentFilter("Место", state.locationId, state.locations.map { it.id to it.name }, onLocation, modifier)
        EquipmentFilter("Статус", state.statusIndex, equipmentStatuses.mapIndexed { i, status -> i.toLong() to status.second }, onStatus, modifier)
    }
    if (inline) Row(horizontalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing)) {
        controls(Modifier.weight(1f))
    } else Column(verticalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing)) {
        controls(Modifier.fillMaxWidth())
    }
}

@Composable
private fun EquipmentFilter(
    label: String,
    selected: Long?,
    options: List<Pair<Long, String>>,
    onSelect: (Long?) -> Unit,
    modifier: Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val value = options.firstOrNull { it.first == selected }?.second
    val colors = MaterialTheme.colorScheme
    val enabled = options.isNotEmpty()
    val active = selected != null || expanded
    Box(modifier) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = EquipmentSearchStyle.target)
                .equipmentFocus().clip(EquipmentSearchStyle.control)
                .background(if (active) colors.primaryContainer else colors.surfaceVariant)
                .semantics { this.selected = selected != null }
                .clickable(enabled = enabled, role = Role.Button, onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Text(
                    value ?: if (enabled) "Все" else "Нет вариантов",
                    color = when {
                        !enabled -> colors.onSurfaceVariant
                        active -> colors.onPrimaryContainer
                        else -> colors.onSurface
                    },
                    fontWeight = if (selected == null) FontWeight.Normal else FontWeight.SemiBold
                )
            }
            if (enabled) Icon(
                Lucide.ChevronDown, null, Modifier.size(16.dp),
                tint = if (active) colors.onPrimaryContainer else colors.onSurfaceVariant
            )
        }
        DropdownMenu(
            expanded = expanded, onDismissRequest = { expanded = false },
            shape = EquipmentSearchStyle.control, containerColor = colors.surfaceContainerHigh
        ) {
            (listOf(null to "Все") + options).forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    modifier = Modifier.semantics { this.selected = id == selected },
                    trailingIcon = if (id == selected) ({ Icon(Lucide.Check, null, Modifier.size(16.dp)) }) else null,
                    onClick = { expanded = false; onSelect(id) }
                )
            }
        }
    }
}

@Composable
private fun EquipmentFeedback(message: String, error: Boolean = false, onAction: (() -> Unit)?, action: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = EquipmentSearchStyle.spacing),
        shape = MaterialTheme.shapes.medium,
        color = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    ) {
        Column(Modifier.padding(EquipmentSearchStyle.inset)) {
            Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (onAction != null) TextButton(
                onClick = onAction,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
                )
            ) { Text(action) }
        }
    }
}

@Composable
private fun Modifier.equipmentFocus(): Modifier {
    var focused by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium
    return onFocusChanged { focused = it.isFocused }
        .then(if (focused) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape) else Modifier)
}

@Composable
private fun EquipmentTopBar(loading: Boolean, onRefresh: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Техника", Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onRefresh, enabled = !loading) { Icon(Lucide.RefreshCw, "Обновить") }
        }
    }
}

@Composable
private fun EquipmentSearch(search: String, onChange: (String) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    BasicTextField(
        value = search, onValueChange = onChange, singleLine = true,
        modifier = modifier.semantics { contentDescription = "Поиск техники" },
        interactionSource = interaction,
        cursorBrush = SolidColor(colors.primary),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        decorationBox = { input ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = EquipmentSearchStyle.target)
                    .clip(EquipmentSearchStyle.control).background(colors.surfaceVariant)
                    .border(if (focused) 2.dp else 1.dp, if (focused) colors.primary else colors.outlineVariant, EquipmentSearchStyle.control)
                    .padding(start = 12.dp, end = if (search.isEmpty()) 12.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Lucide.Search, null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                Box(Modifier.weight(1f)) {
                    if (search.isEmpty()) Text(
                        "Инвентарный номер, модель или бренд",
                        color = colors.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    input()
                }
                if (search.isNotEmpty()) IconButton(
                    onClick = { onChange("") }, modifier = Modifier.size(EquipmentSearchStyle.target)
                ) { Icon(Lucide.X, "Очистить поиск", Modifier.size(18.dp)) }
            }
        }
    )
}

@Composable
private fun AddEquipmentButton(onAdd: () -> Unit) {
    Button(onClick = onAdd, shape = EquipmentSearchStyle.pill, modifier = Modifier.heightIn(min = EquipmentSearchStyle.target)) {
        Icon(Lucide.Plus, contentDescription = null, modifier = Modifier.size(18.dp))
        Text("Добавить технику", Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun EquipmentTableHeader() {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TableText("Инв. номер", 0.9f, heading = true)
            TableText("Тип и модель", 1.5f, heading = true)
            TableText("Статус", 1.2f, heading = true)
            TableText("Место", 1f, heading = true)
            TableText("Ответственный", 1.2f, heading = true)
        }
    }
}

@Composable
private fun EquipmentTableRow(item: EquipmentRow, onOpen: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().equipmentFocus().clip(MaterialTheme.shapes.medium).clickable(role = Role.Button, onClickLabel = "Открыть карточку", onClick = onOpen)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                TableText(item.inventoryNumber, 0.9f)
                Column(Modifier.weight(1.5f)) {
                    Text("${item.manufacturerName} ${item.modelName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.categoryName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                }
                Box(Modifier.weight(1.2f)) { OmniStatusChip(item.statusCode, item.statusName) }
                TableText(item.locationName ?: "—", 1f)
                TableText(item.responsibleName ?: "—", 1.2f)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun RowScope.TableText(value: String, width: Float, heading: Boolean = false) {
    Text(
        value, Modifier.weight(width), maxLines = 1, overflow = TextOverflow.Ellipsis,
        style = if (heading) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun EquipmentListCard(item: EquipmentRow, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().equipmentFocus().clip(EquipmentSearchStyle.control)
            .clickable(role = Role.Button, onClickLabel = "Открыть карточку", onClick = onOpen),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(EquipmentSearchStyle.spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${item.manufacturerName} ${item.modelName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    listOfNotNull(item.inventoryNumber, item.locationName).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OmniStatusChip(item.statusCode, item.statusName)
            }
            Icon(Lucide.ChevronRight, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
