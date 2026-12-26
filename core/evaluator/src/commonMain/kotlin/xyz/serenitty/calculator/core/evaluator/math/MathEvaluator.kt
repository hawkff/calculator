/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.math

import ch.obermuhlner.math.big.BigDecimalMath
import kotlin.math.abs
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.KMathContext
import xyz.serenitty.calculator.core.common.KRoundingMode
import xyz.serenitty.calculator.core.common.MAX_SCALE
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.common.isEqualTo
import xyz.serenitty.calculator.core.common.trimZeros
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.evaluator.ast.ASTNode
import xyz.serenitty.calculator.core.evaluator.ast.ConstantNode
import xyz.serenitty.calculator.core.evaluator.ast.MathFunctionNode
import xyz.serenitty.calculator.core.evaluator.ast.MathNumberNode
import xyz.serenitty.calculator.core.evaluator.ast.OperatorNode
import xyz.serenitty.calculator.core.evaluator.ast.ProgrammerNumberNode
import xyz.serenitty.calculator.core.evaluator.ast.isPercent

/** Functions like sin keep the digits of [mathContext], other steps keep [MAX_SCALE] decimals. */
internal class MathEvaluator(
  private val mathContext: KMathContext,
  private val radianMode: Boolean,
) {
  private val roundingMode = mathContext.roundingMode
  private val keptDigits = KBigDecimal(mathContext.precision)
  // all digits of the biggest result and as many decimals
  private val productPrecision = KMathContext(MAX_DIGITS + MAX_SCALE + 1, roundingMode)

  fun evaluate(node: ASTNode): KBigDecimal =
    when (node) {
      is MathNumberNode -> node.value
      is ConstantNode ->
        when (node.token) {
          Token.Pi -> BigDecimalMath.pi(mathContext)
          Token.E -> BigDecimalMath.e(mathContext)
        }
      is MathFunctionNode -> function(node.token, evaluate(node.parameter))
      is OperatorNode -> operate(node)
      is ProgrammerNumberNode -> error("Not a math node: $node")
    }

  private fun operate(node: OperatorNode): KBigDecimal {
    val values = node.children.map { evaluate(it) }
    val first = values.first()
    val last = values.last()
    return when (node.token) {
      Token.Plus -> sum(node.children, values)
      Token.Multiply -> multiply(values)
      Token.Divide -> divide(node, first, last)
      Token.Modulo -> first.remainder(last.asDivisor())
      Token.Power -> power(first, last)
      Token.Sqrt -> BigDecimalMath.sqrt(first, mathContext)
      Token.Factorial -> first.factorial(mathContext)
      Token.Percent -> first.divide(hundred, MAX_SCALE, roundingMode)
      Token.UnaryMinus -> first.negate()
      else -> error("Not a math operator: ${node.token}")
    }
  }

  /** Percentages apply to the sum before them: 1 + 2 + 3% + 4 and 1 + 2 − 3% + 4. */
  private fun sum(nodes: List<ASTNode>, values: List<KBigDecimal>): KBigDecimal {
    var sum = KBigDecimal.ZERO
    values.forEachIndexed { index, value ->
      // with nothing before it 10% is 0.1
      sum += if (index > 0 && nodes[index].isPercent()) value * sum else value
    }
    return sum
  }

  // decimals of the factors add up: 300 numbers with 1000 decimals each took minutes to trim
  private fun multiply(values: List<KBigDecimal>): KBigDecimal =
    values.fold(KBigDecimal.ONE) { product, value ->
      (product * value.trimZeros()).round(productPrecision)
    }

  private fun divide(node: OperatorNode, left: KBigDecimal, right: KBigDecimal): KBigDecimal {
    val result = left.divide(right.asDivisor(), MAX_SCALE, roundingMode)
    if (!node.children.all { it.isLogarithm() }) return result
    // ln(8)÷ln(2) is 3, without the rounding noise of both logarithms
    val rounded = result.withoutNoise(mathContext)
    return if (rounded.precision() <= mathContext.precision / SHORT_RATIO) rounded else result
  }

  private fun KBigDecimal.asDivisor(): KBigDecimal =
    if (isEqualTo(KBigDecimal.ZERO)) throw ExpressionException.DivideByZero() else this

  /** 9^9^9 or 1E999999999 would fill the memory, so the size of the answer is checked first. */
  private fun power(base: KBigDecimal, exponent: KBigDecimal): KBigDecimal {
    if (base.isEqualTo(KBigDecimal.ZERO)) return powerOfZero(exponent)
    val whole = exponent.isWhole()
    val degree = if (whole) null else rootDegree(exponent)
    if (base < KBigDecimal.ZERO && !whole) checkOddRoot(degree)
    val digits = exponent * BigDecimalMath.log10(base.abs(), mathContext)
    return when {
      digits > maxDigits -> throw ExpressionException.TooBig()
      digits < minDigits -> KBigDecimal.ZERO
      // rounding would lose the last digits: (2^400)#10 is 6
      whole && base.isWhole() && digits > keptDigits -> base.trimZeros().pow(exponent.toInt())
      degree != null -> signedRoot(base, degree)
      else -> BigDecimalMath.pow(base, exponent, mathContext)
    }
  }

  /** A negative number has odd roots, (−8)^(1÷3) is −2, but no other power with a fraction. */
  private fun checkOddRoot(degree: Int?) {
    if (degree == null || degree % 2 == 0) throw ExpressionException.Undefined()
  }

  private fun signedRoot(base: KBigDecimal, degree: Int): KBigDecimal {
    val root = base.root(abs(degree), mathContext)
    return if (degree > 0) root else KBigDecimal.ONE.divide(root, MAX_SCALE, roundingMode)
  }

  /** n when [exponent] is 1÷n with a whole n, as ʸ√x types it. */
  private fun rootDegree(exponent: KBigDecimal): Int? {
    if (exponent.abs() < smallestRoot) return null
    val degree = KBigDecimal.ONE.divide(exponent, mathContext).setScale(0, KRoundingMode.HALF_EVEN)
    if (degree.abs() <= KBigDecimal.ONE) return null
    val reciprocal = KBigDecimal.ONE.divide(degree, MAX_SCALE, roundingMode)
    return if (reciprocal.isEqualTo(exponent)) degree.toInt() else null
  }

  private fun powerOfZero(exponent: KBigDecimal): KBigDecimal =
    when {
      // 0^0 has no agreed value
      exponent.isEqualTo(KBigDecimal.ZERO) -> throw ExpressionException.BadExpression()
      exponent < KBigDecimal.ZERO -> throw ExpressionException.DivideByZero()
      else -> KBigDecimal.ZERO
    }

  // hyperbolic functions take plain numbers, angle units don't apply
  private fun function(function: Token.MathFunc, value: KBigDecimal): KBigDecimal =
    when (function) {
      Token.Sinh -> BigDecimalMath.sinh(value.asHyperbolicArgument(), mathContext)
      Token.Cosh -> BigDecimalMath.cosh(value.asHyperbolicArgument(), mathContext)
      Token.Tanh -> value.tanh(mathContext)
      Token.ArSinh -> BigDecimalMath.asinh(value, mathContext)
      Token.ArCosh -> BigDecimalMath.acosh(value, mathContext)
      Token.ArTanh -> BigDecimalMath.atanh(value, mathContext)
      Token.Exp -> value.exp(mathContext)
      Token.Ln -> BigDecimalMath.log(value, mathContext)
      Token.Log -> BigDecimalMath.log10(value, mathContext)
      Token.Log2 -> BigDecimalMath.log2(value, mathContext)
      Token.Cbrt -> value.root(degree = 3, mathContext)
      // rescale to avoid precision loss when evaluating special cases in trigonometry
      else ->
        trigonometric(function, value).setScale(mathContext.precision, KRoundingMode.HALF_EVEN)
    }

  private fun trigonometric(function: Token.MathFunc, value: KBigDecimal): KBigDecimal =
    when (function) {
      Token.Sin -> BigDecimalMath.sin(value.toRadians(), mathContext)
      Token.Cos -> BigDecimalMath.cos(value.toRadians(), mathContext)
      Token.Tan -> {
        // tan(90°) and tan(270°) have no value, π÷2 in radians is never exact
        if (!radianMode && value.abs().remainder(halfTurn).isEqualTo(rightAngle)) {
          throw ExpressionException.Undefined()
        }
        BigDecimalMath.tan(value.toRadians(), mathContext)
      }
      Token.ArSin -> BigDecimalMath.asin(value, mathContext).fromRadians()
      Token.ArCos -> BigDecimalMath.acos(value, mathContext).fromRadians()
      Token.ArTan -> BigDecimalMath.atan(value, mathContext).fromRadians()
      else -> error("Not a trigonometric function: $function")
    }

  private fun KBigDecimal.toRadians(): KBigDecimal =
    if (radianMode) this else BigDecimalMath.toRadians(this, mathContext)

  private fun KBigDecimal.fromRadians(): KBigDecimal =
    if (radianMode) this else BigDecimalMath.toDegrees(this, mathContext)
}

/** ln(8) or −ln(8). */
private fun ASTNode.isLogarithm(): Boolean =
  when (this) {
    is MathFunctionNode -> token in logarithms
    is OperatorNode -> token == Token.UnaryMinus && children.first().isLogarithm()
    else -> false
  }

private const val SHORT_RATIO = 5
private val logarithms = setOf(Token.Ln, Token.Log, Token.Log2)
private val hundred = KBigDecimal("100")
private val halfTurn = KBigDecimal("180")
private val rightAngle = KBigDecimal("90")
private val maxDigits = KBigDecimal(MAX_DIGITS)
private val minDigits = KBigDecimal(MIN_DIGITS)
// higher degrees gain nothing from an exact root and take longer
private val smallestRoot = KBigDecimal("0.001")
