package ru.echosystems.omni.app.feature.equipment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import ru.echosystems.omni.app.ui.OmniCard
import ru.echosystems.omni.app.ui.OmniPageHeader
import ru.echosystems.omni.app.ui.omniFocus
import ru.echosystems.omni.app.ui.onPlainEnter
import ru.echosystems.omni.app.ui.OmniInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.echosystems.omni.app.ui.OmniBackground
import ru.echosystems.omni.app.ui.OmniFilter
import ru.echosystems.omni.app.ui.OmniDateField
import ru.echosystems.omni.app.ui.RequiredFieldsNote

@Composable
fun EquipmentFormScreen(
    editing: Boolean,
    state: EquipmentFormState,
    onChange: (EquipmentFormRequest) -> Unit,
    onRetry: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val inventoryFocus = remember { FocusRequester() }
    LaunchedEffect(state.ready) {
        if (state.ready && !editing) inventoryFocus.requestFocus()
    }
    OmniBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = 760.dp).fillMaxWidth().focusGroup().onPreviewKeyEvent { event ->
                    val saveShortcut = (event.isCtrlPressed || event.isMetaPressed) &&
                        (event.key == Key.Enter || event.key == Key.NumPadEnter)
                    if (saveShortcut && state.ready && !state.saving) {
                        if (event.type == KeyEventType.KeyUp) onSave()
                        true
                    } else false
                },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OmniPageHeader(
                    if (editing) "Редактирование оборудования" else "Новое оборудование",
                    onBack,
                    backEnabled = !state.saving
                )
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                when {
                    state.loading -> CircularProgressIndicator()
                    !state.ready -> Button(onClick = onRetry) { Text("Повторить") }
                    else -> OmniCard(Modifier.fillMaxWidth()) {
                        RequiredFieldsNote()
                        EquipmentFields(state, inventoryFocus, onChange)
                        Button(onClick = onSave, enabled = !state.saving, modifier = Modifier.omniFocus()) {
                            Text(if (state.saving) "Сохранение…" else "Сохранить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentFields(state: EquipmentFormState, inventoryFocus: FocusRequester, onChange: (EquipmentFormRequest) -> Unit) {
    val draft = state.draft
    val enabled = !state.saving
    val errors = state.fieldErrors
    EquipmentField("Инвентарный номер", draft.inventoryNumber, enabled, required = true,
        error = errors[EquipmentFormField.INVENTORY], modifier = Modifier.focusRequester(inventoryFocus)) {
        onChange(draft.copy(inventoryNumber = it))
    }
    EquipmentField("Серийный номер", draft.serialNumber, enabled) {
        onChange(draft.copy(serialNumber = it))
    }
    EquipmentChoice("Модель", draft.modelId, state.models, enabled, required = true, error = errors[EquipmentFormField.MODEL]) {
        onChange(draft.copy(modelId = it))
    }
    EquipmentChoice("Статус", draft.statusId, state.statuses, enabled, required = true, error = errors[EquipmentFormField.STATUS]) {
        onChange(draft.copy(statusId = it))
    }
    EquipmentChoice("Расположение", draft.locationId, state.locations, enabled) {
        onChange(draft.copy(locationId = it))
    }
    EquipmentChoice("Подразделение", draft.departmentId, state.departments, enabled) {
        onChange(draft.copy(departmentId = it))
    }
    OmniDateField("Дата покупки", draft.purchaseDate, enabled, errors[EquipmentFormField.PURCHASE]) {
        onChange(draft.copy(purchaseDate = it))
    }
    OmniDateField("Дата ввода", draft.commissioningDate, enabled, errors[EquipmentFormField.COMMISSIONING]) {
        onChange(draft.copy(commissioningDate = it))
    }
    OmniDateField("Гарантия до", draft.warrantyUntil, enabled, errors[EquipmentFormField.WARRANTY]) {
        onChange(draft.copy(warrantyUntil = it))
    }
    EquipmentField("Стоимость", draft.purchasePrice, enabled) {
        onChange(draft.copy(purchasePrice = it))
    }
    EquipmentField("Примечание", draft.notes, enabled, singleLine = false) {
        onChange(draft.copy(notes = it))
    }
}

@Composable
internal fun EquipmentChoice(
    label: String,
    selectedId: Long?,
    options: List<ReferenceItem>,
    enabled: Boolean,
    required: Boolean = false,
    error: String? = null,
    onSelect: (Long?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OmniFilter(
            label = fieldLabel(label, required),
            selectedId = selectedId,
            options = options.map { it.id to it.name },
            onSelect = onSelect,
            modifier = Modifier.fillMaxWidth(),
            clearLabel = if (required) null else "Не указано",
            enabled = enabled,
            valueLabel = if (options.isEmpty()) "Справочник пуст" else "Выбрать"
        )
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun EquipmentField(
    label: String,
    value: String?,
    enabled: Boolean,
    singleLine: Boolean = true,
    required: Boolean = false,
    error: String? = null,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit
) {
    val focus = LocalFocusManager.current
    val fieldModifier = if (singleLine) modifier.onPlainEnter { focus.moveFocus(FocusDirection.Next) } else modifier
    OmniInput(
        value = value.orEmpty(),
        onValueChange = onChange,
        label = { Text(fieldLabel(label, required)) },
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        enabled = enabled,
        singleLine = singleLine,
        modifier = fieldModifier.fillMaxWidth(),
        keyboardOptions = if (singleLine) KeyboardOptions(imeAction = ImeAction.Next) else KeyboardOptions.Default,
        keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Next) })
    )
}

private fun fieldLabel(label: String, required: Boolean) = if (required) "$label *" else label
