package com.poranstudio.porancalc.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.poranstudio.porancalc.data.CalcMode
import com.poranstudio.porancalc.data.HistoryEntry
import com.poranstudio.porancalc.data.HistoryRepository
import com.poranstudio.porancalc.data.PoranDatabase
import com.poranstudio.porancalc.data.PreferencesManager
import com.poranstudio.porancalc.engine.AngleMode
import com.poranstudio.porancalc.engine.CalcError
import com.poranstudio.porancalc.engine.CalculatorEngine
import com.poranstudio.porancalc.engine.EvalResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val lastCompletedExpression: String = "",
    val displayResult: String = "0",
    val livePreview: String = "",
    val error: CalcError? = null,
    val justEvaluated: Boolean = false,
    val calcMode: CalcMode = CalcMode.STANDARD,
    val angleMode: AngleMode = AngleMode.DEG,
    val isDarkTheme: Boolean = true,
    val scientificNotation: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val showHistorySheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val repository = HistoryRepository(PoranDatabase.getInstance(application).historyDao())

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            calcMode = prefs.calcMode,
            angleMode = prefs.angleMode,
            isDarkTheme = prefs.isDarkTheme,
            scientificNotation = prefs.scientificNotation,
            hapticsEnabled = prefs.hapticsEnabled,
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val historyEntries: StateFlow<List<HistoryEntry>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _copyEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val copyEvent: SharedFlow<String> = _copyEvent.asSharedFlow()

    private val operators = setOf('+', '−', '×', '÷', '^')

    fun setCalcMode(mode: CalcMode) {
        prefs.calcMode = mode
        _uiState.update { it.copy(calcMode = mode) }
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDarkTheme
        prefs.isDarkTheme = next
        _uiState.update { it.copy(isDarkTheme = next) }
    }

    fun setDarkTheme(isDark: Boolean) {
        prefs.isDarkTheme = isDark
        _uiState.update { it.copy(isDarkTheme = isDark) }
    }

    fun setAngleMode(mode: AngleMode) {
        prefs.angleMode = mode
        _uiState.update { state ->
            val updated = state.copy(angleMode = mode)
            if (updated.justEvaluated && updated.lastCompletedExpression.isNotEmpty()) {
                val baseExpr = updated.lastCompletedExpression.removeSuffix(" =")
                when (val res = CalculatorEngine.evaluate(baseExpr, mode, updated.scientificNotation)) {
                    is EvalResult.Success -> {
                        val reformatted = formatDisplayExpressionForMode(
                            baseExpr.replace("°", ""),
                            mode,
                        )
                        updated.copy(
                            lastCompletedExpression = "$reformatted =",
                            displayResult = res.formatted,
                            error = null,
                        )
                    }

                    is EvalResult.Error -> updated.copy(error = res.errorType)
                }
            } else {
                recomputePreview(updated)
            }
        }
    }

    fun toggleScientificNotation() {
        val next = !_uiState.value.scientificNotation
        prefs.scientificNotation = next
        _uiState.update { state ->
            val updated = state.copy(scientificNotation = next)
            if (updated.justEvaluated && updated.lastCompletedExpression.isNotEmpty()) {
                when (val res = CalculatorEngine.evaluate(
                    updated.lastCompletedExpression.removeSuffix(" ="),
                    updated.angleMode,
                    next,
                )) {
                    is EvalResult.Success -> updated.copy(displayResult = res.formatted, error = null)
                    is EvalResult.Error -> updated
                }
            } else {
                recomputePreview(updated)
            }
        }
    }

    fun setScientificNotation(enabled: Boolean) {
        if (enabled != _uiState.value.scientificNotation) {
            toggleScientificNotation()
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.hapticsEnabled = enabled
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun openHistory(show: Boolean) {
        _uiState.update { it.copy(showHistorySheet = show) }
    }

    fun openSettings(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun requestCopyResult() {
        val state = _uiState.value
        val toCopy = if (state.error != null) return else state.displayResult
        if (toCopy.isNotEmpty()) {
            _copyEvent.tryEmit(toCopy)
        }
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val next = if (base == "0" && digit != "0") digit else if (base == "0") "0" else base + digit
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val lastToken = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastToken.contains('.')) return@update state
            val next = when {
                base.isEmpty() || base.last() in operators || base.last() == '(' -> base + "0."
                base.last() == ')' || base.last() == 'π' || base.last() == 'e' ||
                    base.last() == '²' || base.last() == '³' || base.last() == '!' || base.last() == '%' ->
                    base + "×0."
                else -> base + "."
            }
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            if (state.error != null) return@update state
            val base = if (state.justEvaluated) {
                state.displayResult.replace(",", "")
            } else {
                state.expression
            }
            if (base.isEmpty()) {
                return@update if (op == "−") {
                    state.copy(
                        expression = "−",
                        lastCompletedExpression = "",
                        justEvaluated = false,
                        error = null,
                    )
                } else {
                    state
                }
            }
            val next = if (base.last() in operators) {
                // Allow unary minus after ×, ÷, ^
                if (op == "−" && (base.last() == '×' || base.last() == '÷' || base.last() == '^')) {
                    base + op
                } else if (base.length == 1 && base.last() == '−') {
                    base
                } else {
                    base.dropLast(1) + op
                }
            } else if (base.last() == '(' && op != "−") {
                base
            } else {
                base + op
            }
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val needsMul = base.isNotEmpty() && (
                base.last().isDigit() || base.last() == ')' ||
                    base.last() == 'π' || base.last() == 'e' ||
                    base.last() == '²' || base.last() == '³' ||
                    base.last() == '!' || base.last() == '%'
                )
            val next = if (needsMul) base + "×" + symbol else base + symbol
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onFunction(funcPrefix: String) {
        _uiState.update { state ->
            val base = if (state.error != null) "" else if (state.justEvaluated) {
                val res = state.displayResult.replace(",", "")
                return@update recomputePreview(
                    state.copy(
                        expression = "$funcPrefix$res)",
                        lastCompletedExpression = "",
                        justEvaluated = false,
                        error = null,
                    )
                )
            } else {
                state.expression
            }
            val needsMul = base.isNotEmpty() && (
                base.last().isDigit() || base.last() == ')' ||
                    base.last() == 'π' || base.last() == 'e' ||
                    base.last() == '²' || base.last() == '³' ||
                    base.last() == '!' || base.last() == '%'
                )
            val next = if (needsMul) base + "×" + funcPrefix else base + funcPrefix
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onPostfix(symbol: String) {
        _uiState.update { state ->
            if (state.error != null) return@update state
            val base = if (state.justEvaluated) {
                state.displayResult.replace(",", "")
            } else {
                state.expression
            }
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last in operators || last == '(') return@update state
            if (symbol == "%" && last == '%') return@update state
            val next = base + symbol
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onReciprocal() {
        _uiState.update { state ->
            if (state.error != null) return@update state
            val base = if (state.justEvaluated) {
                state.displayResult.replace(",", "")
            } else {
                state.expression
            }
            val next = if (base.isEmpty()) {
                "1÷("
            } else {
                val (prefix, operand) = splitTrailingOperand(base)
                if (operand.isNotEmpty()) {
                    "${prefix}1÷($operand)"
                } else {
                    "${base}1÷("
                }
            }
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()
            val shouldClose = openCount > closeCount && last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
                    last == '²' || last == '³' || last == '!' || last == '%')
            val next = if (shouldClose) {
                "$base)"
            } else {
                val needsMul = last != null && (
                    last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
                        last == '²' || last == '³' || last == '!' || last == '%'
                    )
                if (needsMul) "$base×(" else "$base("
            }
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onParenthesis(paren: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated || state.error != null) "" else state.expression
            val next = if (paren == "(") {
                val last = base.lastOrNull()
                val needsMul = last != null && (
                    last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
                        last == '²' || last == '³' || last == '!' || last == '%'
                    )
                if (needsMul) "$base×(" else "$base("
            } else {
                val openCount = base.count { it == '(' }
                val closeCount = base.count { it == ')' }
                if (openCount > closeCount) "$base)" else base
            }
            recomputePreview(
                state.copy(
                    expression = next,
                    lastCompletedExpression = "",
                    justEvaluated = false,
                    error = null,
                )
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (state.error != null) return@update state
            if (state.justEvaluated) {
                val raw = state.displayResult.replace(",", "")
                val toggled = if (raw.startsWith("-")) raw.drop(1)
                else if (raw.startsWith("−")) raw.drop(1)
                else if (raw == "0") "0"
                else "−$raw"
                return@update recomputePreview(
                    state.copy(
                        expression = toggled,
                        lastCompletedExpression = "",
                        justEvaluated = false,
                        error = null,
                    )
                )
            }
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update state.copy(expression = "−")
            }
            val (prefix, operand) = splitTrailingOperand(expr)
            val next = when {
                operand.isEmpty() -> if (expr.endsWith("−")) expr.dropLast(1) else "$expr(−"
                prefix.endsWith("(−") -> prefix.dropLast(2) + operand
                prefix == "−" -> operand
                operand.startsWith("−") -> prefix + operand.drop(1)
                else -> "$prefix(−$operand)"
            }
            recomputePreview(state.copy(expression = next, error = null))
        }
    }

    fun onClearAll() {
        _uiState.update {
            it.copy(
                expression = "",
                lastCompletedExpression = "",
                displayResult = "0",
                livePreview = "",
                error = null,
                justEvaluated = false,
            )
        }
    }

    fun onDelete() {
        _uiState.update { state ->
            if (state.error != null || state.justEvaluated) {
                return@update state.copy(
                    expression = "",
                    lastCompletedExpression = "",
                    displayResult = "0",
                    livePreview = "",
                    error = null,
                    justEvaluated = false,
                )
            }
            if (state.expression.isEmpty()) return@update state

            val matchedPrefix = TOKEN_PREFIXES.firstOrNull { state.expression.endsWith(it) }
            val next = if (matchedPrefix != null) {
                state.expression.dropLast(matchedPrefix.length)
            } else {
                state.expression.dropLast(1)
            }
            recomputePreview(state.copy(expression = next, error = null))
        }
    }

    fun onEquals() {
        val state = _uiState.value
        if (state.expression.isEmpty()) return
        val balanced = CalculatorEngine.autoCloseParentheses(state.expression)
        when (val result = CalculatorEngine.evaluate(balanced, state.angleMode, state.scientificNotation)) {
            is EvalResult.Success -> {
                val displayExpr = formatDisplayExpression(balanced)
                _uiState.update {
                    it.copy(
                        expression = balanced,
                        lastCompletedExpression = "$displayExpr =",
                        displayResult = result.formatted,
                        livePreview = "",
                        error = null,
                        justEvaluated = true,
                    )
                }
                viewModelScope.launch(Dispatchers.IO) {
                    repository.saveCalculation(
                        expression = displayExpr,
                        result = result.formatted,
                        angleMode = state.angleMode.name,
                    )
                }
            }

            is EvalResult.Error -> {
                _uiState.update {
                    it.copy(
                        error = result.errorType,
                        livePreview = "",
                        justEvaluated = false,
                    )
                }
            }
        }
    }

    fun reuseHistoryExpression(entry: HistoryEntry) {
        val savedAngle = if (entry.angleMode == AngleMode.RAD.name) AngleMode.RAD else AngleMode.DEG
        _uiState.update { state ->
            val updated = state.copy(
                expression = entry.expression.replace("°", ""),
                lastCompletedExpression = "",
                angleMode = savedAngle,
                justEvaluated = false,
                error = null,
                showHistorySheet = false,
            )
            recomputePreview(updated)
        }
    }

    fun reuseHistoryResult(entry: HistoryEntry) {
        val cleanedResult = entry.result.replace(",", "").replace("E−", "E-")
        _uiState.update { state ->
            val updated = state.copy(
                expression = cleanedResult,
                lastCompletedExpression = "",
                displayResult = entry.result,
                livePreview = "",
                justEvaluated = false,
                error = null,
                showHistorySheet = false,
            )
            recomputePreview(updated)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteEntry(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAll()
        }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isEmpty()) {
            return state.copy(displayResult = "0", livePreview = "", error = null)
        }
        // Fast path: plain unsigned integer/decimal input bypasses recursive parser
        if (!state.scientificNotation && isPlainNumber(expr) && expr.length <= 15) {
            return state.copy(
                displayResult = formatPlainNumberFast(expr),
                livePreview = "",
                error = null,
            )
        }
        val eval = CalculatorEngine.evaluate(
            expr,
            state.angleMode,
            state.scientificNotation,
        )
        return when (eval) {
            is EvalResult.Success -> state.copy(
                displayResult = eval.formatted,
                livePreview = if (hasOperatorOrFunction(expr)) eval.formatted else "",
                error = null,
            )

            is EvalResult.Error -> state.copy(
                livePreview = "",
                error = null,
            )
        }
    }

    private fun isPlainNumber(expr: String): Boolean {
        var dotSeen = false
        for (i in expr.indices) {
            val ch = expr[i]
            if (ch in '0'..'9') continue
            if (ch == '.' && !dotSeen) {
                dotSeen = true
                continue
            }
            return false
        }
        return true
    }

    private fun formatPlainNumberFast(expr: String): String {
        val dotIndex = expr.indexOf('.')
        val intPart = if (dotIndex >= 0) expr.substring(0, dotIndex) else expr
        if (intPart.length <= 3) return expr
        val sb = StringBuilder(expr.length + 4)
        val intLen = intPart.length
        for (i in 0 until intLen) {
            if (i > 0 && (intLen - i) % 3 == 0) sb.append(',')
            sb.append(intPart[i])
        }
        if (dotIndex >= 0) sb.append(expr, dotIndex, expr.length)
        return sb.toString()
    }

    private fun hasOperatorOrFunction(expr: String): Boolean {
        for (i in expr.indices) {
            val it = expr[i]
            if (it in operators || it == '(' || it == ')' || it == '√' || it == '∛' ||
                it == '²' || it == '³' || it == '!' || it == '%' || it == 'π' ||
                it == 'e' || it.isLetter()
            ) return true
        }
        return false
    }

    private fun formatDisplayExpression(expr: String): String {
        return formatDisplayExpressionForMode(expr, _uiState.value.angleMode)
    }

    private fun formatDisplayExpressionForMode(expr: String, mode: AngleMode): String {
        return if (mode == AngleMode.DEG) {
            DEG_TRIG_REGEX.replace(expr) { match ->
                "${match.groupValues[1]}(${match.groupValues[2]}°)"
            }
        } else {
            expr
        }
    }

    companion object {
        private val DEG_TRIG_REGEX = Regex("(sin⁻¹|cos⁻¹|tan⁻¹|sin|cos|tan)\\(([0-9.]+)\\)")
        private val TOKEN_PREFIXES = arrayOf(
            "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
            "sin(", "cos(", "tan(",
            "log(", "ln(", "abs(", "∛(", "√(",
        )
    }

    private fun splitTrailingOperand(expr: String): Pair<String, String> {
        var i = expr.length
        while (i > 0) {
            val ch = expr[i - 1]
            if (ch.isDigit() || ch == '.' || ch == 'π' || ch == 'e') {
                i--
            } else {
                break
            }
        }
        return expr.substring(0, i) to expr.substring(i)
    }
}
