/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Settings and database files packed into one zip, keyed by fixed entry names. */
internal object BackupArchive {
  const val SETTINGS = "settings.preferences_pb"
  const val DATABASE = "database.db"

  /** Backups are a few megabytes at most, anything far beyond that is not one. */
  const val MAX_BYTES = 64L * 1024 * 1024

  /** What a backup may pack, with room left for the archive and encryption around it. */
  const val MAX_PACKED_BYTES = MAX_BYTES - 1024 * 1024

  /** Reads all of [input], or fails with [NotABackupException] past [limit] bytes. */
  fun readLimited(input: InputStream, limit: Long): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
      val read = input.read(buffer)
      if (read < 0) break
      total += read
      if (total > limit) throw NotABackupException()
      output.write(buffer, 0, read)
    }
    return output.toByteArray()
  }

  fun pack(files: Map<String, File>): ByteArray {
    val bytes = ByteArrayOutputStream()
    ZipOutputStream(bytes).use { zip ->
      files.forEach { (name, file) ->
        zip.putNextEntry(ZipEntry(name))
        file.inputStream().use { it.copyTo(zip) }
        zip.closeEntry()
      }
    }
    return bytes.toByteArray()
  }

  /** Reads every entry before anything is written, so a broken archive leaves the app untouched. */
  fun unpack(archive: ByteArray): Map<String, ByteArray> {
    val entries = mutableMapOf<String, ByteArray>()
    ZipInputStream(ByteArrayInputStream(archive)).use { zip ->
      var entry = zip.nextEntry
      var left = MAX_BYTES
      while (entry != null) {
        if (entry.name !in KNOWN || entry.name in entries) throw NotABackupException()
        // the total limit also stops small files that unpack into huge ones
        val bytes = readLimited(zip, left)
        left -= bytes.size
        entries[entry.name] = bytes
        entry = zip.nextEntry
      }
    }
    if (DATABASE !in entries) throw NotABackupException()
    return entries
  }

  private val KNOWN = setOf(SETTINGS, DATABASE)
}
