package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.AngleMode
import com.example.engine.CalcError
import com.example.ui.CalculatorUiState
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PoranTheme

@Composable
fun DisplayCard(
    uiState: CalculatorUiState,
    onToggleAngleMode: () -> Unit,
    onToggleSciNotation: () -> Unit,
    onCopyResult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PoranTheme.colors
    val exprScroll = rememberScrollState()
    val resultScroll = rememberScrollState()

    val shownExpression = when {
        uiState.lastCompletedExpression.isNotEmpty() -> uiState.lastCompletedExpression
        uiState.expression.isNotEmpty() -> uiState.expression
        else -> ""
    }

    val errorMessage = when (uiState.error) {
        CalcError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        CalcError.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        CalcError.MATH_DOMAIN -> stringResource(R.string.error_domain)
        CalcError.OVERFLOW -> stringResource(R.string.error_overflow)
        null -> null
    }

    val resultText = errorMessage ?: uiState.displayResult
    val resultFontSize = when {
        errorMessage != null -> 24.sp
        resultText.length <= 8 -> 50.sp
        resultText.length <= 11 -> 42.sp
        resultText.length <= 15 -> 34.sp
        else -> 28.sp
    }

    val exprFontSize = when {
        shownExpression.length <= 16 -> 24.sp
        shownExpression.length <= 24 -> 20.sp
        else -> 17.sp
    }

    LaunchedEffect(shownExpression) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }

    LaunchedEffect(resultText) {
        resultScroll.scrollTo(resultScroll.maxValue)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.displayBg,
        border = BorderStroke(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                listOf(
                    colors.displayBorder,
                    colors.displayBorder.copy(alpha = 0.55f),
                    if (colors.isDark) colors.purpleAccent.copy(alpha = 0.45f) else colors.displayBorder,
                )
            ),
        ),
        shadowElevation = if (colors.isDark) 8.dp else 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("calculator_display_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.displayBg,
                            colors.displayBg.copy(alpha = 0.96f),
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top subtle status pills (DEG/RAD + SCI)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniStatusPill(
                    text = if (uiState.angleMode == AngleMode.DEG) "DEG" else "RAD",
                    active = true,
                    accent = if (uiState.angleMode == AngleMode.DEG) colors.blueOp else colors.purpleAccent,
                    onClick = onToggleAngleMode,
                    testTag = "display_angle_pill",
                )
                Spacer(modifier = Modifier.width(6.dp))
                MiniStatusPill(
                    text = "SCI",
                    active = uiState.scientificNotation,
                    accent = colors.cyanHighlight,
                    onClick = onToggleSciNotation,
                    testTag = "display_sci_pill",
                )
            }

            // Expression row (scrollable horizontally)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = shownExpression.ifEmpty { " " },
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = exprFontSize,
                    color = colors.expressionText.copy(
                        alpha = if (uiState.justEvaluated) 0.85f else 0.92f
                    ),
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.End,
                    modifier = Modifier.testTag("display_expression"),
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Main bold result row (tap to copy!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        onClick = onCopyResult,
                        indication = ripple(bounded = true, color = colors.cyanHighlight),
                        interactionSource = androidx.compose.runtime.remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        },
                    )
                    .horizontalScroll(resultScroll),
                contentAlignment = Alignment.CenterEnd,
            ) {
                AnimatedContent(
                    targetState = resultText,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "result_anim",
                ) { target ->
                    Text(
                        text = target,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = resultFontSize,
                        color = if (errorMessage != null) colors.errorText else colors.resultText,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        textAlign = TextAlign.End,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.testTag("display_result"),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatusPill(
    text: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = PoranTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (active) accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                else colors.keyAltBg.copy(alpha = 0.5f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Text(
            text = text,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (active) accent else colors.mutedText,
            letterSpacing = 0.6.sp,
        )
    }
}
