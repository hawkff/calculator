/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.backup

import java.nio.ByteBuffer
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * PBKDF2-HMAC-SHA256 with a 32 byte key. After the first round every HMAC input is one 32 byte
 * block, so a round is two SHA-256 compressions from precomputed key states. That skips the per
 * call cost of Mac, which is most of the time on a phone.
 */
// SHA-256 sizes, rotations and constants from FIPS 180-4
@Suppress("MagicNumber")
internal object Pbkdf2 {
  fun sha256(password: ByteArray, salt: ByteArray, iterations: Int): ByteArray {
    require(iterations >= 1) { "Need at least one iteration" }
    val key =
      if (password.size > BLOCK_BYTES) MessageDigest.getInstance("SHA-256").digest(password)
      else password
    val padded = key.copyOf(BLOCK_BYTES)
    val innerState = IntArray(8)
    val outerState = IntArray(8)
    compress(
      IV,
      words(ByteArray(BLOCK_BYTES) { (padded[it].toInt() xor 0x36).toByte() }),
      innerState,
    )
    compress(
      IV,
      words(ByteArray(BLOCK_BYTES) { (padded[it].toInt() xor 0x5c).toByte() }),
      outerState,
    )
    padded.fill(0)

    // first round hashes salt and block index, its length varies: use Mac once
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(key, "HmacSHA256"))
    mac.update(salt)
    mac.update(ByteBuffer.allocate(Int.SIZE_BYTES).putInt(1).array())
    val u = words(mac.doFinal())
    val result = u.copyOf()

    // one block: 32 bytes of digest, the 0x80 end marker, and the bit length of key block + digest
    val block = IntArray(16)
    block[8] = 0x80000000.toInt()
    block[15] = (BLOCK_BYTES + DIGEST_BYTES) * 8
    val inner = IntArray(8)
    val schedule = IntArray(64)
    repeat(iterations - 1) {
      u.copyInto(block)
      compress(innerState, block, inner, schedule)
      inner.copyInto(block)
      compress(outerState, block, u, schedule)
      for (index in result.indices) result[index] = result[index] xor u[index]
    }
    return ByteBuffer.allocate(DIGEST_BYTES).apply { result.forEach(::putInt) }.array()
  }

  private fun words(bytes: ByteArray): IntArray {
    val buffer = ByteBuffer.wrap(bytes)
    return IntArray(bytes.size / Int.SIZE_BYTES) { buffer.getInt() }
  }

  private fun compress(
    state: IntArray,
    block: IntArray,
    out: IntArray,
    w: IntArray = IntArray(64),
  ) {
    block.copyInto(w, endIndex = 16)
    for (i in 16 until 64) {
      val s0 = w[i - 15].rotateRight(7) xor w[i - 15].rotateRight(18) xor (w[i - 15] ushr 3)
      val s1 = w[i - 2].rotateRight(17) xor w[i - 2].rotateRight(19) xor (w[i - 2] ushr 10)
      w[i] = w[i - 16] + s0 + w[i - 7] + s1
    }
    var a = state[0]
    var b = state[1]
    var c = state[2]
    var d = state[3]
    var e = state[4]
    var f = state[5]
    var g = state[6]
    var h = state[7]
    for (i in 0 until 64) {
      val s1 = e.rotateRight(6) xor e.rotateRight(11) xor e.rotateRight(25)
      val ch = (e and f) xor (e.inv() and g)
      val t1 = h + s1 + ch + K[i] + w[i]
      val s0 = a.rotateRight(2) xor a.rotateRight(13) xor a.rotateRight(22)
      val maj = (a and b) xor (a and c) xor (b and c)
      h = g
      g = f
      f = e
      e = d + t1
      d = c
      c = b
      b = a
      a = t1 + s0 + maj
    }
    out[0] = state[0] + a
    out[1] = state[1] + b
    out[2] = state[2] + c
    out[3] = state[3] + d
    out[4] = state[4] + e
    out[5] = state[5] + f
    out[6] = state[6] + g
    out[7] = state[7] + h
  }

  private const val BLOCK_BYTES = 64
  private const val DIGEST_BYTES = 32

  private val IV = hex("6a09e667 bb67ae85 3c6ef372 a54ff53a 510e527f 9b05688c 1f83d9ab 5be0cd19")

  private val K =
    hex(
      "428a2f98 71374491 b5c0fbcf e9b5dba5 3956c25b 59f111f1 923f82a4 ab1c5ed5 " +
        "d807aa98 12835b01 243185be 550c7dc3 72be5d74 80deb1fe 9bdc06a7 c19bf174 " +
        "e49b69c1 efbe4786 0fc19dc6 240ca1cc 2de92c6f 4a7484aa 5cb0a9dc 76f988da " +
        "983e5152 a831c66d b00327c8 bf597fc7 c6e00bf3 d5a79147 06ca6351 14292967 " +
        "27b70a85 2e1b2138 4d2c6dfc 53380d13 650a7354 766a0abb 81c2c92e 92722c85 " +
        "a2bfe8a1 a81a664b c24b8b70 c76c51a3 d192e819 d6990624 f40e3585 106aa070 " +
        "19a4c116 1e376c08 2748774c 34b0bcb5 391c0cb3 4ed8aa4a 5b9cca4f 682e6ff3 " +
        "748f82ee 78a5636f 84c87814 8cc70208 90befffa a4506ceb bef9a3f7 c67178f2"
    )

  private fun hex(values: String): IntArray =
    values.split(' ').map { it.toLong(16).toInt() }.toIntArray()
}
