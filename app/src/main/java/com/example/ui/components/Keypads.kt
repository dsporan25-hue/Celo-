package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.AngleMode
import com.example.ui.theme.PoranTheme

@Composable
fun StandardActionBar(
    hapticsEnabled: Boolean,
    onHistoryClick: () -> Unit,
    onCopyClick: () -> Unit,
    onClearAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 50.dp,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CalcKeyButton(
            label = stringResource(R.string.action_history),
            icon = Icons.Outlined.History,
            iconSize = 18.dp,
            style = CalcKeyStyle.ACTION_SUBTLE,
            hapticsEnabled = hapticsEnabled,
            testTag = "btn_history",
            onClick = onHistoryClick,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            cornerRadius = 15.dp,
            modifier = Modifier
                .weight(1.25f)
                .height(rowHeight),
        )
        CalcKeyButton(
            label = stringResource(R.string.action_copy),
            icon = Icons.Outlined.ContentCopy,
            iconSize = 17.dp,
            style = CalcKeyStyle.ACTION_SUBTLE,
            hapticsEnabled = hapticsEnabled,
            testTag = "btn_copy",
            onClick = onCopyClick,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            cornerRadius = 15.dp,
            modifier = Modifier
                .weight(1.2f)
                .height(rowHeight),
        )
        CalcKeyButton(
            label = stringResource(R.string.action_ac),
            style = CalcKeyStyle.CLEAR_RED,
            hapticsEnabled = hapticsEnabled,
            testTag = "btn_ac",
            onClick = onClearAllClick,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            cornerRadius = 15.dp,
            modifier = Modifier
                .weight(0.95f)
                .height(rowHeight),
        )
    }
}

