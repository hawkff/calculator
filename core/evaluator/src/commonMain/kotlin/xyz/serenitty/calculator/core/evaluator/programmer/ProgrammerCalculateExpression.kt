/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.programmer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import xyz.serenitty.calculator.core.common.BaseNumber
import xyz.serenitty.calculator.core.common.DataUnit
import xyz.serenitty.calculator.core.common.KBigInteger
import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.ExpressionException
import xyz.serenitty.calculator.core.evaluator.ast.ASTBuilder
import xyz.serenitty.calculator.core.evaluator.ast.ASTNode
import xyz.serenitty.calculator.core.evaluator.ast.OperatorNode
import xyz.serenitty.calculator.core.evaluator.ast.ProgrammerNumberNode

suspend fun programmerCalculateExpression(input: String, base: Int, dataUnit: DataUnit): String =
  withContext(Dispatchers.Default) {
    val tree = buildProgrammerTree(input, base, dataUnit) ?: error("Failed to build a tree")
    evaluate(tree).toString(base)
  }

internal fun buildProgrammerTree(input: String, base: Int, dataUnit: DataUnit): ASTNode? =
  ASTBuilder { ProgrammerNumberNode(BaseNumber(it.symbol, base, dataUnit)) }
    .build(input.tokenizeProgrammer())

private fun evaluate(node: ASTNode): BaseNumber =
  when (node) {
    is ProgrammerNumberNode -> node.value
    is OperatorNode -> operate(node.token, node.children.map(::evaluate))
    else -> error("Not a programmer node: $node")
  }

private fun operate(token: Token.Operator, values: List<BaseNumber>): BaseNumber {
  val divides = token == Token.Divide || token == Token.Mod
  if (divides && values.last().value == KBigInteger.ZERO) throw ExpressionException.DivideByZero()
  return when (token) {
    Token.UnaryMinus -> values.first().negate()
    Token.Not -> values.first().not()
    else -> values.reduce(binaryOperations.getValue(token))
  }
}

private val binaryOperations: Map<Token.Operator, (BaseNumber, BaseNumber) -> BaseNumber> =
  mapOf(
    Token.Plus to BaseNumber::plus,
    Token.Multiply to BaseNumber::times,
    Token.Divide to BaseNumber::div,
    Token.Or to BaseNumber::or,
    Token.And to BaseNumber::and,
    Token.Nand to BaseNumber::nand,
    Token.Nor to BaseNumber::nor,
    Token.Xor to BaseNumber::xor,
    Token.Lsh to BaseNumber::lsh,
    Token.Rsh to BaseNumber::rsh,
    Token.RoL to BaseNumber::rol,
    Token.RoR to BaseNumber::ror,
    Token.Mod to BaseNumber::mod,
  )
