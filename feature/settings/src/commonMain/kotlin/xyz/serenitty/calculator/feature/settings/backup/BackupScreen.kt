/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.backup

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import calculator.core.common.generated.resources.*
import dev.zacsweers.metrox.viewmodel.metroViewModel
import java.text.DateFormat
import java.util.Date
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import xyz.serenitty.calculator.core.backup.AutoBackupState
import xyz.serenitty.calculator.core.backup.BACKUP_MIME_TYPE
import xyz.serenitty.calculator.core.backup.backupFileName
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.designsystem.icons.symbols.FileSave
import xyz.serenitty.calculator.core.designsystem.icons.symbols.History
import xyz.serenitty.calculator.core.designsystem.icons.symbols.RestorePage
import xyz.serenitty.calculator.core.designsystem.icons.symbols.Symbols
import xyz.serenitty.calculator.core.designsystem.shapes.Sizes
import xyz.serenitty.calculator.core.ui.EmptyScreen
import xyz.serenitty.calculator.core.ui.ListHeader
import xyz.serenitty.calculator.core.ui.ListItemExpressive
import xyz.serenitty.calculator.core.ui.NavigateUpButton
import xyz.serenitty.calculator.core.ui.firstShapes
import xyz.serenitty.calculator.core.ui.lastShape
import xyz.serenitty.calculator.core.ui.listedShapes
import xyz.serenitty.calculator.core.ui.middleShape
import xyz.serenitty.calculator.core.ui.singleShapes
import xyz.serenitty.calculator.feature.settings.InfoItem
import xyz.serenitty.calculator.feature.settings.SettingsColumn

@Composable
internal fun BackupScreen(navigateUp: () -> Unit) {
  val viewModel: BackupViewModel = metroViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    BackupUIState.Loading -> EmptyScreen()
    BackupUIState.InProgress -> InProgressContent()
    is BackupUIState.Ready -> BackupContent(uiState, viewModel, navigateUp)
  }
}

@Composable
private fun BackupContent(
  uiState: BackupUIState.Ready,
  viewModel: BackupViewModel,
  navigateUp: () -> Unit,
) {
  val context = LocalContext.current
  val exportLauncher =
    rememberLauncherForActivityResult(
      ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
      viewModel::export,
    )
  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
      it?.let { uri -> viewModel.updateRequest(PasswordRequest.Import(uri)) }
    }
  val folderLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
      it?.let { uri -> viewModel.updateRequest(PasswordRequest.AutoBackup(uri)) }
    }

  fun <T> ActivityResultLauncher<T>.launchOrReport(input: T) {
    try {
      launch(input)
    } catch (e: ActivityNotFoundException) {
      Logger.e(e, TAG) { "No app can open documents" }
      viewModel.reportMissingPicker()
    }
  }

  val messageText = uiState.message?.let { stringResource(it.text) }
  LaunchedEffect(uiState.message) {
    if (messageText != null) {
      Toast.makeText(context, messageText, Toast.LENGTH_LONG).show()
      viewModel.consumeMessage()
    }
  }

  SettingsColumn(Res.string.settings_backup, { NavigateUpButton(navigateUp) }) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = Sizes.large),
      horizontalArrangement = Arrangement.spacedBy(Sizes.medium),
    ) {
      ActionButton(Symbols.FileSave, Res.string.settings_back_up) {
        viewModel.updateRequest(PasswordRequest.Export)
      }
      ActionButton(Symbols.RestorePage, Res.string.settings_restore) {
        importLauncher.launchOrReport(arrayOf(BACKUP_MIME_TYPE))
      }
    }

    AutoBackupItems(
      state = uiState.autoBackup,
      onEnable = { folderLauncher.launchOrReport(null) },
      onDisable = viewModel::disableAutoBackup,
    )

    ListHeader(stringResource(Res.string.settings_backup))
    val stats =
      listOf(
        Res.string.settings_saved_expressions to uiState.stats.savedExpressions,
        Res.string.settings_favorite_units to uiState.stats.favoriteUnits,
        Res.string.settings_used_units to uiState.stats.usedUnits,
        Res.string.settings_favorite_time_zones to uiState.stats.favoriteTimeZones,
      )
    stats.forEachIndexed { index, (label, value) ->
      InfoItem(
        title = stringResource(label),
        shape = ListItemDefaults.listedShapes(index, stats.size).shape,
        support = value.toString(),
      )
    }
  }

  viewModel.request?.let { request ->
    PasswordDialog(
      confirm = request !is PasswordRequest.Import,
      warning =
        if (request is PasswordRequest.Import) Res.string.backup_restore_warning
        else Res.string.backup_password_warning,
      onDismiss = { viewModel.updateRequest(null) },
      onConfirm = { password ->
        viewModel.updateRequest(null)
        when (request) {
          PasswordRequest.Export -> {
            viewModel.setExportPassword(password)
            exportLauncher.launchOrReport(backupFileName())
          }
          is PasswordRequest.Import -> viewModel.import(request.uri, password)
          is PasswordRequest.AutoBackup -> viewModel.enableAutoBackup(request.uri, password)
        }
      },
    )
  }
}

