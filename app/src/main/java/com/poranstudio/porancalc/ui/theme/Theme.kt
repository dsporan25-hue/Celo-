package com.poranstudio.porancalc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PoranColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val displayBg: Color,
    val displayBorder: Color,
    val displayGlow: Color,
    val switcherTrack: Color,
    val switcherBorder: Color,
    val keyBg: Color,
    val keyAltBg: Color,
    val keyBorder: Color,
    val keyText: Color,
    val keySubText: Color,
    val brandPoran: Color,
    val brandCalc: Color,
    val expressionText: Color,
    val resultText: Color,
    val mutedText: Color,
    val blueOp: Color,
    val blueOpEnd: Color,
    val purpleAccent: Color,
    val purpleAccentEnd: Color,
    val orangeOp: Color,
    val orangeOpEnd: Color,
    val redClear: Color,
    val redClearEnd: Color,
    val greenEqual: Color,
    val greenEqualEnd: Color,
    val equalBlueStart: Color,
    val equalCyanEnd: Color,
    val equalBorder: Color,
    val cyanHighlight: Color,
    val sheetBg: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val errorText: Color,
)

private val DarkPoranColors = PoranColors(
    isDark = true,
    bgTop = NavyBgDeep,
    bgBottom = NavyBgBottom,
    displayBg = NavyDisplayBg,
    displayBorder = NavyDisplayBorder,
    displayGlow = Color(0x333B82F6),
    switcherTrack = NavySwitcherTrack,
    switcherBorder = Color(0xFF25345F),
    keyBg = NavyKey,
    keyAltBg = NavyKeyAlt,
    keyBorder = NavyKeyBorder,
    keyText = Color.White,
    keySubText = Color(0xFFCBD5E1),
    brandPoran = Color.White,
    brandCalc = BrandGold,
    expressionText = Color(0xFFDCE6FA),
    resultText = Color.White,
    mutedText = Color(0xFF94A3B8),
    blueOp = ElectricBlue,
    blueOpEnd = ElectricBlueDark,
    purpleAccent = NeonPurpleLight,
    purpleAccentEnd = NeonPurple,
    orangeOp = ActionOrange,
    orangeOpEnd = ActionOrangeDark,
    redClear = ActionRed,
    redClearEnd = ActionRedDark,
    greenEqual = ActionGreen,
    greenEqualEnd = ActionGreenDark,
    equalBlueStart = EqualBlueStart,
    equalCyanEnd = EqualCyanEnd,
    equalBorder = EqualCyanBorder,
    cyanHighlight = NeonCyan,
    sheetBg = Color(0xFF0D1530),
    cardBg = Color(0xFF141F40),
    cardBorder = Color(0xFF263560),
    errorText = Color(0xFFFF6B81),
)

private val LightPoranColors = PoranColors(
    isDark = false,
    bgTop = LightBgTop,
    bgBottom = LightBgBottom,
    displayBg = LightDisplayBg,
    displayBorder = LightDisplayBorder,
    displayGlow = Color(0x1A2563EB),
    switcherTrack = LightSwitcherTrack,
    switcherBorder = Color(0xFFC7D2FE),
    keyBg = LightKey,
    keyAltBg = LightKeyAlt,
    keyBorder = LightKeyBorder,
    keyText = LightTextPrimary,
    keySubText = LightTextSecondary,
    brandPoran = Color(0xFF0B1536),
    brandCalc = LightBrandGold,
    expressionText = Color(0xFF475569),
    resultText = Color(0xFF0F172A),
    mutedText = Color(0xFF64748B),
    blueOp = ElectricBlue,
    blueOpEnd = ElectricBlueDark,
    purpleAccent = NeonPurpleLight,
    purpleAccentEnd = NeonPurple,
    orangeOp = ActionOrange,
    orangeOpEnd = ActionOrangeDark,
    redClear = ActionRed,
    redClearEnd = ActionRedDark,
    greenEqual = ActionGreen,
    greenEqualEnd = ActionGreenDark,
    equalBlueStart = EqualBlueStart,
    equalCyanEnd = EqualCyanEnd,
    equalBorder = Color(0x8838BDF8),
    cyanHighlight = Color(0xFF0284C7),
    sheetBg = Color(0xFFF8FAFF),
    cardBg = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFDAE4F5),
    errorText = Color(0xFFDC2626),
)

val LocalPoranColors = staticCompositionLocalOf { DarkPoranColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    secondary = NeonPurpleLight,
    onSecondary = Color.White,
    tertiary = BrandGold,
    onTertiary = Color(0xFF060B1E),
    background = NavyBgDeep,
    onBackground = Color.White,
    surface = NavySurface,
    onSurface = Color.White,
    surfaceVariant = NavyKey,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = NavyKeyBorder,
    error = Color(0xFFFF6B81),
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    secondary = NeonPurple,
    onSecondary = Color.White,
    tertiary = LightBrandGold,
    onTertiary = Color.White,
    background = LightBgTop,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightKeyAlt,
    onSurfaceVariant = LightTextSecondary,
    outline = LightKeyBorder,
    error = Color(0xFFDC2626),
)

@Composable
fun PoranCalcTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val poranColors = if (darkTheme) DarkPoranColors else LightPoranColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalPoranColors provides poranColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

object PoranTheme {
    val colors: PoranColors
        @Composable get() = LocalPoranColors.current
}
