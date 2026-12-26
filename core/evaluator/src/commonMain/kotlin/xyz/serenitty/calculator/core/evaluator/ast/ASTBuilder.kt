/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.evaluator.ast

import xyz.serenitty.calculator.core.common.Token
import xyz.serenitty.calculator.core.evaluator.ExpressionException

/** Shunting yard for both calculators. [numberNode] makes the node of a typed number. */
internal class ASTBuilder(private val numberNode: (Token.Number) -> ASTNode) {
  private val operatorStack = mutableListOf<Token>()
  private val outputTree = mutableListOf<ASTNode>()

  /** @return null when there are no [tokens] */
  fun build(tokens: List<Token>): ASTNode? {
    for (token in tokens) {
      when (token) {
        is Token.Number -> outputTree.add(numberNode(token))
        is Token.Const -> outputTree.add(ConstantNode(token))
        is Token.Operator -> handleOperator(token)
        Token.RightBracket -> handleRightBracket()
        // left brackets and functions wait for their right bracket
        else -> operatorStack.add(token)
      }
    }
    while (operatorStack.isNotEmpty()) popOperatorToOutput()
    return outputTree.firstOrNull()
  }

  private fun handleOperator(next: Token.Operator) {
    while ((operatorStack.lastOrNull() as? Token.Operator)?.popsBefore(next) == true) {
      popOperatorToOutput()
    }
    operatorStack.add(next)
  }

  private fun handleRightBracket() {
    while (operatorStack.lastOrNull() != Token.LeftBracket) popOperatorToOutput()
    popFromOperatorStack()
    val content = popOperand()
    val function = operatorStack.lastOrNull() as? Token.MathFunc
    if (function == null) {
      outputTree.add(content)
    } else {
      popFromOperatorStack()
      outputTree.add(MathFunctionNode(function, content))
    }
  }

  private fun popOperatorToOutput() {
    // a function without brackets, like sin 5 + 3, has no clear parameter
    val token =
      popFromOperatorStack() as? Token.Operator ?: throw ExpressionException.BadExpression()
    val right = popOperand()
    val node =
      when {
        token.isUnary -> OperatorNode(token, right)
        // 1 - 2 = 1 + -2
        token == Token.Minus ->
          binaryNode(Token.Plus, popOperand(), OperatorNode(Token.UnaryMinus, right))
        else -> binaryNode(token, popOperand(), right)
      }
    outputTree.add(node)
  }

  /** 1 + 2 + 3 is one sum of three numbers and 1 × 2 × 3 one product, with any brackets. */
  private fun binaryNode(token: Token.Operator, left: ASTNode, right: ASTNode): ASTNode =
    OperatorNode(
      token,
      listOf(left, right).flatMap { child ->
        if (child is OperatorNode && child.isPartOf(token)) child.children else listOf(child)
      },
    )

  private fun OperatorNode.isPartOf(parent: Token.Operator): Boolean =
    token == parent &&
      when (parent) {
        // a percentage applies to its own sum only: 100 + (50 + 10%), 100 − 10% + 5%
        Token.Plus -> children.none { it.isPercent() }
        Token.Multiply -> true
        else -> false
      }

  private fun popFromOperatorStack(): Token = operatorStack.removeAt(operatorStack.lastIndex)

  private fun popOperand(): ASTNode =
    outputTree.removeLastOrNull() ?: throw ExpressionException.BadExpression()
}

/** Shunting yard: this operator leaves the stack before [next] when it binds tighter. */
private fun Token.Operator.popsBefore(next: Token.Operator): Boolean {
  // the minus of −√4 still waits for its number
  val nextIsPrefix = next.isUnary && next.isRightAssociative
  if (nextIsPrefix) return false
  return precedence > next.precedence || precedence == next.precedence && !next.isRightAssociative
}