@Composable
private fun RowScope.ActionButton(icon: ImageVector, label: StringResource, onClick: () -> Unit) {
  FilledTonalButton(
    onClick = onClick,
    modifier = Modifier.weight(1f),
    contentPadding = PaddingValues(Sizes.small),
  ) {
    Icon(icon, contentDescription = null)
    Text(stringResource(label), Modifier.padding(start = Sizes.small))
  }
}

@Composable
private fun AutoBackupItems(state: AutoBackupState, onEnable: () -> Unit, onDisable: () -> Unit) {
  val enabled = state !is AutoBackupState.Disabled
  ListItemExpressive(
    icon = Symbols.History,
    headlineText = stringResource(Res.string.backup_auto),
    supportingText = stringResource(Res.string.backup_auto_support),
    switchState = enabled,
    onSwitchChange = { if (it) onEnable() else onDisable() },
    shapes = if (enabled) ListItemDefaults.firstShapes else ListItemDefaults.singleShapes,
  )
  when (state) {
    AutoBackupState.Disabled -> Unit
    AutoBackupState.Failed ->
      InfoItem(
        title = stringResource(Res.string.backup_auto_failed),
        shape = ListItemDefaults.lastShape,
        titleColor = MaterialTheme.colorScheme.error,
      )
    is AutoBackupState.Enabled -> {
      InfoItem(
        title = stringResource(Res.string.backup_auto_folder),
        shape = ListItemDefaults.middleShape,
        support = state.folderName,
      )
      InfoItem(
        title = stringResource(Res.string.backup_auto_last),
        shape = ListItemDefaults.lastShape,
        support =
          if (state.lastBackupMillis == 0L) stringResource(Res.string.backup_auto_never)
          else
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
              .format(Date(state.lastBackupMillis)),
      )
    }
  }
}

@Composable
private fun PasswordDialog(
  confirm: Boolean,
  warning: StringResource,
  onDismiss: () -> Unit,
  onConfirm: (CharArray) -> Unit,
) {
  // not rememberTextFieldState: passwords must not reach the saved instance state
  val password = remember { TextFieldState() }
  val repeat = remember { TextFieldState() }
  val error =
    when {
      !confirm -> null
      password.text.length < MIN_PASSWORD_LENGTH -> Res.string.backup_password_short
      repeat.text.isNotEmpty() && repeat.text.toString() != password.text.toString() ->
        Res.string.backup_password_mismatch
      else -> null
    }
  val valid =
    if (confirm) error == null && repeat.text.toString() == password.text.toString()
    else password.text.isNotEmpty()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(Res.string.backup_password)) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Sizes.small),
      ) {
        Text(stringResource(warning))
        PasswordField(password, Res.string.backup_password)
        if (confirm) PasswordField(repeat, Res.string.backup_password_repeat)
        if (error != null && password.text.isNotEmpty()) {
          Text(
            text = stringResource(error),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(password.text.toString().toCharArray()) }, enabled = valid) {
        Text(stringResource(Res.string.common_confirm))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
    },
  )
}

@Composable
private fun PasswordField(state: TextFieldState, label: StringResource) {
  OutlinedSecureTextField(
    state = state,
    label = { Text(stringResource(label)) },
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun InProgressContent() {
  BackHandler {}
  val loading = stringResource(Res.string.common_loading)
  Scaffold(containerColor = MaterialTheme.colorScheme.surfaceContainer) { padding ->
    Box(
      modifier = Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      CircularWavyProgressIndicator(Modifier.semantics { contentDescription = loading })
    }
  }
}

private val BackupMessage.text: StringResource
  get() =
    when (this) {
      BackupMessage.SAVED -> Res.string.backup_saved
      BackupMessage.WRONG_PASSWORD -> Res.string.backup_wrong_password
      BackupMessage.NOT_A_BACKUP -> Res.string.backup_not_a_backup
      BackupMessage.TOO_LARGE -> Res.string.backup_too_large
      BackupMessage.FAILED -> Res.string.backup_failed
    }

private const val MIN_PASSWORD_LENGTH = 8
private const val TAG = "BackupScreen"
