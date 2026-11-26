package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvalResult {
  data class Success(val formatted: String, val value: Double) : EvalResult()

  data class Error(val message: String) : EvalResult()
}

object CalculatorEngine {

  fun evaluate(rawExpression: String, angleUnit: AngleUnit = AngleUnit.DEG): EvalResult {
    val sanitized = rawExpression.trim()
    if (sanitized.isEmpty()) return EvalResult.Error("Empty")
    return try {
      val tokens = tokenize(sanitized)
      if (tokens.isEmpty()) return EvalResult.Error("Syntax error")
      val parser = Parser(tokens, angleUnit)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error("Syntax error")
      }
      if (value.isNaN() || value.isInfinite()) {
        return EvalResult.Error("Math error")
      }
      EvalResult.Success(formatNumber(value), value)
    } catch (e: ArithmeticException) {
      EvalResult.Error(e.message ?: "Math error")
    } catch (e: IllegalArgumentException) {
      EvalResult.Error(e.message ?: "Syntax error")
    }
  }

  fun evaluatePreview(rawExpression: String, angleUnit: AngleUnit = AngleUnit.DEG): String? {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return null

    // Only show preview if expression actually contains an operator or function
    val hasOperation =
      trimmed.any { it in charArrayOf('+', '-', '×', '÷', '*', '/', '^', '%', '!', '√', 'π', 'e') } ||
        trimmed.contains("sin(") ||
        trimmed.contains("cos(") ||
        trimmed.contains("tan(") ||
        trimmed.contains("log(") ||
        trimmed.contains("ln(")
    if (!hasOperation) return null

    // Auto-close unmatched parentheses for smooth live preview
    val openParens = trimmed.count { it == '(' }
    val closeParens = trimmed.count { it == ')' }
    val balanced =
      if (openParens > closeParens) trimmed + ")".repeat(openParens - closeParens) else trimmed

    return when (val result = evaluate(balanced, angleUnit)) {
      is EvalResult.Success -> result.formatted
      is EvalResult.Error -> null
    }
  }

  fun formatNumber(value: Double): String {
    if (value == 0.0) return "0"
    val absVal = kotlin.math.abs(value)
    if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-9)) {
      return String.format(java.util.Locale.US, "%.6E", value)
        .replace(Regex("(\\.\\d*?[1-9])0+E"), "$1E")
        .replace(".0E", "E")
    }
    val bd = BigDecimal.valueOf(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private sealed class Token {
    data class Number(val value: Double) : Token()

    data class Op(val symbol: Char) : Token()

    data class Func(val name: String) : Token()

    data object LParen : Token()

    data object RParen : Token()

    data object Percent : Token()

    data object Factorial : Token()
  }

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    val len = input.length

    fun needsImplicitMultiply(): Boolean {
      val prev = tokens.lastOrNull() ?: return false
      return prev is Token.Number ||
        prev is Token.RParen ||
        prev is Token.Percent ||
        prev is Token.Factorial
    }

    while (i < len) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          val start = i
          var dotCount = 0
          while (i < len && (input[i].isDigit() || input[i] == '.')) {
            if (input[i] == '.') {
              dotCount++
              if (dotCount > 1) throw IllegalArgumentException("Invalid decimal")
            }
            i++
          }
          val numStr = input.substring(start, i)
          if (numStr == ".") throw IllegalArgumentException("Invalid number")
          tokens.add(Token.Number(numStr.toDouble()))
        }
        ch == 'π' -> {
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          tokens.add(Token.Number(PI))
          i++
        }
        ch == 'e' -> {
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          tokens.add(Token.Number(Math.E))
          i++
        }
        ch == '√' -> {
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          tokens.add(Token.Func("sqrt"))
          i++
        }
        ch.isLetter() -> {
          val start = i
          while (i < len && input[i].isLetter()) i++
          val word = input.substring(start, i).lowercase()
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          when (word) {
            "pi" -> tokens.add(Token.Number(PI))
            "sin", "cos", "tan", "log", "ln", "sqrt" -> tokens.add(Token.Func(word))
            else -> throw IllegalArgumentException("Unknown: $word")
          }
        }
        ch == '(' -> {
          if (needsImplicitMultiply()) tokens.add(Token.Op('*'))
          tokens.add(Token.LParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RParen)
          i++
        }
        ch == '%' -> {
          tokens.add(Token.Percent)
          i++
        }
        ch == '!' -> {
          tokens.add(Token.Factorial)
          i++
        }
        ch == '+' || ch == '-' || ch == '^' -> {
          tokens.add(Token.Op(ch))
          i++
        }
        ch == '×' || ch == '*' -> {
          tokens.add(Token.Op('*'))
          i++
        }
        ch == '÷' || ch == '/' -> {
          tokens.add(Token.Op('/'))
          i++
        }
        ch == '−' -> {
          tokens.add(Token.Op('-'))
          i++
        }
        else -> throw IllegalArgumentException("Unexpected '$ch'")
      }
    }
    return tokens
  }

  private class Parser(private val tokens: List<Token>, private val angleUnit: AngleUnit) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val op = (peek() as? Token.Op)?.symbol ?: break
        if (op == '+' || op == '-') {
          consume()
          val rightTokensStart = pos
          val right = parseTerm()
          // Handle intuitive percentage addition/subtraction: e.g. 200 + 10% = 220
          val lastConsumedWasPercent =
            pos > rightTokensStart && tokens.getOrNull(pos - 1) is Token.Percent
          val adjustedRight =
            if (lastConsumedWasPercent && isSimplePercentTerm(rightTokensStart, pos - 1)) {
              left * right
            } else {
              right
            }
          left = if (op == '+') left + adjustedRight else left - adjustedRight
        } else {
          break
        }
      }
      return left
    }

    private fun isSimplePercentTerm(start: Int, endExclusive: Int): Boolean {
      return endExclusive - start == 1 && tokens[start] is Token.Number
    }

    private fun parseTerm(): Double {
      var left = parsePower()
      while (true) {
        val op = (peek() as? Token.Op)?.symbol ?: break
        if (op == '*' || op == '/') {
          consume()
          val right = parsePower()
          if (op == '/') {
            if (right == 0.0) throw ArithmeticException("Division by 0")
            left /= right
          } else {
            left *= right
          }
        } else {
          break
        }
      }
      return left
    }

    private fun parsePower(): Double {
      val base = parseUnary()
      val op = (peek() as? Token.Op)?.symbol
      if (op == '^') {
        consume()
        val exponent = parsePower()
        val res = base.pow(exponent)
        if (res.isNaN() || res.isInfinite()) throw ArithmeticException("Domain error")
        return res
      }
      return base
    }

    private fun parseUnary(): Double {
      val op = (peek() as? Token.Op)?.symbol
      if (op == '+') {
        consume()
        return parseUnary()
      }
      if (op == '-') {
        consume()
        return -parseUnary()
      }
      return parsePostfix()
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          is Token.Percent -> {
            consume()
            value /= 100.0
          }
          is Token.Factorial -> {
            consume()
            value = factorial(value)
          }
          else -> break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      return when (val token = peek()) {
        is Token.Number -> {
          consume()
          token.value
        }
        is Token.LParen -> {
          consume()
          val inner = parseExpression()
          if (peek() !is Token.RParen) throw IllegalArgumentException("Missing ')'")
          consume()
          inner
        }
        is Token.Func -> {
          consume()
          val arg =
            if (peek() is Token.LParen) {
              consume()
              val inner = parseExpression()
              if (peek() !is Token.RParen) throw IllegalArgumentException("Missing ')'")
              consume()
              inner
            } else {
              parseUnary()
            }
          applyFunction(token.name, arg)
        }
        else -> throw IllegalArgumentException("Syntax error")
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
      return when (name) {
        "sin" -> cleanTrig(sin(rad))
        "cos" -> cleanTrig(cos(rad))
        "tan" -> {
          val c = cos(rad)
          if (kotlin.math.abs(c) < 1e-12) throw ArithmeticException("Undefined tan")
          cleanTrig(tan(rad))
        }
        "log" -> {
          if (arg <= 0.0) throw ArithmeticException("Domain error")
          log10(arg)
        }
        "ln" -> {
          if (arg <= 0.0) throw ArithmeticException("Domain error")
          ln(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw ArithmeticException("Domain error")
          sqrt(arg)
        }
        else -> throw IllegalArgumentException("Unknown function")
      }
    }

    private fun cleanTrig(v: Double): Double {
      return if (kotlin.math.abs(v) < 1e-12) 0.0 else v
    }

    private fun factorial(n: Double): Double {
      if (n < 0.0 || n != kotlin.math.floor(n)) throw ArithmeticException("Domain error")
      val intVal = n.toInt()
      if (intVal > 170) throw ArithmeticException("Overflow")
      var acc = 1.0
      for (k in 2..intVal) {
        acc *= k
      }
      return acc
    }
  }
}
