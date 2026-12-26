/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupArchiveTest {
  @Test
  fun packAndUnpack() {
    val database = File.createTempFile("database", null).apply { writeBytes(byteArrayOf(1, 2, 3)) }
    val settings = File.createTempFile("settings", null).apply { writeBytes(byteArrayOf(4)) }
    val entries =
      BackupArchive.unpack(
        BackupArchive.pack(
          mapOf(BackupArchive.DATABASE to database, BackupArchive.SETTINGS to settings)
        )
      )
    assertEquals(setOf(BackupArchive.DATABASE, BackupArchive.SETTINGS), entries.keys)
    assertArrayEquals(byteArrayOf(1, 2, 3), entries[BackupArchive.DATABASE])
    assertArrayEquals(byteArrayOf(4), entries[BackupArchive.SETTINGS])
    database.delete()
    settings.delete()
  }

  @Test
  fun rejectsUnknownAndMissingEntries() {
    assertThrows(NotABackupException::class.java) {
      BackupArchive.unpack(zip(BackupArchive.DATABASE, "../evil"))
    }
    assertThrows(NotABackupException::class.java) {
      BackupArchive.unpack(zip(BackupArchive.SETTINGS))
    }
  }

  @Test
  fun readLimitedStopsPastTheLimit() {
    assertArrayEquals(
      ByteArray(10),
      BackupArchive.readLimited(ByteArrayInputStream(ByteArray(10)), 10),
    )
    assertThrows(NotABackupException::class.java) {
      BackupArchive.readLimited(ByteArrayInputStream(ByteArray(11)), 10)
    }
  }

  private fun zip(vararg names: String): ByteArray {
    val bytes = ByteArrayOutputStream()
    ZipOutputStream(bytes).use { zip ->
      names.forEach {
        zip.putNextEntry(ZipEntry(it))
        zip.write(1)
        zip.closeEntry()
      }
    }
    return bytes.toByteArray()
  }
}
