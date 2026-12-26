/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

enum class DataUnit(val bitWidth: Int) {
  QWORD(64),
  WORD(16),
  BYTE(8);

  /** One above the biggest unsigned value. */
  val modulus: KBigInteger = KBigInteger.ONE.shl(bitWidth)

  /** First value that is negative when read as signed. */
  val half: KBigInteger = KBigInteger.ONE.shl(bitWidth - 1)
}

data class BaseNumber(val value: KBigInteger, private val dataUnit: DataUnit) {

  /**
   * Secondary constructor: parses a signed string in the given base, then constrains the result to
   * the specified data unit.
   */
  constructor(
    symbolic: String,
    base: Int,
    dataUnit: DataUnit,
  ) : this(KBigInteger(symbolic, base).toSigned(dataUnit), dataUnit)

  /**
   * Returns a string representation of the number in the requested radix. The output corresponds to
   * the **unsigned** bit pattern (no minus sign)
   */
  fun toString(radix: Int): String {
    val unsigned = if (value < KBigInteger.ZERO) value + dataUnit.modulus else value
    return unsigned.toString(radix).uppercase()
  }

  /** Two's complement negation within the fixed width (if any) */
  fun negate(): BaseNumber = BaseNumber(value.negate().toSigned(dataUnit), dataUnit)

  operator fun plus(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.plus(b) }

  operator fun times(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.multiply(b) }

  operator fun div(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.div(b) }

  fun or(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.or(b) }

  fun and(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.and(b) }

  fun not(): BaseNumber = BaseNumber(value.not().toSigned(dataUnit), dataUnit)

  fun nand(other: BaseNumber): BaseNumber = and(other).not()

  fun xor(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.xor(b) }

  fun nor(other: BaseNumber): BaseNumber = or(other).not()

  fun lsh(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.shl(b.toShiftCount()) }

  fun rsh(other: BaseNumber): BaseNumber = combine(other) { a, b -> a.shr(b.toShiftCount()) }

  fun rol(other: BaseNumber): BaseNumber =
    combine(other) { a, b ->
      val unsigned = a.mod(dataUnit.modulus)
      val shift = b.mod(KBigInteger(dataUnit.bitWidth.toString())).toInt()
      unsigned.shl(shift).or(unsigned.shr(dataUnit.bitWidth - shift))
    }

  // the width divides the modulus, so −n turns as far as n to the other side
  fun ror(other: BaseNumber): BaseNumber = rol(other.negate())

  fun mod(other: BaseNumber): BaseNumber {
    require(other.value != KBigInteger.ZERO) { "Modulo by zero" }
    return combine(other) { a, b -> a.remainder(b) }
  }

  private fun combine(
    other: BaseNumber,
    operation: (KBigInteger, KBigInteger) -> KBigInteger,
  ): BaseNumber {
    require(dataUnit == other.dataUnit) { "Different data units" }
    return BaseNumber(operation(value, other.value).toSigned(dataUnit), dataUnit)
  }

  /**
   * Counts are unsigned, a negative one is huge. The full width already moves every bit out, more
   * would build a number with billions of bits.
   */
  private fun KBigInteger.toShiftCount(): Int {
    val isWithinWidth = this >= KBigInteger.ZERO && this < KBigInteger(dataUnit.bitWidth.toString())
    return if (isWithinWidth) toInt() else dataUnit.bitWidth
  }
}

/** Fixed width: wrap to [0, 2^width) and reinterpret as signed */
private fun KBigInteger.toSigned(dataUnit: DataUnit): KBigInteger {
  val masked = this.mod(dataUnit.modulus)
  return if (masked >= dataUnit.half) masked - dataUnit.modulus else masked
}
