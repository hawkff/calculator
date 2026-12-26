/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import androidx.room.withTransaction
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.security.KeyStore
import java.security.KeyStoreException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.common.Logger
import xyz.serenitty.calculator.core.database.AppDatabaseAndroid
import xyz.serenitty.calculator.core.database.DATABASE_NAME
import xyz.serenitty.calculator.core.datastore.USER_PREFERENCES

/**
 * Encrypted backups of settings and the database. Manual backups ask for a password every time.
 * Automatic backups keep the password-derived key wrapped by an Android Keystore key, so they run
 * without asking, and the same password restores them on any device.
 */
@Inject
@SingleIn(AppScope::class)
class BackupManager(context: Context, private val database: AppDatabaseAndroid) {
  private val context = context.applicationContext
  private val mutex = Mutex()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  // kept apart from the backed up settings: the wrapped key and folder access only work here
  private val autoPrefs = this.context.getSharedPreferences(AUTO_PREFS, Context.MODE_PRIVATE)
  private val _autoBackup = MutableStateFlow(readAutoBackupState())
  val autoBackup: StateFlow<AutoBackupState> = _autoBackup.asStateFlow()

  suspend fun export(target: Uri, password: CharArray) =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val file = BackupCrypto.encrypt(pack(), password)
        context.contentResolver.openOutputStream(target, "wt")?.use { it.write(file) }
          ?: throw FileNotFoundException()
      }
    }

  /** True once after a restore that could not swap the files and kept the old ones. */
  fun takeRestoreFailure(): Boolean {
    val failed = autoPrefs.getBoolean(RESTORE_FAILED, false)
    if (failed) autoPrefs.edit { remove(RESTORE_FAILED) }
    return failed
  }

  /** Replaces settings and database with the backup, then restarts the app. */
  suspend fun import(source: Uri, password: CharArray) =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val file =
          context.contentResolver.openInputStream(source)?.use {
            BackupArchive.readLimited(it, BackupArchive.MAX_BYTES)
          } ?: throw FileNotFoundException()
        val entries = BackupArchive.unpack(BackupCrypto.decrypt(file, password))
        val restored = entries.getValue(BackupArchive.DATABASE)
        // there are no migrations: a database of another version would not open after the restart
        val version = RestoreFiles.userVersion(restored)
        if (version != database.openHelper.readableDatabase.version) throw NotABackupException()
        // written beside the originals first: a full disk fails here and changes nothing. A backup
        // without settings brings back the default ones
        val staged =
          RestoreFiles.stage(
            mapOf(databaseFile to restored, settingsFile to entries[BackupArchive.SETTINGS])
          )
        val journal = restoreJournal(context)
        // an unfinished earlier restore comes first, it was not recovered at startup
        if (!RestoreFiles.recover(journal)) throw IOException("An earlier restore is unfinished")
        RestoreFiles.prepare(staged, journal)
        database.close()
        try {
          if (RestoreFiles.swap(staged, journal)) {
            // the log of the old database must not be replayed on the restored one
            DATABASE_SIDE_FILES.forEach { File(databaseFile.path + it).delete() }
          } else {
            // written now, the process ends right after
            autoPrefs.edit(commit = true) { putBoolean(RESTORE_FAILED, true) }
          }
        } finally {
          // the database is closed, only a fresh start opens it again
          restartApp()
        }
      }
    }

  /** Deletes a file the picker created for an export that can't happen any more. */
  suspend fun discard(document: Uri) =
    withContext(Dispatchers.IO) {
      try {
        DocumentsContract.deleteDocument(context.contentResolver, document)
      } catch (e: Exception) {
        Logger.w(e, TAG) { "Could not delete the unused file" }
      }
    }

  /** Turns on daily backups into [folder] with a key derived from [password]. */
  suspend fun enableAutoBackup(folder: Uri, password: CharArray) =
    withContext(Dispatchers.IO) {
      val salt = BackupCrypto.newSalt()
      val key = BackupCrypto.deriveKey(password, salt, BackupCrypto.ITERATIONS)
      val wrapper = Cipher.getInstance(KEYSTORE_CIPHER)
      wrapper.init(Cipher.ENCRYPT_MODE, keystoreKey(create = true))
      val wrapped = wrapper.doFinal(key)
      key.fill(0)
      // setup, teardown and runs take turns, so a failure is always about the current setup
      mutex.withLock {
        context.contentResolver.takePersistableUriPermission(folder, FOLDER_ACCESS)
        autoPrefs.edit {
          clear()
          putString(FOLDER, folder.toString())
          putString(SALT, salt.encode())
          putInt(ITERATIONS, BackupCrypto.ITERATIONS)
          putString(WRAPPED_KEY, wrapped.encode())
          putString(WRAP_IV, wrapper.iv.encode())
        }
        try {
          writeAutoBackup()
        } catch (e: Exception) {
          // the first backup proves the folder and key work, keep nothing half set up
          clearAutoBackup()
          throw e
        }
        _autoBackup.value = readAutoBackupState()
      }
    }

  suspend fun disableAutoBackup() =
    withContext(Dispatchers.IO) { mutex.withLock { clearAutoBackup() } }

  /** Called when the app goes to the background. Writes at most one backup a day. */
  fun autoBackupIfDue() {
    if (_autoBackup.value !is AutoBackupState.Enabled) return
    scope.launch {
      mutex.withLock {
        // checked under the lock: a second trip to the background may have queued behind a run
        val sinceLast = System.currentTimeMillis() - autoPrefs.getLong(LAST_BACKUP, 0)
        // negative when the clock was ahead during the last backup
        val due = sinceLast !in 0 until AUTO_INTERVAL_MILLIS
        if (!due || autoPrefs.getString(FOLDER, null) == null) return@withLock
        try {
          writeAutoBackup()
        } catch (e: Exception) {
          // a removed folder or a reset keystore: stop instead of failing every day, also after a
          // restart, until automatic backups are set up again
          Logger.e(e, TAG) { "Automatic backup failed" }
          autoPrefs.edit { putBoolean(FAILED, true) }
        }
        _autoBackup.value = readAutoBackupState()
      }
    }
  }

  private fun clearAutoBackup() {
    autoPrefs.getString(FOLDER, null)?.let { folder ->
      try {
        context.contentResolver.releasePersistableUriPermission(folder.toUri(), FOLDER_ACCESS)
      } catch (e: SecurityException) {
        Logger.w(e, TAG) { "Folder access already gone" }
      }
    }
    autoPrefs.edit { clear() }
    try {
      keyStore().deleteEntry(KEYSTORE_ALIAS)
    } catch (e: KeyStoreException) {
      Logger.w(e, TAG) { "Keystore key stays" }
    } finally {
      _autoBackup.value = readAutoBackupState()
    }
  }

  /** Writes one automatic backup. Callers hold [mutex]. */
  private suspend fun writeAutoBackup() {
    val config = readAutoConfig() ?: return
    val key = config.unwrapKey(keystoreKey(create = false))
    val file = BackupCrypto.encrypt(pack(), key, config.salt, config.iterations)
    key.fill(0)

    val resolver = context.contentResolver
    val parent =
      DocumentsContract.buildDocumentUriUsingTree(
        config.folder,
        DocumentsContract.getTreeDocumentId(config.folder),
      )
    val name = AUTO_PREFIX + LocalDateTime.now().format(FILE_DATE) + EXTENSION
    // written under a temporary name, only a finished file gets one that retention counts
    val document =
      DocumentsContract.createDocument(resolver, parent, BACKUP_MIME_TYPE, name + PART).orMissing()
    resolver.openOutputStream(document, "wt").orMissing().use { it.write(file) }
    DocumentsContract.renameDocument(resolver, document, name).orMissing()
    pruneAutoBackups(config.folder)
    autoPrefs.edit { putLong(LAST_BACKUP, System.currentTimeMillis()) }
  }

  private fun readAutoConfig(): AutoConfig? {
    val values =
      listOf(FOLDER, SALT, WRAPPED_KEY, WRAP_IV).associateWith {
        autoPrefs.getString(it, null) ?: return null
      }
    return AutoConfig(
      folder = values.getValue(FOLDER).toUri(),
      salt = values.getValue(SALT).decode(),
      iterations = autoPrefs.getInt(ITERATIONS, BackupCrypto.ITERATIONS),
      wrapped = values.getValue(WRAPPED_KEY).decode(),
      wrapIv = values.getValue(WRAP_IV).decode(),
    )
  }

  private fun pruneAutoBackups(folder: Uri) {
    val children =
      DocumentsContract.buildChildDocumentsUriUsingTree(
        folder,
        DocumentsContract.getTreeDocumentId(folder),
      )
    val projection =
      arrayOf(
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
      )
    val backups = mutableListOf<Pair<String, String>>()
    val abandoned = mutableListOf<String>()
    context.contentResolver.query(children, projection, null, null, null)?.use { cursor ->
      while (cursor.moveToNext()) {
        val name = cursor.getString(1) ?: continue
        when {
          !name.startsWith(AUTO_PREFIX) -> Unit
          name.endsWith(EXTENSION) -> backups += cursor.getString(0) to name
          // left over from a run that stopped halfway
          name.endsWith(PART) -> abandoned += cursor.getString(0)
        }
      }
    }
    // names start with the date, so the newest sort last
    val stale = backups.sortedByDescending { it.second }.drop(AUTO_KEEP).map { it.first }
    (stale + abandoned).forEach { id ->
      DocumentsContract.deleteDocument(
        context.contentResolver,
        DocumentsContract.buildDocumentUriUsingTree(folder, id),
      )
    }
  }

  private suspend fun pack(): ByteArray {
    val snapshot = File(context.cacheDir, SNAPSHOT_NAME)
    try {
      snapshotDatabase(snapshot)
      // the same limit restore applies, so every saved backup can be restored
      val size = snapshot.length() + (settingsFile.takeIf(File::exists)?.length() ?: 0L)
      if (size > BackupArchive.MAX_PACKED_BYTES) throw BackupTooLargeException()
      return BackupArchive.pack(
        buildMap {
          put(BackupArchive.DATABASE, snapshot)
          if (settingsFile.exists()) put(BackupArchive.SETTINGS, settingsFile)
        }
      )
    } finally {
      snapshot.delete()
    }
  }

  /** A copy of the database from one moment, while the app may keep writing to it. */
  private suspend fun snapshotDatabase(target: File) {
    target.delete()
    val sqlite = database.openHelper.writableDatabase
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      // SQLite 3.27 and newer, from Android 11, writes a consistent copy itself
      sqlite.execSQL("VACUUM INTO ?", arrayOf(target.path))
      return
    }
    repeat(SNAPSHOT_ATTEMPTS) {
      sqlite.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
      // writers wait while the transaction is open; an empty log means the file has every commit
      val copied = database.withTransaction {
        val log = File(databaseFile.path + "-wal")
        (!log.exists() || log.length() == 0L).also { empty ->
          if (empty) databaseFile.copyTo(target, overwrite = true)
        }
      }
      if (copied) return
    }
    throw IOException("The database stayed busy")
  }

  private fun readAutoBackupState(): AutoBackupState {
    val folder = autoPrefs.getString(FOLDER, null) ?: return AutoBackupState.Disabled
    if (autoPrefs.getBoolean(FAILED, false)) return AutoBackupState.Failed
    return AutoBackupState.Enabled(
      folderName = folder.toUri().lastPathSegment?.substringAfterLast(':').orEmpty(),
      lastBackupMillis = autoPrefs.getLong(LAST_BACKUP, 0),
    )
  }

  private fun restartApp() {
    val intent =
      context.packageManager.getLaunchIntentForPackage(context.packageName)
        ?: error("No launch intent")
    context.startActivity(Intent.makeRestartActivityTask(intent.component))
    Runtime.getRuntime().exit(0)
  }

  private val databaseFile: File
    get() = context.getDatabasePath(DATABASE_NAME)

  // the path DataStore's preferencesDataStoreFile uses
  private val settingsFile: File
    get() = File(context.filesDir, "datastore/$USER_PREFERENCES.preferences_pb")

  private fun keyStore() = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

  private fun keystoreKey(create: Boolean): SecretKey {
    val existing = keyStore().getKey(KEYSTORE_ALIAS, null) as SecretKey?
    if (existing != null || !create) return existing ?: error("Keystore key missing")
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    generator.init(
      KeyGenParameterSpec.Builder(
          KEYSTORE_ALIAS,
          KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(KEYSTORE_KEY_BITS)
        .build()
    )
    return generator.generateKey()
  }
}

