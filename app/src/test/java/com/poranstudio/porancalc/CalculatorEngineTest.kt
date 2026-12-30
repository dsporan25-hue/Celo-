package com.poranstudio.porancalc

import com.poranstudio.porancalc.engine.AngleMode
import com.poranstudio.porancalc.engine.CalcError
import com.poranstudio.porancalc.engine.CalculatorEngine
import com.poranstudio.porancalc.engine.EvalResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class CalculatorEngineTest {

    private fun evalOk(
        expr: String,
        angleMode: AngleMode = AngleMode.DEG,
        sci: Boolean = false,
    ): String {
        val result = CalculatorEngine.evaluate(expr, angleMode, sci)
        assertTrue("Expected success for '$expr', got $result", result is EvalResult.Success)
        return (result as EvalResult.Success).formatted
    }

    private fun evalErr(
        expr: String,
        expected: CalcError,
        angleMode: AngleMode = AngleMode.DEG,
    ) {
        val result = CalculatorEngine.evaluate(expr, angleMode)
        assertEquals("Expected error $expected for '$expr'", EvalResult.Error(expected), result)
    }

    @Test
    fun bodmasAndReferenceExamples() {
        assertEquals("1,050", evalOk("(125 × 8) + 50"))
        assertEquals("14", evalOk("2 + 3 × 4"))
        assertEquals("20", evalOk("(2 + 3) × 4"))
        assertEquals("14", evalOk("2(3 + 4)"))
        assertEquals("0.3", evalOk("0.1 + 0.2"))
        assertEquals("2,500", evalOk("50 × 50"))
        assertEquals("−9", evalOk("−3^2").replace("-", "−"))
    }

    @Test
    fun percentages() {
        assertEquals("0.5", evalOk("50%"))
        assertEquals("220", evalOk("200 + 10%"))
        assertEquals("80", evalOk("100 − 20%"))
        assertEquals("25", evalOk("100 × 25%"))
    }

    @Test
    fun trigonometryDegAndRad() {
        assertEquals("0.5", evalOk("sin(30°)", AngleMode.DEG))
        assertEquals("0.5", evalOk("cos(60)", AngleMode.DEG))
        assertEquals("1", evalOk("tan(45)", AngleMode.DEG))
        assertEquals("0", evalOk("sin(180)", AngleMode.DEG))
        assertEquals("30", evalOk("sin⁻¹(0.5)", AngleMode.DEG))
        assertEquals("60", evalOk("cos⁻¹(0.5)", AngleMode.DEG))
        assertEquals("45", evalOk("tan⁻¹(1)", AngleMode.DEG))
        assertEquals("1", evalOk("sin(${PI / 2})", AngleMode.RAD))
        assertEquals("0", evalOk("cos(${PI / 2})", AngleMode.RAD))
        evalErr("tan(90)", CalcError.MATH_DOMAIN, AngleMode.DEG)
    }

    @Test
    fun rootsPowersLogsFactorialAndAbs() {
        assertEquals("4", evalOk("√(16)"))
        assertEquals("3", evalOk("∛(27)"))
        assertEquals("25", evalOk("5²"))
        assertEquals("27", evalOk("3³"))
        assertEquals("256", evalOk("2^8"))
        assertEquals("2", evalOk("log(100)"))
        assertEquals("1", evalOk("ln(e)"))
        assertEquals("120", evalOk("5!"))
        assertEquals("1", evalOk("0!"))
        assertEquals("7", evalOk("abs(−7)"))
        assertEquals("0.25", evalOk("1÷(4)"))
    }

    @Test
    fun scientificNotationAndErrors() {
        val sciRes = evalOk("1250000", AngleMode.DEG, sci = true)
        assertTrue("Expected E notation, got $sciRes", sciRes.contains("E"))

        evalErr("10 ÷ 0", CalcError.DIVIDE_BY_ZERO)
        evalErr("√(−4)", CalcError.MATH_DOMAIN)
        evalErr("log(0)", CalcError.MATH_DOMAIN)
        evalErr("sin⁻¹(2)", CalcError.MATH_DOMAIN)
        evalErr("200!", CalcError.OVERFLOW)
    }

    @Test
    fun rapidRepeatedCalculations() {
        repeat(200) { i ->
            assertEquals("1,050", evalOk("(125 × 8) + 50"))
            assertEquals("0.5", evalOk("sin(30°)", AngleMode.DEG))
            assertEquals((i + 1).toString(), evalOk("$i + 1"))
        }
    }
}
