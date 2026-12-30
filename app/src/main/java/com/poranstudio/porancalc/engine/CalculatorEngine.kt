package com.poranstudio.porancalc.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode { DEG, RAD }

sealed class EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult()
    data class Error(val errorType: CalcError) : EvalResult()
}

enum class CalcError {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
    MATH_DOMAIN,
    OVERFLOW,
}

/**
 * Lightweight, zero-dependency, 100% offline BODMAS/PEMDAS expression engine.
 * Supports Standard and Scientific operations, implicit multiplication,
 * smart percentages, DEG/RAD trigonometry, inverse trig, roots, powers,
 * logs, factorials, absolute values, and scientific notation formatting.
 */
object CalculatorEngine {

    private const val EPS = 1e-12
    private val MAX_SCI_THRESHOLD = 1e12
    private val MIN_SCI_THRESHOLD = 1e-7

    fun evaluate(
        rawExpression: String,
        angleMode: AngleMode,
        forceScientificNotation: Boolean = false,
    ): EvalResult {
        val cleaned = normalizeExpression(rawExpression)
        if (cleaned.isEmpty()) {
            return EvalResult.Success(0.0, "0")
        }

        val balanced = autoCloseParentheses(cleaned)
        return try {
            val parser = Parser(balanced, angleMode)
            val result = parser.parse()
            if (result.isNaN()) {
                EvalResult.Error(CalcError.MATH_DOMAIN)
            } else if (result.isInfinite()) {
                EvalResult.Error(CalcError.OVERFLOW)
            } else {
                val snapped = snapNearZeroOrInteger(result)
                EvalResult.Success(snapped, formatNumber(snapped, forceScientificNotation))
            }
        } catch (e: DivideByZeroException) {
            EvalResult.Error(CalcError.DIVIDE_BY_ZERO)
        } catch (e: MathDomainException) {
            EvalResult.Error(CalcError.MATH_DOMAIN)
        } catch (e: OverflowException) {
            EvalResult.Error(CalcError.OVERFLOW)
        } catch (e: Exception) {
            EvalResult.Error(CalcError.INVALID_EXPRESSION)
        }
    }

    /**
     * Replaces visual Unicode symbols with parser-friendly tokens and trims trailing operators.
     */
    fun normalizeExpression(expr: String): String {
        if (expr.isEmpty()) return ""
        val sb = StringBuilder(expr.length + 8)
        var i = 0
        val len = expr.length
        while (i < len) {
            when (val ch = expr[i]) {
                ',', ' ', '°' -> Unit
                '×' -> sb.append('*')
                '÷' -> sb.append('/')
                '−', '–' -> sb.append('-')
                '²' -> sb.append("^2")
                '³' -> sb.append("^3")
                '√' -> {
                    if (i + 1 < len && expr[i + 1] == '(') {
                        sb.append("sqrt(")
                        i++
                    } else {
                        sb.append(ch)
                    }
                }

                '∛' -> {
                    if (i + 1 < len && expr[i + 1] == '(') {
                        sb.append("cbrt(")
                        i++
                    } else {
                        sb.append(ch)
                    }
                }

                's' -> {
                    if (expr.startsWith("sin⁻¹(", i)) {
                        sb.append("asin(")
                        i += 5
                    } else {
                        sb.append(ch)
                    }
                }

                'c' -> {
                    if (expr.startsWith("cos⁻¹(", i)) {
                        sb.append("acos(")
                        i += 5
                    } else {
                        sb.append(ch)
                    }
                }

                't' -> {
                    if (expr.startsWith("tan⁻¹(", i)) {
                        sb.append("atan(")
                        i += 5
                    } else {
                        sb.append(ch)
                    }
                }

                else -> sb.append(ch)
            }
            i++
        }
        return sb.toString()
    }

    fun autoCloseParentheses(expr: String): String {
        var openCount = 0
        for (ch in expr) {
            if (ch == '(') openCount++
            else if (ch == ')' && openCount > 0) openCount--
        }
        return if (openCount > 0) expr + ")".repeat(openCount) else expr
    }

    private fun snapNearZeroOrInteger(value: Double): Double {
        if (abs(value) < EPS) return 0.0
        val rounded = Math.rint(value)
        if (abs(value - rounded) < EPS * maxOf(1.0, abs(rounded))) {
            return rounded
        }
        return value
    }

