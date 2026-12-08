package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PiLampExtendedColors(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbAccent: Color,
    val gridDot: Color,
    val lampOnSpecular: Color,
    val lampOnStart: Color,
    val lampOnEnd: Color,
    val lampOnRichEdge: Color,
    val lampOnGlow: Color,
    val lampOnBorderTop: Color,
    val lampOnBorderBottom: Color,
    val lampOnContent: Color,
    val lampOnSubtle: Color,
    val lampOnBadgeBg: Color,
    val lampOnRay: Color,
    val ambientGlowTint: Color,
    val lampOffTop: Color,
    val lampOffBottom: Color,
    val lampOffBorderTop: Color,
    val lampOffBorderBottom: Color,
    val lampOffIcon: Color,
    val lampOffIconBgTop: Color,
    val lampOffIconBgBottom: Color,
    val switchSlotOff: Color,
    val cardShadow: Color,
    val masterActiveStart: Color,
    val masterActiveEnd: Color,
    val masterActiveBorder: Color,
    val statusConnected: Color,
    val statusConnectedBg: Color,
    val statusConnecting: Color,
    val statusConnectingBg: Color,
    val statusDisconnected: Color,
    val statusDisconnectedBg: Color,
    val safetyBg: Color,
    val safetyBorder: Color,
    val safetyText: Color,
    val codeBg: Color,
    val codeText: Color,
)

private val LightExtendedColors = PiLampExtendedColors(
    bgTop = LightBgTop,
    bgMid = LightBgMid,
    bgBottom = LightBgBottom,
    orbPrimary = LightOrbPrimary,
    orbSecondary = LightOrbSecondary,
    orbAccent = LightOrbAccent,
    gridDot = LightGridDot,
    lampOnSpecular = AmberSpecular,
    lampOnStart = AmberLight,
    lampOnEnd = AmberDeep,
    lampOnRichEdge = AmberRichEdge,
    lampOnGlow = AmberGlowLight,
    lampOnBorderTop = AmberBorderTop,
    lampOnBorderBottom = AmberBorderBottom,
    lampOnContent = AmberOnContent,
    lampOnSubtle = AmberOnSubtle,
    lampOnBadgeBg = AmberOnBadgeBg,
    lampOnRay = AmberRayColor,
    ambientGlowTint = AmberAmbientTintLight,
    lampOffTop = LightCardOffTop,
    lampOffBottom = LightCardOffBottom,
    lampOffBorderTop = LightCardOffBorderTop,
    lampOffBorderBottom = LightCardOffBorderBottom,
    lampOffIcon = LightIconOff,
    lampOffIconBgTop = LightIconOffBgTop,
    lampOffIconBgBottom = LightIconOffBgBottom,
    switchSlotOff = LightSwitchSlot,
    cardShadow = LightShadow,
    masterActiveStart = MasterActiveStartLight,
    masterActiveEnd = MasterActiveEndLight,
    masterActiveBorder = MasterActiveBorderLight,
    statusConnected = StatusConnected,
    statusConnectedBg = StatusConnectedBgLight,
    statusConnecting = StatusConnecting,
    statusConnectingBg = StatusConnectingBgLight,
    statusDisconnected = StatusDisconnected,
    statusDisconnectedBg = StatusDisconnectedBgLight,
    safetyBg = SafetyBgLight,
    safetyBorder = SafetyBorderLight,
    safetyText = SafetyTextLight,
    codeBg = CodeBgLight,
    codeText = CodeText,
)

private val DarkExtendedColors = PiLampExtendedColors(
    bgTop = DarkBgTop,
    bgMid = DarkBgMid,
    bgBottom = DarkBgBottom,
    orbPrimary = DarkOrbPrimary,
    orbSecondary = DarkOrbSecondary,
    orbAccent = DarkOrbAccent,
    gridDot = DarkGridDot,
    lampOnSpecular = AmberSpecular,
    lampOnStart = AmberLight,
    lampOnEnd = AmberDeep,
    lampOnRichEdge = AmberRichEdge,
    lampOnGlow = AmberGlowDark,
    lampOnBorderTop = AmberBorderTop,
    lampOnBorderBottom = AmberBorderBottom,
    lampOnContent = AmberOnContent,
    lampOnSubtle = AmberOnSubtle,
    lampOnBadgeBg = AmberOnBadgeBg,
    lampOnRay = AmberRayColor,
    ambientGlowTint = AmberAmbientTintDark,
    lampOffTop = DarkCardOffTop,
    lampOffBottom = DarkCardOffBottom,
    lampOffBorderTop = DarkCardOffBorderTop,
    lampOffBorderBottom = DarkCardOffBorderBottom,
    lampOffIcon = DarkIconOff,
    lampOffIconBgTop = DarkIconOffBgTop,
    lampOffIconBgBottom = DarkIconOffBgBottom,
    switchSlotOff = DarkSwitchSlot,
    cardShadow = DarkShadow,
    masterActiveStart = MasterActiveStartDark,
    masterActiveEnd = MasterActiveEndDark,
    masterActiveBorder = MasterActiveBorderDark,
    statusConnected = StatusConnected,
    statusConnectedBg = StatusConnectedBgDark,
    statusConnecting = StatusConnecting,
    statusConnectingBg = StatusConnectingBgDark,
    statusDisconnected = StatusDisconnected,
    statusDisconnectedBg = StatusDisconnectedBgDark,
    safetyBg = SafetyBgDark,
    safetyBorder = SafetyBorderDark,
    safetyText = SafetyTextDark,
    codeBg = CodeBgDark,
    codeText = CodeText,
)

private val LightColorScheme = lightColorScheme(
    primary = AmberDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECCE),
    onPrimaryContainer = Color(0xFF4A2500),
    secondary = LightTextSecondary,
    onSecondary = Color.White,
    background = LightBgMid,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSubtle,
    onSurfaceVariant = LightTextSecondary,
    outline = LightCardOffBorderBottom,
    error = StatusDisconnected,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = AmberLight,
    onPrimary = Color(0xFF281600),
    primaryContainer = Color(0xFF4B2B00),
    onPrimaryContainer = Color(0xFFFFE0A6),
    secondary = DarkTextSecondary,
    onSecondary = DarkBgTop,
    background = DarkBgTop,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardOffBorderTop,
    error = StatusDisconnected,
    onError = Color.White,
)

val LocalPiLampColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun PiLampTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPiLampColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PiLampTypography,
            content = content,
        )
    }
}
