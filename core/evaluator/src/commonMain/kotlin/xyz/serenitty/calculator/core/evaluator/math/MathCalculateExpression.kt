/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KMathContext
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.ast.ASTBuilder
import xyz.serenitty.calculator.core.evaluator.ast.ASTNode
import xyz.serenitty.calculator.core.evaluator.ast.MathNumberNode
import xyz.serenitty.calculator.core.evaluator.ast.OperatorNode

/** [precision] is the number of digits of functions like sin, all other steps keep [MAX_SCALE]. */
suspend fun calculateExpression(
  input: String,
  radianMode: Boolean = true,
  precision: Int = FUNCTION_PRECISION,
): KBigDecimal =
  calculateExpressionAndExtractRepeatableOperation(input, radianMode, precision = precision).first

suspend fun calculateExpressionAndExtractRepeatableOperation(
  input: String,
  radianMode: Boolean = true,
  roundingMode: KRoundingMode = KRoundingMode.HALF_EVEN,
  extractRepeatable: Boolean = false,
  precision: Int = FUNCTION_PRECISION,
): Pair<KBigDecimal, Operation?> =
  withContext(Dispatchers.Default) {
    if (input.isEmpty()) return@withContext KBigDecimal.ZERO to null
    val tree = buildMathTree(input, roundingMode) ?: error("Failed to build a tree")
    val operation = if (extractRepeatable) extractRepeatableOperation(tree) else null
    MathEvaluator(KMathContext(precision, roundingMode), radianMode).evaluate(tree) to operation
  }

internal fun buildMathTree(
  input: String,
  roundingMode: KRoundingMode = KRoundingMode.HALF_EVEN,
): ASTNode? =
  ASTBuilder { MathNumberNode(it, it.symbol.toNumber().setScale(MAX_SCALE, roundingMode)) }
    .build(input.tokenizeMath())

/** The last step of [tree] when it is one operator between two typed numbers. */
internal fun extractRepeatableOperation(tree: ASTNode): Operation? {
  if (tree !is OperatorNode || tree.children.size != 2) return null
  val (value1, value2) = tree.children.map { typedNumber(it) }
  if (value1 == null || value2 == null) return null
  val minus = Token.UnaryMinus.symbol
  return when (tree.token) {
    Token.Multiply,
    Token.Divide -> Operation(tree.token, value2)
    Token.Plus ->
      if (value2.startsWith(minus)) Operation(Token.Minus, value2.removePrefix(minus))
      else Operation(Token.Plus, value2)
    else -> null
  }
}

private fun typedNumber(node: ASTNode): String? =
  when (node) {
    is MathNumberNode -> node.token.symbol
    is OperatorNode ->
      (node.children.first() as? MathNumberNode)
        ?.takeIf { node.token == Token.UnaryMinus }
        ?.let { Token.UnaryMinus.symbol + it.token.symbol }
    else -> null
  }

/** The operator and second number of a calculation, equal repeats them on its answer. */
data class Operation(private val token: Token.Operator, private val value2: String) {
  fun generateExpression(input: String): String = input + token.symbol + value2
}

private const val FUNCTION_PRECISION = 100
