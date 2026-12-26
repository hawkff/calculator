/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupCryptoTest {
  @Test
  fun deriveKey_matchesJdkPbkdf2() {
    val jdk = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    // a key longer than one SHA-256 block is hashed first, salts of any length
    val longPassword = "a".repeat(100)
    val cases =
      listOf(
        Triple("password", 1, 16),
        Triple("password", 2, 16),
        Triple("pässwörd ключ", 1000, 7),
        Triple(longPassword, 4096, 33),
      )
    for ((password, iterations, saltSize) in cases) {
      val salt = ByteArray(saltSize) { (it * 31).toByte() }
      val expected =
        jdk.generateSecret(PBEKeySpec(password.toCharArray(), salt, iterations, 256)).encoded
      assertArrayEquals(
        "$iterations rounds",
        expected,
        BackupCrypto.deriveKey(password.toCharArray(), salt, iterations),
      )
    }
  }

  @Test
  fun roundTrip() {
    val plain = ByteArray(10_000) { it.toByte() }
    val salt = BackupCrypto.newSalt()
    val key = BackupCrypto.deriveKey(PASSWORD, salt, ITERATIONS)
    val file = BackupCrypto.encrypt(plain, key, salt, ITERATIONS)
    assertArrayEquals(plain, BackupCrypto.decrypt(file, PASSWORD))
    assertArrayEquals(plain, BackupCrypto.decrypt(file, key))
    assertEquals(ITERATIONS, BackupCrypto.readHeader(file).iterations)
  }

  @Test
  fun wrongPassword() {
    val file = encrypted()
    assertThrows(WrongPasswordException::class.java) {
      BackupCrypto.decrypt(file, "wrong password".toCharArray())
    }
  }

  @Test
  fun changedByteFailsAnywhere() {
    val file = encrypted()
    // the salt, the IV and the body are all covered by the tag
    for (index in listOf(10, 30, file.size - 1)) {
      val changed = file.copyOf().also { it[index] = (it[index] + 1).toByte() }
      assertThrows(WrongPasswordException::class.java) { BackupCrypto.decrypt(changed, PASSWORD) }
    }
  }

  @Test
  fun notABackup() {
    assertThrows(NotABackupException::class.java) { BackupCrypto.decrypt(ByteArray(100), PASSWORD) }
    assertThrows(NotABackupException::class.java) { BackupCrypto.decrypt(ByteArray(3), PASSWORD) }
  }

  private fun encrypted(): ByteArray {
    val salt = BackupCrypto.newSalt()
    return BackupCrypto.encrypt(
      "data".toByteArray(),
      BackupCrypto.deriveKey(PASSWORD, salt, ITERATIONS),
      salt,
      ITERATIONS,
    )
  }
}

private val PASSWORD = "correct horse battery".toCharArray()
private const val ITERATIONS = 1000
