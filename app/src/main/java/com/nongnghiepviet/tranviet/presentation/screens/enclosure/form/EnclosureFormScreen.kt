package com.nongnghiepviet.tranviet.presentation.screens.enclosure.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.domain.model.EnclosureModel
import com.nongnghiepviet.tranviet.domain.model.PythonCatalog
import com.nongnghiepviet.tranviet.domain.repository.EnclosureRepository
import com.nongnghiepviet.tranviet.presentation.common.AppDropdownField
import com.nongnghiepviet.tranviet.presentation.common.ConfirmDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EnclosureFormState(
    val id: Long = 0L,
    val code: String = "",
    val name: String = "",
    val sizeDescription: String = "2m × 1m × 1m",
    val tempText: String = "29.5",
    val humidityText: String = "70",
    val lockType: String = PythonCatalog.lockTypes.first(),
    val safetyVerified: Boolean = true,
    val status: String = PythonCatalog.enclosureStatuses.first(),
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val isDirty: Boolean = false,
    val codeError: Int? = null,
    val nameError: Int? = null,
    val tempError: Int? = null,
    val humidityError: Int? = null
)

@HiltViewModel
class EnclosureFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EnclosureRepository
) : ViewModel() {

    private val editId: Long = savedStateHandle["enclosureId"] ?: 0L

    private val _state = MutableStateFlow(EnclosureFormState())
    val state: StateFlow<EnclosureFormState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    init {
        if (editId > 0L) {
            viewModelScope.launch {
                repository.getById(editId).onSuccess { e ->
                    if (e != null) {
                        _state.update {
                            it.copy(
                                id = e.id, code = e.code, name = e.name,
                                sizeDescription = e.sizeDescription,
                                tempText = e.temperatureC.toString(),
                                humidityText = e.humidityPercent.toString(),
                                lockType = e.lockType, safetyVerified = e.safetyVerified,
                                status = e.status, notes = e.notes, createdAt = e.createdAt,
                                isDirty = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateCode(v: String) = _state.update { it.copy(code = v, codeError = null, isDirty = true) }
    fun updateName(v: String) = _state.update { it.copy(name = v, nameError = null, isDirty = true) }
    fun updateSize(v: String) = _state.update { it.copy(sizeDescription = v, isDirty = true) }
    fun updateTemp(v: String) = _state.update { it.copy(tempText = v, tempError = null, isDirty = true) }
    fun updateHumidity(v: String) = _state.update { it.copy(humidityText = v, humidityError = null, isDirty = true) }
    fun updateLock(v: String) = _state.update { it.copy(lockType = v, isDirty = true) }
    fun updateSafety(v: Boolean) = _state.update { it.copy(safetyVerified = v, isDirty = true) }
    fun updateStatus(v: String) = _state.update { it.copy(status = v, isDirty = true) }
    fun updateNotes(v: String) = _state.update { it.copy(notes = v, isDirty = true) }

    fun save() {
        val s = _state.value
        val codeErr = if (s.code.isBlank()) R.string.val_required else null
        val nameErr = if (s.name.isBlank()) R.string.val_required else null
        val temp = s.tempText.replace(',', '.').toDoubleOrNull()
        val tempErr = when {
            temp == null -> R.string.val_number_invalid
            temp !in 15.0..45.0 -> R.string.val_temp_range
            else -> null
        }
        val hum = s.humidityText.replace(',', '.').toDoubleOrNull()
        val humErr = when {
            hum == null -> R.string.val_number_invalid
            hum !in 20.0..100.0 -> R.string.val_humidity_range
            else -> null
        }
        if (listOf(codeErr, nameErr, tempErr, humErr).any { it != null }) {
            _state.update { it.copy(codeError = codeErr, nameError = nameErr, tempError = tempErr, humidityError = humErr) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.save(
                EnclosureModel(
                    id = s.id, code = s.code.trim(), name = s.name.trim(),
                    sizeDescription = s.sizeDescription.trim(),
                    temperatureC = temp!!, humidityPercent = hum!!,
                    lockType = s.lockType, safetyVerified = s.safetyVerified,
                    status = s.status, notes = s.notes.trim(), createdAt = s.createdAt
                )
            ).onSuccess {
                _state.update { it.copy(isLoading = false, isDirty = false) }
                _saved.emit(Unit)
            }.onFailure {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnclosureFormScreen(
    onBack: () -> Unit,
    viewModel: EnclosureFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDiscard by remember { mutableStateOf(false) }
    val handleBack = { if (state.isDirty) showDiscard = true else onBack() }

    BackHandler(onBack = handleBack)
    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (state.id == 0L) stringResource(R.string.enclosure_form_add_title)
                        else stringResource(R.string.enclosure_form_edit_title)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.code, onValueChange = viewModel::updateCode,
                label = { Text(stringResource(R.string.enclosure_field_code)) },
                isError = state.codeError != null,
                supportingText = state.codeError?.let { { Text(stringResource(it)) } },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.name, onValueChange = viewModel::updateName,
                label = { Text(stringResource(R.string.enclosure_field_name)) },
                isError = state.nameError != null,
                supportingText = state.nameError?.let { { Text(stringResource(it)) } },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.sizeDescription, onValueChange = viewModel::updateSize,
                label = { Text(stringResource(R.string.enclosure_field_size)) },
                singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.tempText, onValueChange = viewModel::updateTemp,
                    label = { Text(stringResource(R.string.enclosure_field_temp)) },
                    isError = state.tempError != null,
                    supportingText = state.tempError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.humidityText, onValueChange = viewModel::updateHumidity,
                    label = { Text(stringResource(R.string.enclosure_field_humidity)) },
                    isError = state.humidityError != null,
                    supportingText = state.humidityError?.let { { Text(stringResource(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)
                )
            }
            AppDropdownField(
                label = stringResource(R.string.enclosure_field_lock),
                selectedValue = state.lockType,
                options = PythonCatalog.lockTypes,
                onSelected = viewModel::updateLock
            )
            AppDropdownField(
                label = stringResource(R.string.enclosure_field_status),
                selectedValue = state.status,
                options = PythonCatalog.enclosureStatuses,
                onSelected = viewModel::updateStatus
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.enclosure_field_verified), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = state.safetyVerified, onCheckedChange = viewModel::updateSafety)
            }
            OutlinedTextField(
                value = state.notes, onValueChange = viewModel::updateNotes,
                label = { Text(stringResource(R.string.python_field_notes)) },
                minLines = 3, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = viewModel::save,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                else Text(stringResource(R.string.action_save))
            }
        }
    }

    if (showDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_discard_title),
            message = stringResource(R.string.dialog_discard_message),
            confirmText = stringResource(R.string.dialog_discard_confirm),
            isDestructive = true,
            onConfirm = { showDiscard = false; onBack() },
            onDismiss = { showDiscard = false }
        )
    }
}

