package com.sepfol.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.sepfol.app.data.preferences.LiquidColor
import com.sepfol.app.data.preferences.SepFolTheme as ThemeEnum
import com.sepfol.app.data.preferences.ThemeMode

data class SepFolColors(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val glassHoverActive: Color,
    val liquidGlow: Color,
    val isDark: Boolean,
    val isAmoled: Boolean,
    val success: Color = StatusSuccess,
    val warning: Color = StatusWarning,
    val error: Color = StatusError,
    val info: Color = StatusInfo
)

val LocalSepFolColors = staticCompositionLocalOf<SepFolColors> {
    error("No SepFolColors provided")
}

val LocalSepFolTypography = staticCompositionLocalOf<SepFolTypography> {
    SepFolTypography()
}

val LocalSepFolDimensions = staticCompositionLocalOf<SepFolDimensions> {
    SepFolDimensions()
}

val LocalSepFolShapes = staticCompositionLocalOf<SepFolShapes> {
    SepFolShapes()
}

object SepFolTheme {
    val colors: SepFolColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSepFolColors.current

    val typography: SepFolTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalSepFolTypography.current

    val dimensions: SepFolDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalSepFolDimensions.current

    val shapes: SepFolShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalSepFolShapes.current
}

fun resolveLiquidColor(liquidColor: LiquidColor): Color {
    return when (liquidColor) {
        LiquidColor.VIOLET -> LiquidViolet
        LiquidColor.DEFAULT -> LiquidDefault
        LiquidColor.CYAN -> LiquidCyan
        LiquidColor.ROSE -> LiquidRose
        LiquidColor.EMERALD -> LiquidEmerald
        LiquidColor.AMBER -> LiquidAmber
    }
}

fun buildSepFolColors(
    theme: ThemeEnum,
    liquidColor: LiquidColor,
    isDark: Boolean
): SepFolColors {
    val liquidGlow = resolveLiquidColor(liquidColor)

    if (theme == ThemeEnum.AMOLED && isDark) {
        return SepFolColors(
            primary = AmoledPrimary,
            secondary = AmoledSecondary,
            accent = AmoledAccent,
            background = AmoledBackground,
            surface = AmoledSurface,
            surfaceElevated = Color(0xFF0F0F0F),
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            textMuted = TextMutedDark,
            glassFill = Color(0x0DFFFFFF),
            glassBorder = Color(0x1AFFFFFF),
            glassHoverActive = liquidGlow.copy(alpha = 0.35f),
            liquidGlow = liquidGlow,
            isDark = true,
            isAmoled = true
        )
    }

    val (primary, secondary, accent, surfaceDark, surfaceLight) = when (theme) {
        ThemeEnum.INDIGO -> Tuple5(IndigoPrimary, IndigoSecondary, IndigoAccent, IndigoSurfaceDark, IndigoSurfaceLight)
        ThemeEnum.CRIMSON -> Tuple5(CrimsonPrimary, CrimsonSecondary, CrimsonAccent, CrimsonSurfaceDark, CrimsonSurfaceLight)
        ThemeEnum.EMERALD -> Tuple5(EmeraldPrimary, EmeraldSecondary, EmeraldAccent, EmeraldSurfaceDark, EmeraldSurfaceLight)
        ThemeEnum.CYBER -> Tuple5(CyberPrimary, CyberSecondary, CyberAccent, CyberSurfaceDark, CyberSurfaceLight)
        ThemeEnum.GOLD -> Tuple5(GoldPrimary, GoldSecondary, GoldAccent, GoldSurfaceDark, GoldSurfaceLight)
        ThemeEnum.AMOLED -> Tuple5(IndigoPrimary, IndigoSecondary, IndigoAccent, IndigoSurfaceDark, IndigoSurfaceLight)
    }

    return if (isDark) {
        SepFolColors(
            primary = primary,
            secondary = secondary,
            accent = accent,
            background = CanvasDark,
            surface = surfaceDark,
            surfaceElevated = SurfaceDarkElevated,
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            textMuted = TextMutedDark,
            glassFill = GlassCardFillDark,
            glassBorder = GlassCardBorderDark,
            glassHoverActive = liquidGlow.copy(alpha = 0.35f),
            liquidGlow = liquidGlow,
            isDark = true,
            isAmoled = false
        )
    } else {
        SepFolColors(
            primary = primary,
            secondary = secondary,
            accent = accent,
            background = CanvasLight,
            surface = surfaceLight,
            surfaceElevated = SurfaceLightElevated,
            textPrimary = TextPrimaryLight,
            textSecondary = TextSecondaryLight,
            textMuted = TextMutedLight,
            glassFill = GlassCardFillLight,
            glassBorder = GlassCardBorderLight,
            glassHoverActive = liquidGlow.copy(alpha = 0.25f),
            liquidGlow = liquidGlow,
            isDark = false,
            isAmoled = false
        )
    }
}

private data class Tuple5<A, B, C, D, E>(
    val a: A,
    val b: B,
    val c: C,
    val d: D,
    val e: E
)

fun SepFolColors.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = accent,
            background = background,
            surface = surface,
            surfaceVariant = surfaceElevated,
            onPrimary = if (isAmoled) Color.Black else Color.White,
            onSecondary = Color.White,
            onTertiary = Color.White,
            onBackground = textPrimary,
            onSurface = textPrimary,
            onSurfaceVariant = textSecondary,
            error = error,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = accent,
            background = background,
            surface = surface,
            surfaceVariant = surfaceElevated,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.White,
            onBackground = textPrimary,
            onSurface = textPrimary,
            onSurfaceVariant = textSecondary,
            error = error,
            onError = Color.White
        )
    }
}

@Composable
fun SepFolTheme(
    theme: ThemeEnum = ThemeEnum.INDIGO,
    liquidColor: LiquidColor = LiquidColor.VIOLET,
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemDark
    }

    val sepfolColors = buildSepFolColors(theme, liquidColor, isDark)
    val materialColorScheme = sepfolColors.toMaterialColorScheme()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = sepfolColors.background.toArgb()
                window.navigationBarColor = sepfolColors.background.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalSepFolColors provides sepfolColors,
        LocalSepFolTypography provides SepFolTypography(),
        LocalSepFolDimensions provides SepFolDimensions(),
        LocalSepFolShapes provides SepFolShapes()
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
