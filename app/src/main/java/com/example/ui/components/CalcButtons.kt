package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PoranTheme

enum class CalcKeyStyle {
    NUMBER,
    SCIENTIFIC,
    ACTION_SUBTLE,
    OPERATOR_BLUE,
    OPERATOR_ORANGE,
    CLEAR_RED,
    ACCENT_PURPLE,
    EQUAL_GREEN,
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
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "calc_key_scale",
    )

    val shape = RoundedCornerShape(cornerRadius)

    val backgroundBrush: Brush = when (style) {
        CalcKeyStyle.NUMBER -> Brush.verticalGradient(
            listOf(colors.keyAltBg, colors.keyBg)
        )

        CalcKeyStyle.SCIENTIFIC -> if (isActiveToggle) {
            Brush.verticalGradient(listOf(colors.purpleAccent.copy(alpha = 0.36f), colors.purpleAccentEnd.copy(alpha = 0.25f)))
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

        CalcKeyStyle.EQUAL_GREEN -> Brush.verticalGradient(
            listOf(colors.greenEqual, colors.greenEqualEnd)
        )
    }

    val borderStroke: BorderStroke? = when (style) {
        CalcKeyStyle.NUMBER, CalcKeyStyle.ACTION_SUBTLE -> BorderStroke(1.dp, colors.keyBorder)
        CalcKeyStyle.SCIENTIFIC -> BorderStroke(
            width = if (isActiveToggle) 1.5.dp else 1.dp,
            color = if (isActiveToggle) colors.purpleAccent else colors.keyBorder,
        )

        CalcKeyStyle.OPERATOR_BLUE -> BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        CalcKeyStyle.OPERATOR_ORANGE -> BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        CalcKeyStyle.CLEAR_RED -> BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        CalcKeyStyle.ACCENT_PURPLE -> BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
        CalcKeyStyle.EQUAL_GREEN -> BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    }

    val textColor = when (style) {
        CalcKeyStyle.NUMBER -> colors.keyText
        CalcKeyStyle.SCIENTIFIC -> if (isActiveToggle && !colors.isDark) colors.purpleAccentEnd else colors.keyText
        CalcKeyStyle.ACTION_SUBTLE -> colors.keyText
        CalcKeyStyle.OPERATOR_BLUE,
        CalcKeyStyle.OPERATOR_ORANGE,
        CalcKeyStyle.CLEAR_RED,
        CalcKeyStyle.ACCENT_PURPLE,
        CalcKeyStyle.EQUAL_GREEN,
        -> Color.White
    }

    val rippleColor = when (style) {
        CalcKeyStyle.NUMBER, CalcKeyStyle.SCIENTIFIC, CalcKeyStyle.ACTION_SUBTLE ->
            if (colors.isDark) Color.White else colors.blueOp
        else -> Color.White
    }

    val shadowElev = when {
        !colors.isDark && style == CalcKeyStyle.NUMBER -> 2.dp
        style == CalcKeyStyle.EQUAL_GREEN || style == CalcKeyStyle.ACCENT_PURPLE -> 6.dp
        style == CalcKeyStyle.OPERATOR_BLUE || style == CalcKeyStyle.OPERATOR_ORANGE || style == CalcKeyStyle.CLEAR_RED -> 4.dp
        else -> 0.dp
    }

    Surface(
        shape = shape,
        border = borderStroke,
        color = Color.Transparent,
        shadowElevation = shadowElev,
        modifier = modifier
            .scale(scale)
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
                    indication = ripple(bounded = true, color = rippleColor),
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onClick()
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
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "pill_scale",
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.keyAltBg.copy(alpha = if (colors.isDark) 0.72f else 0.92f),
        border = BorderStroke(1.dp, colors.keyBorder.copy(alpha = 0.8f)),
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = textColor),
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onClick()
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
            )
        }
    }
}
