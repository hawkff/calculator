/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.ast

import xyz.serenitty.calculator.core.common.BaseNumber
import xyz.serenitty.calculator.core.common.KBigDecimal
import xyz.serenitty.calculator.core.common.Token

internal sealed interface ASTNode

/** [token] is the number as typed. */
internal data class MathNumberNode(val token: Token.Number, val value: KBigDecimal) : ASTNode

internal data class ProgrammerNumberNode(val value: BaseNumber) : ASTNode

internal data class ConstantNode(val token: Token.Const) : ASTNode

internal data class MathFunctionNode(val token: Token.MathFunc, val parameter: ASTNode) : ASTNode

/** Sums and products have two or more [children], other operators as many as they have operands. */
internal data class OperatorNode(val token: Token.Operator, val children: List<ASTNode>) : ASTNode {
  constructor(token: Token.Operator, vararg children: ASTNode) : this(token, children.asList())
}

/** 10% or −(10%), the second one is also the right side of a subtraction. */
internal fun ASTNode.isPercent(): Boolean =
  this is OperatorNode &&
    (token == Token.Percent || token == Token.UnaryMinus && children.first().isPercentOperator())

private fun ASTNode.isPercentOperator() = this is OperatorNode && token == Token.Percent
