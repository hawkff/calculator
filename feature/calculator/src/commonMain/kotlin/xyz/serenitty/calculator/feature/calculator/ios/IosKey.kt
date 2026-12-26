/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.calculator.ios

import xyz.serenitty.calculator.core.common.Token

/** Keys of the iOS keypad. [label] is what the key shows, the same in every language. */
internal enum class IosKey(val label: String, val kind: Kind) {
  ALL_CLEAR("AC", Kind.FUNCTION),
  CLEAR("C", Kind.FUNCTION),
  DELETE("⌫", Kind.FUNCTION),
  SIGN("+/−", Kind.DIGIT),
  PERCENT("%", Kind.FUNCTION),
  DIVIDE(Token.Divide.symbol, Kind.OPERATOR),
  MULTIPLY(Token.Multiply.symbol, Kind.OPERATOR),
  MINUS(Token.Minus.symbol, Kind.OPERATOR),
  PLUS(Token.Plus.symbol, Kind.OPERATOR),
  EQUAL("=", Kind.OPERATOR),
  DOT(".", Kind.DIGIT),
  DIGIT_0("0", Kind.DIGIT),
  DIGIT_1("1", Kind.DIGIT),
  DIGIT_2("2", Kind.DIGIT),
  DIGIT_3("3", Kind.DIGIT),
  DIGIT_4("4", Kind.DIGIT),
  DIGIT_5("5", Kind.DIGIT),
  DIGIT_6("6", Kind.DIGIT),
  DIGIT_7("7", Kind.DIGIT),
  DIGIT_8("8", Kind.DIGIT),
  DIGIT_9("9", Kind.DIGIT),
  LEFT_BRACKET("(", Kind.SCIENTIFIC),
  RIGHT_BRACKET(")", Kind.SCIENTIFIC),
  MEMORY_CLEAR("mc", Kind.SCIENTIFIC),
  MEMORY_ADD("m+", Kind.SCIENTIFIC),
  MEMORY_SUBTRACT("m−", Kind.SCIENTIFIC),
  MEMORY_RECALL("mr", Kind.SCIENTIFIC),
  SECOND("2nd", Kind.SCIENTIFIC),
  SQUARE("x²", Kind.SCIENTIFIC),
  CUBE("x³", Kind.SCIENTIFIC),
  POWER("xʸ", Kind.SCIENTIFIC),
  EXP("eˣ", Kind.SCIENTIFIC),
  REVERSE_POWER("yˣ", Kind.SCIENTIFIC),
  POWER_10("10ˣ", Kind.SCIENTIFIC),
  POWER_2("2ˣ", Kind.SCIENTIFIC),
  RECIPROCAL("¹/x", Kind.SCIENTIFIC),
  SQRT("²√x", Kind.SCIENTIFIC),
  CBRT("³√x", Kind.SCIENTIFIC),
  ROOT_Y("ʸ√x", Kind.SCIENTIFIC),
  LN("ln", Kind.SCIENTIFIC),
  LOG_Y("logᵧ", Kind.SCIENTIFIC),
  LOG_10("log₁₀", Kind.SCIENTIFIC),
  LOG_2("log₂", Kind.SCIENTIFIC),
  FACTORIAL("x!", Kind.SCIENTIFIC),
  SIN("sin", Kind.SCIENTIFIC),
  COS("cos", Kind.SCIENTIFIC),
  TAN("tan", Kind.SCIENTIFIC),
  ARSIN("sin⁻¹", Kind.SCIENTIFIC),
  ARCOS("cos⁻¹", Kind.SCIENTIFIC),
  ARTAN("tan⁻¹", Kind.SCIENTIFIC),
  EULER("e", Kind.SCIENTIFIC),
  EE("EE", Kind.SCIENTIFIC),
  ANGLE("Rad", Kind.SCIENTIFIC),
  SINH("sinh", Kind.SCIENTIFIC),
  COSH("cosh", Kind.SCIENTIFIC),
  TANH("tanh", Kind.SCIENTIFIC),
  ARSINH("sinh⁻¹", Kind.SCIENTIFIC),
  ARCOSH("cosh⁻¹", Kind.SCIENTIFIC),
  ARTANH("tanh⁻¹", Kind.SCIENTIFIC),
  PI("π", Kind.SCIENTIFIC),
  RAND("Rand", Kind.SCIENTIFIC);

  enum class Kind {
    DIGIT,
    FUNCTION,
    OPERATOR,
    SCIENTIFIC,
  }

  /** The key 2nd turns this one into. */
  val second: IosKey
    get() =
      when (this) {
        EXP -> REVERSE_POWER
        POWER_10 -> POWER_2
        LN -> LOG_Y
        LOG_10 -> LOG_2
        SIN -> ARSIN
        COS -> ARCOS
        TAN -> ARTAN
        SINH -> ARSINH
        COSH -> ARCOSH
        TANH -> ARTANH
        else -> this
      }

