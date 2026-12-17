package com.jihoo125.xfcelauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.data.model.GtkThemePreset

@Immutable
data class XfceColors(
    val isDark: Boolean,
    val panelBg: Color,
    val panelBorder: Color,
    val panelFg: Color,
    val panelFgMuted: Color,
    val panelActiveBg: Color,
    val windowBg: Color,
    val windowSurface: Color,
    val windowSidebarBg: Color,
    val windowTitleBarBg: Color,
    val windowTitleBarFg: Color,
    val windowBorder: Color,
    val windowDivider: Color,
    val menuBg: Color,
    val menuBorder: Color,
    val inputBg: Color,
    val inputBorder: Color,
    val buttonBg: Color,
    val buttonHoverBg: Color,
    val buttonBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentFg: Color,
    val selectionBg: Color,
    val desktopLabelFg: Color,
    val desktopLabelShadow: Color,
    val cornerRadius: Dp
)

val LocalXfceColors = staticCompositionLocalOf {
    buildXfceColors(GtkThemePreset.GREYBIRD_LIGHT, false, Color(0xFF3584E4))
}

val AccentPresets: List<Pair<String, Long>> = listOf(
    "XFCE Blue" to 0xFF3584E4L,
    "Greybird Sky" to 0xFF398EE7L,
    "Mint Green" to 0xFF2EC27EL,
    "Debian Red" to 0xFFC01C28L,
    "Ubuntu Amber" to 0xFFE66100L,
    "Fedora Purple" to 0xFF7752B5L,
    "Slate Teal" to 0xFF218693L
)