@Composable
fun StandardKeypad(
    hapticsEnabled: Boolean,
    showActionRow: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onParenthesis: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onDelete: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    onHistoryClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PoranTheme.colors
    val gap = 10.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (showActionRow) {
            StandardActionBar(
                hapticsEnabled = hapticsEnabled,
                onHistoryClick = onHistoryClick,
                onCopyClick = onCopyClick,
                onClearAllClick = onClearAll,
            )
        }

        // Secondary utility strip for parentheses, percentage, and DEL (always >= 48dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CompactPillKey(
                label = "(",
                textColor = colors.cyanHighlight,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_std_open_paren",
                onClick = { onParenthesis("(") },
                modifier = Modifier.weight(1f),
            )
            CompactPillKey(
                label = ")",
                textColor = colors.cyanHighlight,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_std_close_paren",
                onClick = { onParenthesis(")") },
                modifier = Modifier.weight(1f),
            )
            CompactPillKey(
                label = "%",
                textColor = colors.brandCalc,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_std_percent",
                onClick = onPercent,
                modifier = Modifier.weight(1f),
            )
            CompactPillKey(
                label = stringResource(R.string.action_del),
                textColor = colors.blueOp,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_std_del",
                onClick = onDelete,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
        }

        // Row 1: 7 8 9 ÷
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitButton("7", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("8", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("9", hapticsEnabled, onDigit, Modifier.weight(1f))
            CalcKeyButton(
                label = "÷",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_divide",
                onClick = { onOperator("÷") },
                fontSize = 30.sp,
                contentDescriptionText = "Divide",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
        }

        // Row 2: 4 5 6 ×
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitButton("4", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("5", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("6", hapticsEnabled, onDigit, Modifier.weight(1f))
            CalcKeyButton(
                label = "×",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_multiply",
                onClick = { onOperator("×") },
                fontSize = 30.sp,
                contentDescriptionText = "Multiply",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
        }

        // Row 3: 1 2 3 −
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            DigitButton("1", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("2", hapticsEnabled, onDigit, Modifier.weight(1f))
            DigitButton("3", hapticsEnabled, onDigit, Modifier.weight(1f))
            CalcKeyButton(
                label = "−",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_subtract",
                onClick = { onOperator("−") },
                fontSize = 30.sp,
                contentDescriptionText = "Subtract",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
        }

        // Row 4: +/- 0 . +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            CalcKeyButton(
                label = "+/−",
                style = CalcKeyStyle.NUMBER,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_toggle_sign",
                onClick = onToggleSign,
                fontSize = 22.sp,
                contentDescriptionText = "Plus or minus",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
            DigitButton("0", hapticsEnabled, onDigit, Modifier.weight(1f))
            CalcKeyButton(
                label = ".",
                style = CalcKeyStyle.NUMBER,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_decimal",
                onClick = onDecimal,
                fontSize = 28.sp,
                contentDescriptionText = "Decimal point",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
            CalcKeyButton(
                label = "+",
                style = CalcKeyStyle.OPERATOR_ORANGE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_add",
                onClick = { onOperator("+") },
                fontSize = 30.sp,
                contentDescriptionText = "Add",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
        }

        // Row 5: Compact blue-cyan gradient '=' aligned strictly at bottom-right under '+'
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
            CalcKeyButton(
                label = "=",
                style = CalcKeyStyle.EQUAL_BLUE_CYAN,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_equals",
                onClick = onEquals,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                cornerRadius = 18.dp,
                contentDescriptionText = "Equals",
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
            )
        }
    }
}

@Composable
fun ScientificFunctionsGrid(
    angleMode: AngleMode,
    hapticsEnabled: Boolean,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onOperator: (String) -> Unit,
    onReciprocal: () -> Unit,
    onAngleMode: (AngleMode) -> Unit,
    onSmartParenthesis: () -> Unit,
    onDelete: () -> Unit,
    onClearAll: () -> Unit,
    buttonHeight: Dp = 48.dp,
    gap: Dp = 7.dp,
    showParenAndDelRow: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        // Row 1: sin cos tan π
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            SciButton("sin", hapticsEnabled, "btn_sin", { onFunction("sin(") }, Modifier.weight(1f).height(buttonHeight))
            SciButton("cos", hapticsEnabled, "btn_cos", { onFunction("cos(") }, Modifier.weight(1f).height(buttonHeight))
            SciButton("tan", hapticsEnabled, "btn_tan", { onFunction("tan(") }, Modifier.weight(1f).height(buttonHeight))
            SciButton("π", hapticsEnabled, "btn_pi", { onConstant("π") }, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp)
        }

        // Row 2: sin⁻¹ cos⁻¹ tan⁻¹ e
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            SciButton("sin⁻¹", hapticsEnabled, "btn_asin", { onFunction("sin⁻¹(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 15.sp)
            SciButton("cos⁻¹", hapticsEnabled, "btn_acos", { onFunction("cos⁻¹(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 15.sp)
            SciButton("tan⁻¹", hapticsEnabled, "btn_atan", { onFunction("tan⁻¹(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 15.sp)
            SciButton("e", hapticsEnabled, "btn_e", { onConstant("e") }, Modifier.weight(1f).height(buttonHeight), fontSize = 19.sp)
        }

        // Row 3: √ ∛ x² x³
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            SciButton("√", hapticsEnabled, "btn_sqrt", { onFunction("√(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp)
            SciButton("∛", hapticsEnabled, "btn_cbrt", { onFunction("∛(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp)
            SciButton("x²", hapticsEnabled, "btn_square", { onPostfix("²") }, Modifier.weight(1f).height(buttonHeight), fontSize = 17.sp)
            SciButton("x³", hapticsEnabled, "btn_cube", { onPostfix("³") }, Modifier.weight(1f).height(buttonHeight), fontSize = 17.sp)
        }

        // Row 4: xʸ 1/x log ln
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            SciButton("xʸ", hapticsEnabled, "btn_power", { onOperator("^") }, Modifier.weight(1f).height(buttonHeight), fontSize = 17.sp)
            SciButton("1/x", hapticsEnabled, "btn_reciprocal", onReciprocal, Modifier.weight(1f).height(buttonHeight), fontSize = 16.sp)
            SciButton("log", hapticsEnabled, "btn_log", { onFunction("log(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 16.sp)
            SciButton("ln", hapticsEnabled, "btn_ln", { onFunction("ln(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 17.sp)
        }

        // Row 5: ! |x| DEG RAD
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            SciButton("!", hapticsEnabled, "btn_factorial", { onPostfix("!") }, Modifier.weight(1f).height(buttonHeight), fontSize = 19.sp)
            SciButton("|x|", hapticsEnabled, "btn_abs", { onFunction("abs(") }, Modifier.weight(1f).height(buttonHeight), fontSize = 16.sp)
            CalcKeyButton(
                label = "DEG",
                style = CalcKeyStyle.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_deg",
                onClick = { onAngleMode(AngleMode.DEG) },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                cornerRadius = 14.dp,
                isActiveToggle = angleMode == AngleMode.DEG,
                showUnderlineWhenActive = true,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
            CalcKeyButton(
                label = "RAD",
                style = CalcKeyStyle.SCIENTIFIC,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_rad",
                onClick = { onAngleMode(AngleMode.RAD) },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                cornerRadius = 14.dp,
                isActiveToggle = angleMode == AngleMode.RAD,
                showUnderlineWhenActive = true,
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight),
            )
        }

        // Row 6: Wide purple ( ) + % + Blue DEL + Red AC
        if (showParenAndDelRow) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                CalcKeyButton(
                    label = "(  )",
                    style = CalcKeyStyle.ACCENT_PURPLE,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "btn_sci_paren",
                    onClick = onSmartParenthesis,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    cornerRadius = 15.dp,
                    contentDescriptionText = "Parentheses",
                    modifier = Modifier
                        .weight(1.5f)
                        .height(buttonHeight),
                )
                SciButton(
                    label = "%",
                    hapticsEnabled = hapticsEnabled,
                    testTag = "btn_sci_percent",
                    onClick = { onPostfix("%") },
                    fontSize = 17.sp,
                    modifier = Modifier
                        .weight(0.75f)
                        .height(buttonHeight),
                )
                CalcKeyButton(
                    label = stringResource(R.string.action_del),
                    style = CalcKeyStyle.OPERATOR_BLUE,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "btn_sci_del",
                    onClick = onDelete,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    cornerRadius = 15.dp,
                    contentDescriptionText = stringResource(R.string.cd_backspace),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(buttonHeight),
                )
                CalcKeyButton(
                    label = stringResource(R.string.action_ac),
                    style = CalcKeyStyle.CLEAR_RED,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "btn_sci_ac",
                    onClick = onClearAll,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    cornerRadius = 15.dp,
                    modifier = Modifier
                        .weight(0.8f)
                        .height(buttonHeight),
                )
            }
        }
    }
}

@Composable
fun CompactNumpadForScientific(
    hapticsEnabled: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onToggleSign: () -> Unit,
    onEquals: () -> Unit,
    buttonHeight: Dp = 48.dp,
    gap: Dp = 7.dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton("7", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("8", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("9", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            CalcKeyButton(
                label = "÷",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_divide",
                onClick = { onOperator("÷") },
                fontSize = 23.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(buttonHeight),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton("4", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("5", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("6", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            CalcKeyButton(
                label = "×",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_multiply",
                onClick = { onOperator("×") },
                fontSize = 23.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(buttonHeight),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            DigitButton("1", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("2", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            DigitButton("3", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            CalcKeyButton(
                label = "−",
                style = CalcKeyStyle.OPERATOR_BLUE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_subtract",
                onClick = { onOperator("−") },
                fontSize = 23.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(1f).height(buttonHeight),
            )
        }
        // Row 4: compact blue-cyan gradient '=' aligned at bottom-right
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            CalcKeyButton(
                label = "+/−",
                style = CalcKeyStyle.NUMBER,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_sign",
                onClick = onToggleSign,
                fontSize = 16.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(0.95f).height(buttonHeight),
            )
            DigitButton("0", hapticsEnabled, onDigit, Modifier.weight(1f).height(buttonHeight), fontSize = 20.sp, cornerRadius = 14.dp)
            CalcKeyButton(
                label = ".",
                style = CalcKeyStyle.NUMBER,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_decimal",
                onClick = onDecimal,
                fontSize = 22.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(0.85f).height(buttonHeight),
            )
            CalcKeyButton(
                label = "+",
                style = CalcKeyStyle.OPERATOR_ORANGE,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_add",
                onClick = { onOperator("+") },
                fontSize = 23.sp,
                cornerRadius = 14.dp,
                modifier = Modifier.weight(0.95f).height(buttonHeight),
            )
            CalcKeyButton(
                label = "=",
                style = CalcKeyStyle.EQUAL_BLUE_CYAN,
                hapticsEnabled = hapticsEnabled,
                testTag = "btn_sci_equals",
                onClick = onEquals,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                cornerRadius = 14.dp,
                contentDescriptionText = "Equals",
                modifier = Modifier.weight(1.05f).height(buttonHeight),
            )
        }
    }
}

@Composable
private fun DigitButton(
    digit: String,
    hapticsEnabled: Boolean,
    onDigit: (String) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    cornerRadius: Dp = 18.dp,
) {
    CalcKeyButton(
        label = digit,
        style = CalcKeyStyle.NUMBER,
        hapticsEnabled = hapticsEnabled,
        testTag = "btn_digit_$digit",
        onClick = { onDigit(digit) },
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        cornerRadius = cornerRadius,
        modifier = modifier.heightIn(min = 48.dp),
    )
}

@Composable
private fun SciButton(
    label: String,
    hapticsEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 17.sp,
) {
    CalcKeyButton(
        label = label,
        style = CalcKeyStyle.SCIENTIFIC,
        hapticsEnabled = hapticsEnabled,
        testTag = testTag,
        onClick = onClick,
        fontSize = fontSize,
        fontWeight = FontWeight.Medium,
        cornerRadius = 14.dp,
        modifier = modifier,
    )
}