    fun formatNumber(value: Double, forceScientificNotation: Boolean = false): String {
        if (value == 0.0) return "0"
        val absVal = abs(value)
        val useSci = forceScientificNotation ||
            absVal >= MAX_SCI_THRESHOLD ||
            (absVal > 0 && absVal < MIN_SCI_THRESHOLD)

        if (useSci) {
            val symbols = DecimalFormatSymbols(Locale.US)
            val df = DecimalFormat("0.######E0", symbols)
            val raw = df.format(value)
            return raw.replace("E-", "E−")
        }

        // Use BigDecimal to avoid binary floating point noise like 0.30000000000000004
        val bd = try {
            BigDecimal.valueOf(value)
                .round(MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
        } catch (_: Exception) {
            return value.toString()
        }

        val plain = bd.toPlainString()
        val parts = plain.split(".")
        val intPartRaw = parts[0]
        val negative = intPartRaw.startsWith("-")
        val digits = if (negative) intPartRaw.substring(1) else intPartRaw

        val grouped = buildString {
            for (i in digits.indices) {
                if (i > 0 && (digits.length - i) % 3 == 0) append(',')
                append(digits[i])
            }
        }

        val sign = if (negative) "-" else ""
        return if (parts.size == 2 && parts[1].isNotEmpty()) {
            "$sign$grouped.${parts[1]}"
        } else {
            "$sign$grouped"
        }
    }

    fun formatRawNumber(value: Double): String {
        if (value == 0.0) return "0"
        return try {
            BigDecimal.valueOf(value)
                .round(MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
                .toPlainString()
        } catch (_: Exception) {
            value.toString()
        }
    }

    private fun factorial(n: Double): Double {
        if (n < 0.0) throw MathDomainException()
        if (n > 170.0) throw OverflowException()
        if (abs(n - floor(n)) < EPS) {
            val k = floor(n).toInt()
            var acc = 1.0
            for (i in 2..k) {
                acc *= i
            }
            return acc
        }
        // Lanczos approximation for Gamma(n + 1)
        return gamma(n + 1.0)
    }

    private fun gamma(z: Double): Double {
        val g = 7
        val p = doubleArrayOf(
            0.99999999999980993,
            676.5203681218851,
            -1259.1392167224028,
            771.32342877765313,
            -176.61502916214059,
            12.507343278686905,
            -0.13857109526572012,
            9.9843695780195716e-6,
            1.5056327351493116e-7,
        )
        return if (z < 0.5) {
            PI / (sin(PI * z) * gamma(1.0 - z))
        } else {
            val zm = z - 1.0
            var x = p[0]
            for (i in 1 until g + 2) {
                x += p[i] / (zm + i)
            }
            val t = zm + g + 0.5
            sqrt(2.0 * PI) * t.pow(zm + 0.5) * exp(-t) * x
        }
    }

    private class DivideByZeroException : RuntimeException()
    private class MathDomainException : RuntimeException()
    private class OverflowException : RuntimeException()
    private class SyntaxException : RuntimeException()

    /**
     * Recursive-descent parser enforcing strict BODMAS/PEMDAS precedence:
     *   expression := additive
     *   additive   := multiplicative (('+' | '-') multiplicative)*
     *   multiplicative := unary (('*' | '/' | implicit*) unary)*
     *   unary      := ('+' | '-') unary | power
     *   power      := postfix ('^' unary)?
     *   postfix    := primary ('!' | '%')*
     *   primary    := NUMBER | 'π' | 'e' | '(' expression ')' | FUNC '(' expression ')'
     */
    private class Parser(
        private val input: String,
        private val angleMode: AngleMode,
    ) {
        private var pos = 0

        fun parse(): Double {
            val value = parseExpression()
            if (pos < input.length) throw SyntaxException()
            return value
        }

        private fun peek(): Char = if (pos < input.length) input[pos] else '\u0000'

        private fun match(ch: Char): Boolean {
            if (pos < input.length && input[pos] == ch) {
                pos++
                return true
            }
            return false
        }

        private fun parseExpression(): Double {
            var left = parseMultiplicative()
            while (pos < input.length) {
                when (peek()) {
                    '+' -> {
                        pos++
                        val rightStart = pos
                        val (rightVal, isPercent) = parseMultiplicativeWithPercentFlag(rightStart)
                        left = if (isPercent) {
                            left + (left * rightVal)
                        } else {
                            left + rightVal
                        }
                    }

                    '-' -> {
                        pos++
                        val rightStart = pos
                        val (rightVal, isPercent) = parseMultiplicativeWithPercentFlag(rightStart)
                        left = if (isPercent) {
                            left - (left * rightVal)
                        } else {
                            left - rightVal
                        }
                    }

                    else -> break
                }
            }
            return left
        }

        private fun parseMultiplicativeWithPercentFlag(startPos: Int): Pair<Double, Boolean> {
            val value = parseMultiplicative()
            val segment = input.substring(startPos, pos)
            val isSimplePercent = segment.endsWith("%") &&
                !segment.dropLast(1).any { it == '*' || it == '/' || it == '^' || it == '(' }
            return value to isSimplePercent
        }

        private fun parseMultiplicative(): Double {
            var left = parseUnary()
            while (pos < input.length) {
                when {
                    peek() == '*' -> {
                        pos++
                        left *= parseUnary()
                    }

                    peek() == '/' -> {
                        pos++
                        val divisor = parseUnary()
                        if (abs(divisor) == 0.0) throw DivideByZeroException()
                        left /= divisor
                    }

                    startsImplicitMultiplication() -> {
                        left *= parseUnary()
                    }

                    else -> break
                }
            }
            return left
        }

        private fun startsImplicitMultiplication(): Boolean {
            val ch = peek()
            return ch == '(' || ch == 'π' || ch == 'e' || ch.isLetter()
        }

        private fun parseUnary(): Double {
            if (match('+')) return parseUnary()
            if (match('-')) return -parseUnary()
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            return if (match('^')) {
                val exponent = parseUnary()
                if (base < 0.0 && abs(exponent - floor(exponent)) > EPS) {
                    throw MathDomainException()
                }
                val res = base.pow(exponent)
                if (res.isInfinite()) throw OverflowException()
                if (res.isNaN()) throw MathDomainException()
                res
            } else {
                base
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (pos < input.length) {
                when (peek()) {
                    '!' -> {
                        pos++
                        value = factorial(value)
                    }

                    '%' -> {
                        pos++
                        value /= 100.0
                    }

                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            if (pos >= input.length) throw SyntaxException()
            val ch = peek()

            return when {
                ch == '(' -> {
                    pos++
                    val inside = parseExpression()
                    if (!match(')')) throw SyntaxException()
                    inside
                }

                ch == 'π' -> {
                    pos++
                    PI
                }

                ch == 'e' && !isNextSciExponentStart() -> {
                    pos++
                    Math.E
                }

                ch.isDigit() || ch == '.' -> parseNumber()

                ch.isLetter() -> parseFunction()

                else -> throw SyntaxException()
            }
        }

        private fun isNextSciExponentStart(): Boolean {
            // Treat standalone 'e' as Euler's constant; 'E' is parsed inside parseNumber()
            return false
        }

        private fun parseNumber(): Double {
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            // Handle scientific notation like 1.5E-3 or 2E5
            if (pos < input.length && input[pos] == 'E') {
                pos++
                if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) {
                    pos++
                }
                val expStart = pos
                while (pos < input.length && input[pos].isDigit()) {
                    pos++
                }
                if (pos == expStart) throw SyntaxException()
            }
            val numStr = input.substring(start, pos)
            if (numStr == ".") throw SyntaxException()
            return numStr.toDoubleOrNull() ?: throw SyntaxException()
        }

        private fun parseFunction(): Double {
            val start = pos
            while (pos < input.length && input[pos].isLetter()) {
                pos++
            }
            val name = input.substring(start, pos)
            if (!match('(')) throw SyntaxException()
            val arg = parseExpression()
            if (!match(')')) throw SyntaxException()

            return when (name) {
                "sin" -> {
                    val rad = toRadians(arg)
                    snapNearZeroOrInteger(sin(rad))
                }

                "cos" -> {
                    val rad = toRadians(arg)
                    snapNearZeroOrInteger(cos(rad))
                }

                "tan" -> {
                    if (angleMode == AngleMode.DEG) {
                        val mod = ((arg % 180.0) + 180.0) % 180.0
                        if (abs(mod - 90.0) < EPS) throw MathDomainException()
                    } else {
                        val mod = ((arg % PI) + PI) % PI
                        if (abs(mod - PI / 2.0) < EPS) throw MathDomainException()
                    }
                    snapNearZeroOrInteger(tan(toRadians(arg)))
                }

                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathDomainException()
                    fromRadians(asin(arg))
                }

                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathDomainException()
                    fromRadians(acos(arg))
                }

                "atan" -> fromRadians(atan(arg))

                "sqrt" -> {
                    if (arg < 0.0) throw MathDomainException()
                    sqrt(arg)
                }

                "cbrt" -> cbrt(arg)

                "log" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    log10(arg)
                }

                "ln" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    ln(arg)
                }

                "abs" -> abs(arg)

                else -> throw SyntaxException()
            }
        }

        private fun toRadians(angle: Double): Double =
            if (angleMode == AngleMode.DEG) Math.toRadians(angle) else angle

        private fun fromRadians(rad: Double): Double =
            if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
    }
}