fun buildXfceColors(
    preset: GtkThemePreset,
    darkModeOverride: Boolean,
    accent: Color
): XfceColors {
    val effectivePreset = when {
        darkModeOverride && !preset.isDark -> when (preset) {
            GtkThemePreset.ADWAITA_LIGHT -> GtkThemePreset.ADWAITA_DARK
            GtkThemePreset.XFCE_CLASSIC -> GtkThemePreset.XFCE_DUSK
            else -> GtkThemePreset.GREYBIRD_DARK
        }
        else -> preset
    }

    return when (effectivePreset) {
        GtkThemePreset.GREYBIRD_LIGHT -> XfceColors(
            isDark = false,
            panelBg = Color(0xFF2B3038),
            panelBorder = Color(0xFF1A1E24),
            panelFg = Color(0xFFECEFF4),
            panelFgMuted = Color(0xFFB4BDC8),
            panelActiveBg = Color(0xFF3E4552),
            windowBg = Color(0xFFE8E8E8),
            windowSurface = Color(0xFFF6F6F6),
            windowSidebarBg = Color(0xFFDEDEDE),
            windowTitleBarBg = Color(0xFFCFD2D6),
            windowTitleBarFg = Color(0xFF22252A),
            windowBorder = Color(0xFF8C9197),
            windowDivider = Color(0xFFC5C8CC),
            menuBg = Color(0xFFECECEC),
            menuBorder = Color(0xFF9EA3A9),
            inputBg = Color(0xFFFFFFFF),
            inputBorder = Color(0xFFAFB4BA),
            buttonBg = Color(0xFFE3E4E6),
            buttonHoverBg = Color(0xFFD5D7DA),
            buttonBorder = Color(0xFFA7ACB2),
            textPrimary = Color(0xFF1F2328),
            textSecondary = Color(0xFF565C64),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.22f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xCC000000),
            cornerRadius = 3.dp
        )

        GtkThemePreset.GREYBIRD_DARK -> XfceColors(
            isDark = true,
            panelBg = Color(0xFF1D2127),
            panelBorder = Color(0xFF111418),
            panelFg = Color(0xFFE6EAF0),
            panelFgMuted = Color(0xFF9CA5B0),
            panelActiveBg = Color(0xFF323944),
            windowBg = Color(0xFF282C33),
            windowSurface = Color(0xFF21252B),
            windowSidebarBg = Color(0xFF23272E),
            windowTitleBarBg = Color(0xFF1F2329),
            windowTitleBarFg = Color(0xFFE4E8EE),
            windowBorder = Color(0xFF14171C),
            windowDivider = Color(0xFF393F4A),
            menuBg = Color(0xFF2A2E36),
            menuBorder = Color(0xFF171A20),
            inputBg = Color(0xFF1C2026),
            inputBorder = Color(0xFF444B58),
            buttonBg = Color(0xFF343A44),
            buttonHoverBg = Color(0xFF3F4652),
            buttonBorder = Color(0xFF4B5362),
            textPrimary = Color(0xFFE6EAF0),
            textSecondary = Color(0xFFA3ACB8),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.30f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xDD000000),
            cornerRadius = 3.dp
        )

        GtkThemePreset.ADWAITA_LIGHT -> XfceColors(
            isDark = false,
            panelBg = Color(0xFF242424),
            panelBorder = Color(0xFF121212),
            panelFg = Color(0xFFF6F5F4),
            panelFgMuted = Color(0xFFB8B8B8),
            panelActiveBg = Color(0xFF3B3B3B),
            windowBg = Color(0xFFF6F5F4),
            windowSurface = Color(0xFFFFFFFF),
            windowSidebarBg = Color(0xFFEBEAE8),
            windowTitleBarBg = Color(0xFFE1DFDD),
            windowTitleBarFg = Color(0xFF2E3436),
            windowBorder = Color(0xFFB5B2AD),
            windowDivider = Color(0xFFD5D3CF),
            menuBg = Color(0xFFF6F5F4),
            menuBorder = Color(0xFFB5B2AD),
            inputBg = Color(0xFFFFFFFF),
            inputBorder = Color(0xFFC0BFBC),
            buttonBg = Color(0xFFECEBE9),
            buttonHoverBg = Color(0xFFDFDDD9),
            buttonBorder = Color(0xFFC0BFBC),
            textPrimary = Color(0xFF2E3436),
            textSecondary = Color(0xFF5E5C64),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.20f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xCC000000),
            cornerRadius = 4.dp
        )

        GtkThemePreset.ADWAITA_DARK -> XfceColors(
            isDark = true,
            panelBg = Color(0xFF1E1E1E),
            panelBorder = Color(0xFF0E0E0E),
            panelFg = Color(0xFFF2F2F2),
            panelFgMuted = Color(0xFFA6A6A6),
            panelActiveBg = Color(0xFF363636),
            windowBg = Color(0xFF303030),
            windowSurface = Color(0xFF242424),
            windowSidebarBg = Color(0xFF2A2A2A),
            windowTitleBarBg = Color(0xFF262626),
            windowTitleBarFg = Color(0xFFEEEEEC),
            windowBorder = Color(0xFF161616),
            windowDivider = Color(0xFF424242),
            menuBg = Color(0xFF2E2E2E),
            menuBorder = Color(0xFF191919),
            inputBg = Color(0xFF1F1F1F),
            inputBorder = Color(0xFF4C4C4C),
            buttonBg = Color(0xFF3A3A3A),
            buttonHoverBg = Color(0xFF464646),
            buttonBorder = Color(0xFF525252),
            textPrimary = Color(0xFFEEEEEC),
            textSecondary = Color(0xFFAAAAAA),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.30f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xDD000000),
            cornerRadius = 4.dp
        )

        GtkThemePreset.XFCE_CLASSIC -> XfceColors(
            isDark = false,
            panelBg = Color(0xFF343A42),
            panelBorder = Color(0xFF1E2228),
            panelFg = Color(0xFFF0F0EE),
            panelFgMuted = Color(0xFFB5BAC0),
            panelActiveBg = Color(0xFF4A5360),
            windowBg = Color(0xFFDCDAD5),
            windowSurface = Color(0xFFEEECE8),
            windowSidebarBg = Color(0xFFD0CEC8),
            windowTitleBarBg = Color(0xFF4A6984),
            windowTitleBarFg = Color(0xFFFFFFFF),
            windowBorder = Color(0xFF6E6D68),
            windowDivider = Color(0xFFB5B2AA),
            menuBg = Color(0xFFDCDAD5),
            menuBorder = Color(0xFF7B7974),
            inputBg = Color(0xFFFFFFFF),
            inputBorder = Color(0xFF8C8A84),
            buttonBg = Color(0xFFD5D2CB),
            buttonHoverBg = Color(0xFFC7C4BC),
            buttonBorder = Color(0xFF88857E),
            textPrimary = Color(0xFF1A1A1A),
            textSecondary = Color(0xFF4D4C48),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.25f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xCC000000),
            cornerRadius = 1.dp
        )

        GtkThemePreset.XFCE_DUSK -> XfceColors(
            isDark = true,
            panelBg = Color(0xFF232732),
            panelBorder = Color(0xFF151820),
            panelFg = Color(0xFFD3DAE3),
            panelFgMuted = Color(0xFF8C96A8),
            panelActiveBg = Color(0xFF383E4F),
            windowBg = Color(0xFF2F343F),
            windowSurface = Color(0xFF262A33),
            windowSidebarBg = Color(0xFF2B303B),
            windowTitleBarBg = Color(0xFF262B35),
            windowTitleBarFg = Color(0xFFD3DAE3),
            windowBorder = Color(0xFF1B1E26),
            windowDivider = Color(0xFF404656),
            menuBg = Color(0xFF2F343F),
            menuBorder = Color(0xFF1D2029),
            inputBg = Color(0xFF22262F),
            inputBorder = Color(0xFF474E5F),
            buttonBg = Color(0xFF3B4150),
            buttonHoverBg = Color(0xFF454C5E),
            buttonBorder = Color(0xFF525A6E),
            textPrimary = Color(0xFFD3DAE3),
            textSecondary = Color(0xFF949EB0),
            accent = accent,
            accentFg = Color(0xFFFFFFFF),
            selectionBg = accent.copy(alpha = 0.30f),
            desktopLabelFg = Color(0xFFFFFFFF),
            desktopLabelShadow = Color(0xDD000000),
            cornerRadius = 2.dp
        )
    }
}

private val XfceTypography = Typography(
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 12.sp
    )
)

@Composable
fun XfceTheme(
    preset: GtkThemePreset,
    darkModeOverride: Boolean,
    accentColorArgb: Long,
    content: @Composable () -> Unit
) {
    val accent = Color(accentColorArgb.toInt())
    val xfceColors = buildXfceColors(preset, darkModeOverride, accent)
    val m3Scheme = if (xfceColors.isDark) {
        darkColorScheme(
            primary = xfceColors.accent,
            onPrimary = xfceColors.accentFg,
            background = xfceColors.windowBg,
            onBackground = xfceColors.textPrimary,
            surface = xfceColors.windowSurface,
            onSurface = xfceColors.textPrimary,
            outline = xfceColors.windowBorder
        )
    } else {
        lightColorScheme(
            primary = xfceColors.accent,
            onPrimary = xfceColors.accentFg,
            background = xfceColors.windowBg,
            onBackground = xfceColors.textPrimary,
            surface = xfceColors.windowSurface,
            onSurface = xfceColors.textPrimary,
            outline = xfceColors.windowBorder
        )
    }

    CompositionLocalProvider(LocalXfceColors provides xfceColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = XfceTypography,
            content = content
        )
    }
}
