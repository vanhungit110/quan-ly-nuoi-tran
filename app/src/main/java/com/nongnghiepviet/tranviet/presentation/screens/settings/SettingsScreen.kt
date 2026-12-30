package com.nongnghiepviet.tranviet.presentation.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.R
import com.nongnghiepviet.tranviet.data.datastore.UserPreferences
import com.nongnghiepviet.tranviet.domain.model.AppSettings
import com.nongnghiepviet.tranviet.domain.model.FontSizePreference
import com.nongnghiepviet.tranviet.domain.model.ThemeModePreference
import com.nongnghiepviet.tranviet.domain.repository.BackupRepository
import com.nongnghiepviet.tranviet.presentation.common.ConfirmDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val backupRepository: BackupRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = userPreferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message.asSharedFlow()

    fun setThemeMode(mode: ThemeModePreference) {
        viewModelScope.launch { userPreferences.setThemeMode(mode) }
    }

    fun setFontSize(size: FontSizePreference) {
        viewModelScope.launch { userPreferences.setFontSize(size) }
    }

    fun exportBackup(writeAction: suspend (String) -> Unit, successMsg: String, errPrefix: String) {
        viewModelScope.launch {
            _isBusy.value = true
            backupRepository.exportToJson()
                .onSuccess { json ->
                    runCatching { withContext(Dispatchers.IO) { writeAction(json) } }
                        .onSuccess { _message.emit(successMsg) }
                        .onFailure { _message.emit("$errPrefix ${it.message}") }
                }
                .onFailure { _message.emit("$errPrefix ${it.message}") }
            _isBusy.value = false
        }
    }

    fun importBackup(readAction: suspend () -> String, successMsg: String, errPrefix: String) {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching { withContext(Dispatchers.IO) { readAction() } }
                .onSuccess { json ->
                    backupRepository.importFromJson(json)
                        .onSuccess { _message.emit(successMsg) }
                        .onFailure { _message.emit("$errPrefix ${it.message}") }
                }
                .onFailure { _message.emit("$errPrefix ${it.message}") }
            _isBusy.value = false
        }
    }

    fun resetAllData(doneMsg: String) {
        viewModelScope.launch {
            _isBusy.value = true
            backupRepository.clearAllData()
                .onSuccess { _message.emit(doneMsg) }
                .onFailure { _message.emit(it.message ?: "Lỗi xóa dữ liệu") }
            _isBusy.value = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }
    var confirmWord by remember { mutableStateOf("") }

    val backupOkMsg = stringResource(R.string.settings_backup_success)
    val restoreOkMsg = stringResource(R.string.settings_restore_success)
    val resetOkMsg = stringResource(R.string.settings_reset_done)
    val resetKeyword = stringResource(R.string.settings_reset_keyword)

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportBackup(
                writeAction = { json ->
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                },
                successMsg = backupOkMsg,
                errPrefix = "Lỗi:"
            )
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importBackup(
                readAction = {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: ""
                },
                successMsg = restoreOkMsg,
                errPrefix = "Lỗi:"
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.message.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.settings_theme_label), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.themeMode == ThemeModePreference.SYSTEM,
                                onClick = { viewModel.setThemeMode(ThemeModePreference.SYSTEM) },
                                label = { Text(stringResource(R.string.settings_theme_system)) }
                            )
                            FilterChip(
                                selected = settings.themeMode == ThemeModePreference.LIGHT,
                                onClick = { viewModel.setThemeMode(ThemeModePreference.LIGHT) },
                                label = { Text(stringResource(R.string.settings_theme_light)) }
                            )
                            FilterChip(
                                selected = settings.themeMode == ThemeModePreference.DARK,
                                onClick = { viewModel.setThemeMode(ThemeModePreference.DARK) },
                                label = { Text(stringResource(R.string.settings_theme_dark)) }
                            )
                        }
                        HorizontalDivider()
                        Text(stringResource(R.string.settings_font_label), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = settings.fontSize == FontSizePreference.SMALL,
                                onClick = { viewModel.setFontSize(FontSizePreference.SMALL) },
                                label = { Text(stringResource(R.string.settings_font_small)) }
                            )
                            FilterChip(
                                selected = settings.fontSize == FontSizePreference.MEDIUM,
                                onClick = { viewModel.setFontSize(FontSizePreference.MEDIUM) },
                                label = { Text(stringResource(R.string.settings_font_medium)) }
                            )
                            FilterChip(
                                selected = settings.fontSize == FontSizePreference.LARGE,
                                onClick = { viewModel.setFontSize(FontSizePreference.LARGE) },
                                label = { Text(stringResource(R.string.settings_font_large)) }
                            )
                        }
                    }
                }
            }

            item {
                Text(stringResource(R.string.settings_data_section), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Rounded.Backup,
                            title = stringResource(R.string.settings_backup_export),
                            subtitle = stringResource(R.string.settings_backup_export_sub),
                            onClick = { exportLauncher.launch("tranviet_backup.json") }
                        )
                        HorizontalDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.Restore,
                            title = stringResource(R.string.settings_backup_import),
                            subtitle = stringResource(R.string.settings_backup_import_sub),
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }
                        )
                        HorizontalDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.DeleteForever,
                            title = stringResource(R.string.settings_reset_all),
                            subtitle = stringResource(R.string.settings_reset_all_sub),
                            isDestructive = true,
                            onClick = { showResetStep1 = true }
                        )
                    }
                }
            }

            item {
                Text(stringResource(R.string.settings_info_section), style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.settings_about),
                            subtitle = stringResource(R.string.app_version_label, "1.0.0"),
                            onClick = onOpenAbout
                        )
                        HorizontalDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.PrivacyTip,
                            title = stringResource(R.string.settings_privacy),
                            subtitle = stringResource(R.string.about_offline_badge),
                            onClick = onOpenPrivacy
                        )
                    }
                }
            }
        }
    }

    if (isBusy) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.settings_backup_progress)) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.loading_data))
                }
            },
            confirmButton = {}
        )
    }

    if (showResetStep1) {
        ConfirmDialog(
            title = stringResource(R.string.settings_reset_step1_title),
            message = stringResource(R.string.settings_reset_step1_msg),
            confirmText = stringResource(R.string.action_next),
            isDestructive = true,
            onConfirm = {
                showResetStep1 = false
                confirmWord = ""
                showResetStep2 = true
            },
            onDismiss = { showResetStep1 = false }
        )
    }

    if (showResetStep2) {
        AlertDialog(
            onDismissRequest = { showResetStep2 = false },
            title = { Text(stringResource(R.string.settings_reset_step2_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.settings_reset_step2_msg))
                    OutlinedTextField(
                        value = confirmWord,
                        onValueChange = { confirmWord = it },
                        placeholder = { Text(resetKeyword) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = confirmWord.trim() == resetKeyword,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        showResetStep2 = false
                        viewModel.resetAllData(resetOkMsg)
                    }
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = { TextButton(onClick = { showResetStep2 = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.about_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.brand_icon),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(112.dp).clip(RoundedCornerShape(24.dp))
            )
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.app_version_label, "1.0.0"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.about_offline_badge),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.about_developer_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(stringResource(R.string.about_developer_value), style = MaterialTheme.typography.titleSmall)
                }
            }
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.encyclopedia_compliance_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.encyclopedia_compliance_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.privacy_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.privacy_body),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }
    }
}

