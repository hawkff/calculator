/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.math.calculateExpression

/**
 * Evaluates every line of [text] from top to bottom. "name = expression" stores a variable for the
 * lines below it, a line ending with "=" shows its value, and "y = …" or "f(x) = …" with a free x
 * is drawn as a graph. Other lines are plain text. [grouping] separates thousands and is skipped.
 *
 * @return one entry per line, null where nothing is shown
 */
internal suspend fun evaluateNote(
  text: String,
  radianMode: Boolean,
  fractional: Char = '.',
  grouping: Char = ' ',
): List<LineResult?> {
  val variables = mutableMapOf<String, KBigDecimal>()
  val separator = groupingRegex(grouping)
  // like the screen counts lines, pasted text can have \r\n
  return text.split('\n').map { line ->
    val parsed = parseLine(line.replace(separator, ""))
    val graphHeader = (parsed.name == "y" || parsed.function) && !parsed.showValue
    val graph = if (graphHeader) graphExpression(parsed.right, variables, fractional) else null
    val name = parsed.name
    when {
      graph != null -> LineResult.Graph(line.trim(), graph)
      name != null && !parsed.function && name !in reserved -> {
        val value = evaluate(parsed.right, variables, radianMode, fractional)
        if (value != null) variables[name] = value
        if (parsed.showValue && value != null) LineResult.Value(line, value) else null
      }
      parsed.showValue ->
        evaluate(parsed.body, variables, radianMode, fractional)?.let { LineResult.Value(line, it) }
      else -> null
    }
  }
}

/** A line split into its parts: "name = right", or "f(x) = right" with [function] set. */
private class ParsedLine(
  val showValue: Boolean,
  val body: String,
  val name: String?,
  val function: Boolean,
  val right: String,
)

private fun parseLine(line: String): ParsedLine {
  val trimmed = line.trim()
  val body = trimmed.removeSuffix("=").trim()
  val match = assignmentRegex.matchEntire(body)
  return ParsedLine(
    showValue = trimmed.endsWith("=") && trimmed.length > 1,
    body = body,
    name = match?.groups?.get(NAME)?.value,
    function = match?.groups?.get(ARGUMENT) != null,
    right = match?.groups?.get(RIGHT)?.value.orEmpty(),
  )
}

/** y = 2x + 1 is a graph while x has no value; y = 5 is a plain variable. */
private fun graphExpression(
  right: String,
  variables: Map<String, KBigDecimal>,
  fractional: Char,
): String? =
  if (VARIABLE_NAME in variables) null
  else
    normalizeNoteExpression(right, variables, fractional, free = VARIABLE_NAME)?.takeIf {
      VARIABLE in it
    }

/**
 * Matches [grouping] before full groups, two digits in Indian ones: with "." as grouping 1.500 is
 * 1500 and 1.5 stays. A space never matches: "r1 200" is a product, and in numbers it is skipped
 * later.
 */
private fun groupingRegex(grouping: Char): Regex {
  val separator = Regex.escape(grouping.toString())
  return Regex("""(?<=\d)(?! )$separator(?=(\d{2,3}$separator)*\d{3}(?!\d))""")
}

/** f(x) for one x of a graph line, null where it is undefined. */
internal suspend fun evaluateGraph(expression: String, x: Double, radianMode: Boolean): Double? =
  try {
    val number = KBigDecimal.valueOf(x).toPlainString().replace("-", Token.Minus.symbol)
    // a double holds 17 digits, more of them only slow the drawing down
    calculateExpression(
        expression.replace(VARIABLE.toString(), "(" + number + ")"),
        radianMode,
        precision = 30,
      )
      .toDouble()
      .takeIf { it.isFinite() }
  } catch (_: Exception) {
    null
  }

private suspend fun evaluate(
  expression: String,
  variables: Map<String, KBigDecimal>,
  radianMode: Boolean,
  fractional: Char,
): KBigDecimal? {
  val normalized = normalizeNoteExpression(expression, variables, fractional) ?: return null
  return try {
    calculateExpression(normalized, radianMode)
  } catch (_: Exception) {
    null
  }
}

/**
 * Turns typed text into evaluator input: ASCII operators become their symbols, words become
 * functions, constants or variable values. [free] stays as [VARIABLE].
 *
 * @return null when the text has words or symbols the evaluator doesn't know
 */
