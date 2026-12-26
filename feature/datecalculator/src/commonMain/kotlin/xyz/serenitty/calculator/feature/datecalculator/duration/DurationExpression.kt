/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.datecalculator.duration

import kotlin.coroutines.cancellation.CancellationException
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.isLessThan
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.evaluator.math.calculateExpression

/** Seconds in one unit. Input and output use these fixed symbols in every language. */
private val secondsIn =
  linkedMapOf(
    "w" to KBigDecimal("604800"),
    "d" to KBigDecimal("86400"),
    "h" to KBigDecimal("3600"),
    "m" to KBigDecimal("60"),
    "s" to KBigDecimal.ONE,
    "ms" to KBigDecimal("0.001"),
  )

private const val NUMBER = """(?:\d+(?:\.\d+)?|\.\d+)"""
// "ms" goes first so it is not read as "m" followed by "s"
private const val UNIT = """(?:ms|w|d|h|m|s)(?![a-z])"""
private val termRegex = Regex("""($NUMBER)\s*($UNIT)""")
private val runRegex = Regex("""(?:$NUMBER\s*$UNIT\s*)+""")

// stands for a run of durations. Next to a number it is a missing unit or operator, as in "8h 30"
private const val RUN_MARK = "#"
private val bareNumberRegex = Regex("""$RUN_MARK\s*[\d.]|[\d.]\s*$RUN_MARK""")

/**
 * Turns durations into an expression in seconds. Neighboring terms add up, so "8h 14m ÷ 2" becomes
 * "(8×3600+14×60)÷2".
 *
 * @return null when the input has anything besides durations, numbers, operators and brackets.
 */
internal fun durationToSecondsExpression(input: String): String? {
  val normalized =
    input
      .lowercase()
      .replace(',', '.')
      .replace('*', Token.Multiply.symbol.single())
      .replace('/', Token.Divide.symbol.single())
      .replace('-', Token.Minus.symbol.single())
  // the evaluator would multiply them
  if (bareNumberRegex.containsMatchIn(runRegex.replace(normalized, RUN_MARK))) return null
  val expression =
    runRegex
      .replace(normalized) { run ->
        termRegex.findAll(run.value).joinToString("+", prefix = "(", postfix = ")") { term ->
          "${term.groupValues[1]}${Token.Multiply.symbol}${secondsIn.getValue(term.groupValues[2])}"
        }
      }
      .filterNot { it.isWhitespace() }
  // the evaluator skips unknown characters, so "1h : 30m" would multiply instead of failing
  return expression.takeIf { text -> text.all { it.isDigit() || it in allowedSymbols } }
}

private val allowedSymbols =
  listOf(
      Token.Dot,
      Token.LeftBracket,
      Token.RightBracket,
      Token.Plus,
      Token.Minus,
      Token.Multiply,
      Token.Divide,
      Token.Percent,
      Token.Power,
    )
    .map { it.symbol.single() }
    .toSet()

/**
 * Text for [totalSeconds] that reads back as the same value: days to milliseconds when that is
 * exact, plain seconds otherwise.
 */
internal fun durationInputText(totalSeconds: KBigDecimal): String =
  if (totalSeconds.trimZeros().scale() <= MS_SCALE) formatDuration(totalSeconds)
  else totalSeconds.trimZeros().toPlainString() + "s"

/** Total seconds of [input], null when it is empty or not a valid duration. */
internal suspend fun evaluateDuration(input: String): KBigDecimal? {
  val expression = durationToSecondsExpression(input)?.takeIf { it.isNotEmpty() } ?: return null
  return try {
    calculateExpression(expression)
  } catch (e: CancellationException) {
    // newer input took over, that is not a failed calculation
    throw e
  } catch (_: Exception) {
    null
  }
}

/** 864762 seconds become "10d 0h 12m 42s". Weeks are left out, days keep counting. */
internal fun formatDuration(totalSeconds: KBigDecimal): String {
  if (totalSeconds.isEqualTo(KBigDecimal.ZERO)) return "0s"
  // 10s ÷ 3 × 3 is 9.999…, rounding first makes it 10s instead of 9s 1000ms
  var rest = totalSeconds.abs().setScale(ROUNDED_SECONDS_SCALE, KRoundingMode.HALF_EVEN)
  val parts =
    secondsIn
      .filterKeys { it != "w" }
      .map { (unit, seconds) ->
        if (unit == "ms") {
          unit to rest.divide(seconds, MS_SCALE, KRoundingMode.HALF_EVEN).trimZeros()
        } else {
          val (whole, remainder) = rest.divideAndRemainder(seconds)
          rest = remainder
          unit to whole.trimZeros()
        }
      }
  val first = parts.indexOfFirst { !it.second.isEqualTo(KBigDecimal.ZERO) }
  val last = parts.indexOfLast { !it.second.isEqualTo(KBigDecimal.ZERO) }
  // smaller than what milliseconds can show
  if (first == -1) return "0s"
  val text =
    parts.subList(first, last + 1).joinToString(" ") { (unit, value) ->
      "${value.toPlainString()}$unit"
    }
  return if (totalSeconds.isLessThan(KBigDecimal.ZERO)) Token.Minus.symbol + text else text
}

private const val MS_SCALE = 3
// seconds that keep MS_SCALE decimals of a millisecond
private const val ROUNDED_SECONDS_SCALE = 6
