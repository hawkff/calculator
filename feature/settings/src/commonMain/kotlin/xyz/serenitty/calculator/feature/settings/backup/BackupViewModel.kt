/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.backup

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import xyz.serenitty.calculator.core.backup.BackupManager
import xyz.serenitty.calculator.core.backup.BackupTooLargeException
import xyz.serenitty.calculator.core.backup.NotABackupException
import xyz.serenitty.calculator.core.backup.WrongPasswordException
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.common.stateIn
import xyz.serenitty.calculator.core.database.AppStatsDao

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class BackupViewModel(appStatsDao: AppStatsDao, private val backupManager: BackupManager) :
  ViewModel() {
  private val inProgress = MutableStateFlow(false)
  private val message = MutableStateFlow<BackupMessage?>(null)
  private val stats =
    combine(
      appStatsDao.favoriteUnitsSize(),
      appStatsDao.usedUnitsCount(),
      appStatsDao.savedExpressionCount(),
      appStatsDao.favoriteTimeZones(),
      ::BackupStats,
    )

  internal val uiState =
    combine(stats, backupManager.autoBackup, inProgress, message) {
        stats,
        autoBackup,
        inProgress,
        message ->
        if (inProgress) return@combine BackupUIState.InProgress
        BackupUIState.Ready(stats, autoBackup, message)
      }
      .stateIn(viewModelScope, BackupUIState.Loading)

  // in memory only, it waits here while the file picker is open and survives rotation
  private var exportPassword: CharArray? = null

  internal fun setExportPassword(password: CharArray) {
    exportPassword = password
  }

  /** Writes the backup into [uri], picked after [setExportPassword]. */
  internal fun export(uri: Uri?) {
    val password = exportPassword
    exportPassword = null
    when {
      uri == null -> Unit
      // the picker outlived the app process and with it the password: drop the empty file
      password == null -> viewModelScope.launch { backupManager.discard(uri) }
      else -> run(BackupMessage.SAVED) { backupManager.export(uri, password) }
    }
  }

  /** No app on this device can pick a file or folder. */
  internal fun reportMissingPicker() {
    exportPassword = null
    message.value = BackupMessage.FAILED
  }

  internal fun import(uri: Uri, password: CharArray) = run { backupManager.import(uri, password) }

  internal fun enableAutoBackup(folder: Uri, password: CharArray) =
    run(BackupMessage.SAVED) { backupManager.enableAutoBackup(folder, password) }

  internal fun disableAutoBackup() = run { backupManager.disableAutoBackup() }

  /** The open password dialog, kept here so rotation doesn't drop the picked file. */
  internal var request by mutableStateOf<PasswordRequest?>(null)
    private set

  internal fun updateRequest(newRequest: PasswordRequest?) {
    request = newRequest
  }

  init {
    // a restore that had to keep the old files reports it here, after the restart
    if (backupManager.takeRestoreFailure()) message.value = BackupMessage.FAILED
  }

  internal fun consumeMessage() {
    message.value = null
  }

  private fun run(success: BackupMessage? = null, action: suspend () -> Unit) {
    if (inProgress.value) return
    viewModelScope.launch {
      inProgress.value = true
      message.value =
        try {
          action()
          success
        } catch (e: CancellationException) {
          throw e
        } catch (_: WrongPasswordException) {
          BackupMessage.WRONG_PASSWORD
        } catch (_: NotABackupException) {
          BackupMessage.NOT_A_BACKUP
        } catch (_: BackupTooLargeException) {
          BackupMessage.TOO_LARGE
        } catch (e: Exception) {
          Logger.e(e, TAG) { "Backup action failed" }
          BackupMessage.FAILED
        }
      inProgress.value = false
    }
  }
}

private const val TAG = "BackupViewModel"