internal fun normalizeNoteExpression(
  expression: String,
  variables: Map<String, KBigDecimal>,
  fractional: Char,
  free: String? = null,
): String? {
  val result = StringBuilder()
  var index = 0
  while (index < expression.length) {
    val (piece, length) = nextPiece(expression, index, variables, fractional, free) ?: return null
    result.append(piece)
    index += length
  }
  return result.toString()
}

/** What the text at [index] turns into and how many characters it takes, null when unknown. */
private fun nextPiece(
  expression: String,
  index: Int,
  variables: Map<String, KBigDecimal>,
  fractional: Char,
  free: String?,
): Pair<String, Int>? {
  val char = expression[index]
  // 2E5, 2E+5 and 2E-5 are numbers, not 2 followed by a word
  if (isExponent(expression, index)) return Token.EngineeringE.symbol to 1
  val word = wordRegex.matchAt(expression, index)?.value
  return when {
    word != null -> wordReplacement(word, variables, free)?.let { it to word.length }
    char.isWhitespace() -> "" to 1
    char == fractional -> Token.Dot.symbol to 1
    char in operators -> operators.getValue(char) to 1
    char.isDigit() || char in kept -> char.toString() to 1
    else -> null
  }
}

private fun isExponent(expression: String, index: Int): Boolean {
  if (expression[index] != 'E' || expression.getOrNull(index - 1)?.isDigit() != true) return false
  val next = expression.getOrNull(index + 1)
  val signed = next == '+' || next == '-'
  return expression.getOrNull(if (signed) index + 2 else index + 1)?.isDigit() == true
}

private fun wordReplacement(word: String, variables: Map<String, KBigDecimal>, free: String?) =
  when (word) {
    free -> VARIABLE.toString()
    in variables ->
      "(" + variables.getValue(word).toPlainString().replace("-", Token.Minus.symbol) + ")"
    in functions -> functions.getValue(word)
    in constants -> constants.getValue(word)
    else -> null
  }

/** Placeholder for x in graph expressions, outside anything a note can contain. */
internal const val VARIABLE = '\uE000'
private const val VARIABLE_NAME = "x"

private val assignmentRegex =
  Regex("""(?<name>[A-Za-z_][A-Za-z0-9_]*)\s*(?<argument>\(\s*x\s*\))?\s*=\s*(?<right>.+)""")
private const val NAME = "name"
private const val ARGUMENT = "argument"
private const val RIGHT = "right"
private val wordRegex = Regex("""[A-Za-z_][A-Za-z0-9_]*""")

private val functions =
  mapOf(
    "sin" to Token.Sin.symbol,
    "cos" to Token.Cos.symbol,
    "tan" to Token.Tan.symbol,
    "asin" to Token.ArSin.symbol,
    "acos" to Token.ArCos.symbol,
    "atan" to Token.ArTan.symbol,
    "sinh" to Token.Sinh.symbol,
    "cosh" to Token.Cosh.symbol,
    "tanh" to Token.Tanh.symbol,
    "asinh" to Token.ArSinh.symbol,
    "acosh" to Token.ArCosh.symbol,
    "atanh" to Token.ArTanh.symbol,
    "ln" to Token.Ln.symbol,
    "log" to Token.Log.symbol,
    "log2" to Token.Log2.symbol,
    "exp" to Token.Exp.symbol,
    "sqrt" to Token.Sqrt.symbol,
    "cbrt" to Token.Cbrt.symbol,
  )

private val constants = mapOf("pi" to Token.Pi.symbol, "e" to Token.E.symbol)

private val reserved = functions.keys + constants.keys

private val operators =
  mapOf(
    '*' to Token.Multiply.symbol,
    '/' to Token.Divide.symbol,
    '-' to Token.Minus.symbol,
    '²' to Token.Power.symbol + Token.Digit2.symbol,
    '³' to Token.Power.symbol + Token.Digit3.symbol,
  )

private val kept =
  listOf(
      Token.Plus,
      Token.Minus,
      Token.Multiply,
      Token.Divide,
      Token.Power,
      Token.Percent,
      Token.Factorial,
      Token.LeftBracket,
      Token.RightBracket,
      Token.Sqrt,
      Token.Cbrt,
      Token.Pi,
      Token.Dot,
    )
    .map { it.symbol.single() }
    .toSet()
