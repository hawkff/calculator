/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.io.File
import java.nio.ByteBuffer
import java.nio.file.Files
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RestoreFilesTest {
  private val dir = Files.createTempDirectory("restore").toFile()
  private val journal = File(Files.createTempDirectory("journal").toFile(), "restore.journal")

  @Test
  fun userVersionFromTheHeader() {
    val header = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII).copyOf(100)
    ByteBuffer.wrap(header).putInt(60, 9)
    assertEquals(9, RestoreFiles.userVersion(header))
    assertThrows(NotABackupException::class.java) { RestoreFiles.userVersion(ByteArray(100)) }
  }

  @Test
  fun replaceSwapsEveryFile() {
    val database = file("db", "old db")
    val settings = file("settings", "old settings")
    val staged = RestoreFiles.stage(mapOf(database to "new db".toByteArray(), settings to null))
    RestoreFiles.prepare(staged, journal)
    assertTrue(RestoreFiles.swap(staged, journal))
    assertArrayEquals("new db".toByteArray(), database.readBytes())
    // no settings in the backup: the defaults come back
    assertFalse(settings.exists())
    assertEquals(listOf("db"), dir.list()!!.toList())
    assertFalse(journal.exists())
  }

  @Test
  fun failedReplaceKeepsTheOriginals() {
    val database = file("db", "old db")
    val settings = file("settings", "old settings")
    val staged = RestoreFiles.stage(mapOf(database to "new db".toByteArray()))
    // the staged settings file is gone by the time it should move in
    val broken = staged + (settings to File(dir, "missing.restore"))
    RestoreFiles.prepare(broken, journal)
    assertFalse(RestoreFiles.swap(broken, journal))
    assertArrayEquals("old db".toByteArray(), database.readBytes())
    assertArrayEquals("old settings".toByteArray(), settings.readBytes())
    assertEquals(setOf("db", "settings"), dir.list()!!.toSet())
  }

  @Test
  fun recoverUndoesAnInterruptedSwap() {
    // as a kill leaves it: the database moved aside, the new one in, settings not yet created
    val database = file("db", "new db")
    file("db.old", "old db")
    val settings = file("settings", "new settings")
    journal.writeText("true\t${database.path}\nfalse\t${settings.path}")
    assertTrue(RestoreFiles.recover(journal))
    assertArrayEquals("old db".toByteArray(), database.readBytes())
    assertFalse(settings.exists())
    assertFalse(journal.exists())
    assertEquals(listOf("db"), dir.list()!!.toList())
  }

  @Test
  fun prepareClearsOriginalsOfEarlierRestores() {
    // a restore that finished but was killed before its .old file went away
    val database = file("db", "current db")
    file("db.old", "older db")
    val staged = RestoreFiles.stage(mapOf(database to "new db".toByteArray()))
    RestoreFiles.prepare(staged, journal)
    // killed right after prepare: recovery keeps the current database, not the older one
    assertTrue(RestoreFiles.recover(journal))
    assertArrayEquals("current db".toByteArray(), database.readBytes())
    assertEquals(listOf("db"), dir.list()!!.toList())
  }

  @Test
  fun recoverWithoutJournalChangesNothing() {
    val database = file("db", "db")
    assertTrue(RestoreFiles.recover(journal))
    assertArrayEquals("db".toByteArray(), database.readBytes())
  }

  private fun file(name: String, content: String) = File(dir, name).apply { writeText(content) }
}