private class AutoConfig(
  val folder: Uri,
  val salt: ByteArray,
  val iterations: Int,
  val wrapped: ByteArray,
  val wrapIv: ByteArray,
) {
  fun unwrapKey(keystoreKey: SecretKey): ByteArray {
    val unwrapper = Cipher.getInstance(KEYSTORE_CIPHER)
    unwrapper.init(Cipher.DECRYPT_MODE, keystoreKey, GCMParameterSpec(KEYSTORE_TAG_BITS, wrapIv))
    return unwrapper.doFinal(wrapped)
  }
}

/**
 * Puts the files of a restore that was cut short back as they were. Runs at startup, before
 * anything opens the database.
 */
fun recoverInterruptedRestore(context: Context) {
  if (!RestoreFiles.recover(restoreJournal(context))) {
    Logger.e(tag = TAG) { "Could not put the files of an interrupted restore back" }
  }
}

private fun restoreJournal(context: Context) = File(context.filesDir, RESTORE_JOURNAL)

/** More data than a backup can hold. */
class BackupTooLargeException : IOException()

private fun <T> T?.orMissing(): T = this ?: throw FileNotFoundException()

sealed interface AutoBackupState {
  data object Disabled : AutoBackupState

  data class Enabled(val folderName: String, val lastBackupMillis: Long) : AutoBackupState

