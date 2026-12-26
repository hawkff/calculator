/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Backup file: magic, salt, PBKDF2 iterations and IV, then the archive sealed with AES-256-GCM. The
 * whole header is authenticated, so a changed byte anywhere fails decryption.
 */
object BackupCrypto {
  const val ITERATIONS = 600_000

  fun newSalt(): ByteArray = ByteArray(SALT_SIZE).also(random::nextBytes)

  /** PBKDF2-HMAC-SHA256 of the UTF-8 [password], a 32 byte key. */
  fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
    require(password.isNotEmpty()) { "Empty password" }
    val encoded = Charsets.UTF_8.encode(CharBuffer.wrap(password))
    val passwordBytes = ByteArray(encoded.remaining()).also(encoded::get)
    encoded.array().fill(0)
    return try {
      Pbkdf2.sha256(passwordBytes, salt, iterations)
    } finally {
      passwordBytes.fill(0)
    }
  }

  fun encrypt(plain: ByteArray, key: ByteArray, salt: ByteArray, iterations: Int): ByteArray {
    val iv = ByteArray(IV_SIZE).also(random::nextBytes)
    val header =
      ByteBuffer.allocate(HEADER_SIZE).put(MAGIC).put(salt).putInt(iterations).put(iv).array()
    val cipher = Cipher.getInstance(AES)
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
    cipher.updateAAD(header)
    return header + cipher.doFinal(plain)
  }

  fun encrypt(plain: ByteArray, password: CharArray): ByteArray {
    val salt = newSalt()
    return encrypt(plain, deriveKey(password, salt, ITERATIONS), salt, ITERATIONS)
  }

  /** Salt and iterations of [file], to check whether a stored key fits it. */
  fun readHeader(file: ByteArray): Header {
    val buffer = ByteBuffer.wrap(file)
    val long = file.size >= HEADER_SIZE + TAG_BITS / Byte.SIZE_BITS
    if (!long || !ByteArray(MAGIC.size).also(buffer::get).contentEquals(MAGIC)) {
      throw NotABackupException()
    }
    val salt = ByteArray(SALT_SIZE).also(buffer::get)
    val iterations = buffer.getInt()
    if (iterations !in 1..MAX_ITERATIONS) throw NotABackupException()
    return Header(salt, iterations)
  }

  fun decrypt(file: ByteArray, password: CharArray): ByteArray {
    val header = readHeader(file)
    return decrypt(file, deriveKey(password, header.salt, header.iterations))
  }

  fun decrypt(file: ByteArray, key: ByteArray): ByteArray {
    readHeader(file)
    val iv = file.copyOfRange(HEADER_SIZE - IV_SIZE, HEADER_SIZE)
    val cipher = Cipher.getInstance(AES)
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, iv))
    cipher.updateAAD(file, 0, HEADER_SIZE)
    return try {
      cipher.doFinal(file, HEADER_SIZE, file.size - HEADER_SIZE)
    } catch (_: AEADBadTagException) {
      throw WrongPasswordException()
    }
  }

  class Header(val salt: ByteArray, val iterations: Int)

  private val random = SecureRandom()
  private val MAGIC = "CALCBKP".toByteArray(Charsets.US_ASCII) + 1.toByte()
  private const val SALT_SIZE = 16
  private const val IV_SIZE = 12
  private const val TAG_BITS = 128
  private const val MAX_ITERATIONS = 100_000_000
  private val HEADER_SIZE = MAGIC.size + SALT_SIZE + Int.SIZE_BYTES + IV_SIZE
  private const val AES = "AES/GCM/NoPadding"
}

/** Thrown for a wrong password and for a file changed after it was written. */
class WrongPasswordException : GeneralSecurityException()

class NotABackupException : GeneralSecurityException()
