package com.poranstudio.porancalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poranstudio.porancalc.ui.theme.OutfitFontFamily
import com.poranstudio.porancalc.ui.theme.PoranTheme

enum class CalcKeyStyle {
    NUMBER,
    SCIENTIFIC,
    ACTION_SUBTLE,
    OPERATOR_BLUE,
    OPERATOR_ORANGE,
    CLEAR_RED,
    ACCENT_PURPLE,
    EQUAL_BLUE_CYAN,
}

@Composable
fun CalcKeyButton(
    label: String,
    style: CalcKeyStyle,
    hapticsEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = null,
    fontSize: TextUnit = 24.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    cornerRadius: Dp = 18.dp,
    isActiveToggle: Boolean = false,
    showUnderlineWhenActive: Boolean = false,
    icon: ImageVector? = null,
    iconSize: Dp = 18.dp,
) {
    val colors = PoranTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val backgroundBrush = remember(style, colors, isActiveToggle) {
        when (style) {
            CalcKeyStyle.NUMBER -> Brush.verticalGradient(
                listOf(colors.keyAltBg, colors.keyBg)
            )

            CalcKeyStyle.SCIENTIFIC -> if (isActiveToggle) {
                Brush.verticalGradient(
                    listOf(
                        colors.purpleAccent.copy(alpha = 0.36f),
                        colors.purpleAccentEnd.copy(alpha = 0.25f),
                    )
                )
            } else {
                Brush.verticalGradient(listOf(colors.keyAltBg.copy(alpha = 0.95f), colors.keyBg))
            }

            CalcKeyStyle.ACTION_SUBTLE -> Brush.verticalGradient(
                listOf(colors.keyAltBg.copy(alpha = 0.85f), colors.keyBg.copy(alpha = 0.95f))
            )

            CalcKeyStyle.OPERATOR_BLUE -> Brush.verticalGradient(
                listOf(colors.blueOp, colors.blueOpEnd)
            )

            CalcKeyStyle.OPERATOR_ORANGE -> Brush.verticalGradient(
                listOf(colors.orangeOp, colors.orangeOpEnd)
            )

            CalcKeyStyle.CLEAR_RED -> Brush.verticalGradient(
                listOf(colors.redClear, colors.redClearEnd)
            )

            CalcKeyStyle.ACCENT_PURPLE -> Brush.verticalGradient(
                listOf(colors.purpleAccent, colors.purpleAccentEnd)
            )

            CalcKeyStyle.EQUAL_BLUE_CYAN -> Brush.verticalGradient(
                listOf(colors.equalCyanEnd, colors.equalBlueStart, colors.equalCyanEnd.copy(alpha = 0.92f))
            )
        }
    }

    val borderStroke = remember(style, colors, isActiveToggle) {
        when (style) {
            CalcKeyStyle.NUMBER, CalcKeyStyle.ACTION_SUBTLE -> BorderStroke(1.dp, colors.keyBorder)
            CalcKeyStyle.SCIENTIFIC -> BorderStroke(
                width = if (isActiveToggle) 1.5.dp else 1.dp,
                color = if (isActiveToggle) colors.purpleAccent else colors.keyBorder,
            )

            CalcKeyStyle.OPERATOR_BLUE,
            CalcKeyStyle.OPERATOR_ORANGE,
            CalcKeyStyle.CLEAR_RED,
            -> BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))

            CalcKeyStyle.ACCENT_PURPLE -> BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            CalcKeyStyle.EQUAL_BLUE_CYAN -> BorderStroke(1.5.dp, colors.equalBorder)
        }
    }

    val textColor = when (style) {
        CalcKeyStyle.NUMBER -> colors.keyText
        CalcKeyStyle.SCIENTIFIC -> if (isActiveToggle && !colors.isDark) colors.purpleAccentEnd else colors.keyText
        CalcKeyStyle.ACTION_SUBTLE -> colors.keyText
        CalcKeyStyle.OPERATOR_BLUE,
        CalcKeyStyle.OPERATOR_ORANGE,
        CalcKeyStyle.CLEAR_RED,
        CalcKeyStyle.ACCENT_PURPLE,
        CalcKeyStyle.EQUAL_BLUE_CYAN,
        -> Color.White
    }

    val rippleIndication = remember(style, colors.isDark, colors.blueOp) {
        val rippleColor = when (style) {
            CalcKeyStyle.NUMBER, CalcKeyStyle.SCIENTIFIC, CalcKeyStyle.ACTION_SUBTLE ->
                if (colors.isDark) Color.White else colors.blueOp
            else -> Color.White
        }
        ripple(bounded = true, color = rippleColor)
    }

    Surface(
        shape = shape,
        border = borderStroke,
        color = Color.Transparent,
        modifier = modifier
            .clip(shape)
            .semantics {
                if (contentDescriptionText != null) {
                    this.contentDescription = contentDescriptionText
                }
            }
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .clickable(
                    interactionSource = interactionSource,
                    indication = rippleIndication,
                    onClick = {
                        onClick()
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                )
                .padding(horizontal = 4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(iconSize),
                    )
                    if (label.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
                if (label.isNotEmpty()) {
                    Text(
                        text = label,
                        fontFamily = OutfitFontFamily,
                        fontWeight = fontWeight,
                        fontSize = fontSize,
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        textDecoration = if (isActiveToggle && showUnderlineWhenActive) {
                            TextDecoration.Underline
                        } else {
                            TextDecoration.None
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun CompactPillKey(
    label: String,
    textColor: Color,
    hapticsEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
) {
    val colors = PoranTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(14.dp) }
    val borderStroke = remember(colors.keyBorder) {
        BorderStroke(1.dp, colors.keyBorder.copy(alpha = 0.8f))
    }
    val bgColor = remember(colors.keyAltBg, colors.isDark) {
        colors.keyAltBg.copy(alpha = if (colors.isDark) 0.72f else 0.92f)
    }
    val rippleIndication = remember(textColor) {
        ripple(bounded = true, color = textColor)
    }

    Surface(
        shape = shape,
        color = bgColor,
        border = borderStroke,
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = rippleIndication,
                    onClick = {
                        onClick()
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                ),
        ) {
            Text(
                text = label,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontSize,
                color = textColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