  data object Failed : AutoBackupState
}

/** File name for a manual backup, sorted by date. */
fun backupFileName(): String = "calculator-" + LocalDateTime.now().format(FILE_DATE) + EXTENSION

private fun String.toUri(): Uri = Uri.parse(this)

private fun ByteArray.encode(): String = Base64.encodeToString(this, Base64.NO_WRAP)

private fun String.decode(): ByteArray = Base64.decode(this, Base64.NO_WRAP)

const val BACKUP_MIME_TYPE = "application/octet-stream"
private const val EXTENSION = ".backup"
private const val AUTO_PREFIX = "calculator-auto-"
private const val AUTO_KEEP = 7
private const val AUTO_INTERVAL_MILLIS = 24L * 60 * 60 * 1000
private val FILE_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss")
private const val FOLDER_ACCESS =
  Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
private const val AUTO_PREFS = "auto_backup"
private const val FOLDER = "folder"
private const val SALT = "salt"
private const val ITERATIONS = "iterations"
private const val WRAPPED_KEY = "wrapped_key"
private const val WRAP_IV = "wrap_iv"
private const val LAST_BACKUP = "last_backup"
private const val FAILED = "failed"
private const val SNAPSHOT_NAME = "backup-snapshot.db"
private const val SNAPSHOT_ATTEMPTS = 3
private const val RESTORE_FAILED = "restore_failed"
private const val RESTORE_JOURNAL = "restore.journal"
private const val PART = ".part"
private val DATABASE_SIDE_FILES = listOf("-wal", "-shm", "-journal")
private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEYSTORE_ALIAS = "auto_backup"
private const val KEYSTORE_CIPHER = "AES/GCM/NoPadding"
private const val KEYSTORE_TAG_BITS = 128
private const val KEYSTORE_KEY_BITS = 256
private const val TAG = "BackupManager"
