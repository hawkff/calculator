/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.io.File
import java.io.IOException
import java.nio.ByteBuffer

/** Swaps restored files in all at once, or not at all. */
internal object RestoreFiles {
  /** user_version of an SQLite database, read from its header. */
  fun userVersion(database: ByteArray): Int {
    val sqlite = database.size >= HEADER_SIZE && database.copyOf(MAGIC.size).contentEquals(MAGIC)
    if (!sqlite) throw NotABackupException()
    return ByteBuffer.wrap(database, USER_VERSION_OFFSET, Int.SIZE_BYTES).int
  }

  /**
   * Writes the new content of each target into a file beside it. Null content stages the removal of
   * the target. Nothing is left behind when a write fails.
   */
  fun stage(contents: Map<File, ByteArray?>): Map<File, File?> {
    val staged = mutableMapOf<File, File?>()
    try {
      contents.forEach { (target, bytes) -> staged[target] = bytes?.let { stageOne(target, it) } }
    } catch (e: IOException) {
      staged.values.forEach { it?.delete() }
      throw e
    }
    return staged
  }

  /**
   * Gets [staged] ready to swap: clears originals left from earlier restores, so recovery can only
   * ever use the ones this swap makes, and writes [journal] with every target and whether it
   * exists. Runs before the database closes; a failure here changes nothing.
   */
  fun prepare(staged: Map<File, File?>, journal: File) {
    try {
      staged.keys.forEach { if (!it.old.deleteIfThere()) throw IOException("Stale ${it.old.name}") }
      journal.writeText(staged.keys.joinToString("\n") { "${it.exists()}$SEPARATOR${it.path}" })
    } catch (e: IOException) {
      staged.values.forEach { it?.delete() }
      journal.delete()
      throw e
    }
  }

  /**
   * Moves every original aside, then the staged files into place. The journal from [prepare] lists
   * the targets until the swap is complete, so [recover] can undo a swap that a failure, a crash or
   * a kill cut short.
   *
   * @return false when it rolled back
   */
  fun swap(staged: Map<File, File?>, journal: File): Boolean {
    val done =
      try {
        staged.keys.filter(File::exists).forEach { it.moveTo(it.old) }
        staged.forEach { (target, temp) -> temp?.moveTo(target) }
        // the journal going away is what marks the swap complete
        journal.deleteIfThere() || journal.clear()
      } catch (_: IOException) {
        false
      }
    if (!done) {
      recover(journal)
      return false
    }
    staged.keys.forEach { it.old.delete() }
    return true
  }

  /**
   * Puts the originals of an unfinished swap back: targets that existed get their original, new
   * ones go away. [journal] stays when that fails, so the next start tries again.
   *
   * @return false when an original could not be put back
   */
  fun recover(journal: File): Boolean {
    if (!journal.exists()) return true
    var recovered = true
    journal.readLines().filter(String::isNotEmpty).forEach { line ->
      val existed = line.substringBefore(SEPARATOR).toBoolean()
      val target = File(line.substringAfter(SEPARATOR))
      File(target.path + STAGED_SUFFIX).delete()
      val old = target.old
      val putBack =
        when {
          // never existed: whatever is there now is new
          !existed -> target.deleteIfThere() && old.deleteIfThere()
          // moved aside, only by this swap since prepare cleared older ones
          old.exists() -> target.deleteIfThere() && old.renameTo(target)
          else -> true
        }
      recovered = recovered && putBack
    }
    return recovered && journal.deleteIfThere()
  }

  private fun stageOne(target: File, bytes: ByteArray): File {
    val staged = File(target.path + STAGED_SUFFIX)
    staged.parentFile?.mkdirs()
    staged.writeBytes(bytes)
    return staged
  }

  /** An empty journal recovers nothing, the same as no journal. */
  private fun File.clear(): Boolean =
    try {
      writeText("")
      true
    } catch (_: IOException) {
      false
    }

  private val File.old: File
    get() = File(path + OLD_SUFFIX)

  private fun File.deleteIfThere(): Boolean = delete() || !exists()

  private fun File.moveTo(target: File) {
    if (!renameTo(target)) throw IOException("Could not move $name")
  }

  private val MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
  private const val HEADER_SIZE = 100
  private const val USER_VERSION_OFFSET = 60
  private const val STAGED_SUFFIX = ".restore"
  private const val OLD_SUFFIX = ".old"
  private const val SEPARATOR = '\t'
}
