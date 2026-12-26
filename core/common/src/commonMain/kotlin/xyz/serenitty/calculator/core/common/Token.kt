/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.core.common

sealed interface Token {
  val symbol: String

  /** Separators that numbers are shown with, never part of an expression. */
  sealed class Formatter(override val symbol: String) : Token {
    companion object {
      fun from(symbol: String): Formatter =
        listOf(Space, Period, Comma, Apostrophe).firstOrNull { it.symbol == symbol }
          ?: error("Unexpected formatter symbol: $symbol")
    }
  }

  sealed class Digit(override val symbol: String) : Token {
    companion object {
      val all by lazy {
        listOf(Digit1, Digit2, Digit3, Digit4, Digit5, Digit6, Digit7, Digit8, Digit9, Digit0)
      }
      val allSymbols by lazy { all.map(Token::symbol) }
    }
  }

  sealed class Letter(override val symbol: String) : Token {
    companion object {
      val allSymbols by lazy {
        listOf(LetterA, LetterB, LetterC, LetterD, LetterE, LetterF).map(Token::symbol)
      }
    }
  }

  /** @property precedence High value for earlier processing */
  sealed class Operator(
    override val symbol: String,
    val precedence: Int,
    val isUnary: Boolean = false,
    val isRightAssociative: Boolean = false,
  ) : Token

  sealed class MathFunc(override val symbol: String) : Token {
    /**
     * This function with an opening bracket. Use it only for input from button clicks and in text
     * field transformation for correct cursor positions.
     */
    @Suppress("VariableNaming", "PropertyName") // reads like the tokens around it
    val WithBracket: Token = FunctionWithBracket(symbol + LeftBracket.symbol)

    companion object {
      val allMathSymbolsWithBracket by lazy {
        listOf(
            ArSin,
            ArCos,
            ArTan,
            Sin,
            Cos,
            Tan,
            Log,
            Exp,
            Ln,
            Sinh,
            Cosh,
            Tanh,
            ArSinh,
            ArCosh,
            ArTanh,
            Log2,
            Cbrt,
          )
          .map { it.WithBracket.symbol }
      }
    }
  }

  sealed class Const(override val symbol: String) : Token

  // no-break space, the value saved in the settings
  data object Space : Formatter("\u00A0")

  data object Period : Formatter(".")

  data object Comma : Formatter(",")

  data object Apostrophe : Formatter("'")

  data object Digit1 : Digit("1")

  data object Digit2 : Digit("2")

  data object Digit3 : Digit("3")

  data object Digit4 : Digit("4")

  data object Digit5 : Digit("5")

  data object Digit6 : Digit("6")

  data object Digit7 : Digit("7")

  data object Digit8 : Digit("8")

  data object Digit9 : Digit("9")

  data object Digit0 : Digit("0")

  data object Dot : Token {
    override val symbol = "."
  }

  /** Separates parts of h:m:s input, each part is 60 times smaller than the previous one */
  data object Colon : Token {
    override val symbol = ":"
  }

  data object LetterA : Letter("A")

  data object LetterB : Letter("B")

  data object LetterC : Letter("C")

  data object LetterD : Letter("D")

  data object LetterE : Letter("E")

  data object LetterF : Letter("F")

  data object Plus : Operator("+", precedence = 0)

  data object Minus : Operator("−", precedence = 0)

  // unary first
  data object UnaryMinus :
    Operator("−", precedence = Int.MAX_VALUE, isUnary = true, isRightAssociative = true)

  data object Multiply : Operator("×", precedence = 1)

  data object Divide : Operator("÷", precedence = 1)

  data object Power : Operator("^", precedence = 2, isRightAssociative = true)

  data object Modulo : Operator("#", precedence = 3)

  // above modulo: in 10#3! the factorial belongs to the 3
  data object Factorial : Operator("!", precedence = 4, isUnary = true)

  data object Percent : Operator("%", precedence = 4, isUnary = true)

  data object Sqrt : Operator("√", precedence = 4, isUnary = true, isRightAssociative = true)

  data object Sin : MathFunc("sin")

  data object Cos : MathFunc("cos")

  data object Tan : MathFunc("tan")

  data object ArSin : MathFunc("sin⁻¹")

  data object ArCos : MathFunc("cos⁻¹")

  data object ArTan : MathFunc("tan⁻¹")

  data object Ln : MathFunc("ln")

  data object Log : MathFunc("log")

  data object Exp : MathFunc("exp")

  data object Sinh : MathFunc("sinh")

  data object Cosh : MathFunc("cosh")

  data object Tanh : MathFunc("tanh")

  data object ArSinh : MathFunc("sinh⁻¹")

  data object ArCosh : MathFunc("cosh⁻¹")

  data object ArTanh : MathFunc("tanh⁻¹")

  data object Log2 : MathFunc("log₂")

  data object Cbrt : MathFunc("∛")

  data object Pi : Const("π")

  data object E : Const("e")

  data object EngineeringE : Token {
    override val symbol = "E"
  }

  data object Fraction : Token {
    override val symbol = "⁄"
  }

  // Programmer only
  data object Not :
    Operator("not", precedence = Int.MAX_VALUE, isUnary = true, isRightAssociative = true)

  data object Or : Operator("or", precedence = 2)

  data object And : Operator("and", precedence = 2)

  data object Nand : Operator("nand", precedence = 2)

  data object Nor : Operator("nor", precedence = 2)

  data object Xor : Operator("xor", precedence = 2)

  data object Lsh : Operator("lsh", precedence = 2)

  data object Rsh : Operator("rsh", precedence = 2)

  data object RoL : Operator("rol", precedence = 2)

  data object RoR : Operator("ror", precedence = 2)

  data object Mod : Operator("mod", precedence = 2)

  data class Number(override val symbol: String) : Token

  data object LeftBracket : Token {
    override val symbol = "("
  }

  data object RightBracket : Token {
    override val symbol = ")"
  }

  companion object {
    val parseableMathTokens: List<Token> by lazy {
      listOf(
          Plus,
          Minus,
          Multiply,
          Divide,
          Power,
          Factorial,
          Percent,
          Modulo,
          Sqrt,
          ArSin,
          ArCos,
          ArTan,
          Sin,
          Cos,
          Tan,
          Log,
          Exp,
          Ln,
          Sinh,
          Cosh,
          Tanh,
          ArSinh,
          ArCosh,
          ArTanh,
          Log2,
          Cbrt,
          Pi,
          E,
          EngineeringE,
          LeftBracket,
          RightBracket,
        )
        .sortedByDescending { it.symbol.length }
    }
    val parseableProgrammerTokens: List<Token> by lazy {
      listOf(
          Plus,
          Minus,
          Multiply,
          Divide,
          Or,
          And,
          Not,
          Nand,
          Nor,
          Xor,
          Lsh,
          Rsh,
          RoL,
          RoR,
          Mod,
          LeftBracket,
          RightBracket,
        )
        .sortedByDescending { it.symbol.length }
    }
    val digitsWithDotSymbols by lazy { (Digit.all + Dot).map(Token::symbol) }

    val sexyToUgly by lazy {
      mapOf(
        Minus.symbol to listOf("-", "–", "—"),
        Divide.symbol to listOf("/"),
        Multiply.symbol to listOf("*", "•"),
        ArSin.symbol to listOf("arsin"),
        ArCos.symbol to listOf("arcos"),
        ArTan.symbol to listOf("actan"),
      )
    }
  }
}

private data class FunctionWithBracket(override val symbol: String) : Token