  companion object {
    val basicRows =
      listOf(
        listOf(DELETE, CLEAR, PERCENT, DIVIDE),
        listOf(DIGIT_7, DIGIT_8, DIGIT_9, MULTIPLY),
        listOf(DIGIT_4, DIGIT_5, DIGIT_6, MINUS),
        listOf(DIGIT_1, DIGIT_2, DIGIT_3, PLUS),
        listOf(SIGN, DIGIT_0, DOT, EQUAL),
      )

    val scientificRows =
      listOf(
        listOf(
          LEFT_BRACKET,
          RIGHT_BRACKET,
          MEMORY_CLEAR,
          MEMORY_ADD,
          MEMORY_SUBTRACT,
          MEMORY_RECALL,
        ),
        listOf(SECOND, SQUARE, CUBE, POWER, EXP, POWER_10),
        listOf(RECIPROCAL, SQRT, CBRT, ROOT_Y, LN, LOG_10),
        listOf(FACTORIAL, SIN, COS, TAN, EULER, EE),
        listOf(RAND, SINH, COSH, TANH, PI, ANGLE),
      )
  }
}

/** What a key types at the cursor, null for keys that do more. */
internal val IosKey.typed: String?
  get() =
    when (this) {
      in IosKey.DIGIT_0..IosKey.DIGIT_9,
      IosKey.DOT,
      IosKey.PLUS,
      IosKey.MINUS,
      IosKey.MULTIPLY,
      IosKey.DIVIDE,
      IosKey.PERCENT,
      IosKey.LEFT_BRACKET,
      IosKey.RIGHT_BRACKET,
      IosKey.EULER,
      IosKey.PI -> label
      IosKey.FACTORIAL -> Token.Factorial.symbol
      IosKey.EE -> Token.EngineeringE.symbol
      else -> null
    }

/** What a power key puts after the operand before the cursor, null for other keys. */
internal val IosKey.power: String?
  get() =
    when (this) {
      IosKey.SQUARE -> Token.Power.symbol + Token.Digit2.symbol
      IosKey.CUBE -> Token.Power.symbol + Token.Digit3.symbol
      IosKey.POWER -> Token.Power.symbol
      // x ʸ√x y is x to the power of 1÷y, closeOperand adds the closing bracket
      IosKey.ROOT_Y ->
        Token.Power.symbol + Token.LeftBracket.symbol + Token.Digit1.symbol + Token.Divide.symbol
      else -> null
    }

/**
 * Prefix and suffix a function key puts around the operand before the cursor, as iOS applies them
 * to the number on screen. Null for keys that are not functions.
 */
internal val IosKey.wrapping: Pair<String, String>?
  get() {
    val power = Token.Power.symbol + Token.LeftBracket.symbol
    val prefix =
      when (this) {
        IosKey.EXP -> Token.E.symbol + power
        IosKey.POWER_10 -> Token.Digit1.symbol + Token.Digit0.symbol + power
        IosKey.POWER_2 -> Token.Digit2.symbol + power
        // (1÷x) keeps the reciprocal whole: 2÷4 then ¹/x is 2÷(1÷4)
        IosKey.RECIPROCAL -> Token.LeftBracket.symbol + Token.Digit1.symbol + Token.Divide.symbol
        IosKey.SQRT -> Token.Sqrt.symbol + Token.LeftBracket.symbol
        IosKey.CBRT -> Token.Cbrt.WithBracket.symbol
        IosKey.LN -> Token.Ln.WithBracket.symbol
        IosKey.LOG_10 -> Token.Log.WithBracket.symbol
        IosKey.LOG_2 -> Token.Log2.WithBracket.symbol
        IosKey.SIN -> Token.Sin.WithBracket.symbol
        IosKey.COS -> Token.Cos.WithBracket.symbol
        IosKey.TAN -> Token.Tan.WithBracket.symbol
        IosKey.ARSIN -> Token.ArSin.WithBracket.symbol
        IosKey.ARCOS -> Token.ArCos.WithBracket.symbol
        IosKey.ARTAN -> Token.ArTan.WithBracket.symbol
        IosKey.SINH -> Token.Sinh.WithBracket.symbol
        IosKey.COSH -> Token.Cosh.WithBracket.symbol
        IosKey.TANH -> Token.Tanh.WithBracket.symbol
        IosKey.ARSINH -> Token.ArSinh.WithBracket.symbol
        IosKey.ARCOSH -> Token.ArCosh.WithBracket.symbol
        IosKey.ARTANH -> Token.ArTanh.WithBracket.symbol
        else -> return null
      }
    return prefix to Token.RightBracket.symbol
  }
