/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.settings.backup

import android.net.Uri
import xyz.serenitty.calculator.core.backup.AutoBackupState

internal sealed interface BackupUIState {
  data object Loading : BackupUIState

  data class Ready(
    val stats: BackupStats,
    val autoBackup: AutoBackupState,
    val message: BackupMessage?,
  ) : BackupUIState

  data object InProgress : BackupUIState
}

internal data class BackupStats(
  val favoriteUnits: Int,
  val usedUnits: Int,
  val savedExpressions: Int,
  val favoriteTimeZones: Int,
)

internal enum class BackupMessage {
  SAVED,
  WRONG_PASSWORD,
  NOT_A_BACKUP,
  TOO_LARGE,
  FAILED,
}

/**
 * What the password dialog is for. Export asks first and picks the file after, so a cancelled
 * dialog leaves no empty file behind. Import and automatic backups pick first.
 */
internal sealed interface PasswordRequest {
  data object Export : PasswordRequest

  data class Import(val uri: Uri) : PasswordRequest

  data class AutoBackup(val uri: Uri) : PasswordRequest
}
