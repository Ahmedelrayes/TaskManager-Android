package com.taskmanager.pro.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.taskmanager.pro.data.AccentPreset
import com.taskmanager.pro.data.AppLanguage
import com.taskmanager.pro.data.ThemeMode
import com.taskmanager.pro.ui.i18n.ArabicStrings
import com.taskmanager.pro.ui.i18n.EnglishStrings
import com.taskmanager.pro.ui.i18n.LocalStrings
import java.util.Locale

data class ExtraColors(
    val isAmoled: Boolean = false,
    val isDark: Boolean = true,
    val accent: Color = Color(0xFFC4A4EB),
    val accentSecondary: Color = Color(0xFF5EEAD4),
    val cardBorder: Color = Color(0xFF332A3A),
    val railBackground: Color = Color(0xFF151018),
    val positive: Color = Color(0xFF4ADE80),
    val warning: Color = Color(0xFFFBBF24),
    val danger: Color = Color(0xFFF87171),
    val downloadColor: Color = Color(0xFF38BDF8),
    val uploadColor: Color = Color(0xFFF59E0B),
    val mutedText: Color = Color(0xFF9F96A6),
    val chartGrid: Color = Color(0x28FFFFFF)
)

val LocalExtraColors = compositionLocalOf { ExtraColors() }

fun accentPrimaryColor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.VIOLET -> Color(0xFFC4A4EB)
    AccentPreset.CYAN -> Color(0xFF67E8F9)
    AccentPreset.EMERALD -> Color(0xFF6EE7B7)
    AccentPreset.AMBER -> Color(0xFFFCD34D)
    AccentPreset.ROSE -> Color(0xFFFDA4AF)
}

private fun accentContainerColor(preset: AccentPreset, isDark: Boolean): Color = when (preset) {
    AccentPreset.VIOLET -> if (isDark) Color(0xFF4A375D) else Color(0xFFEADDFF)
    AccentPreset.CYAN -> if (isDark) Color(0xFF164E63) else Color(0xFFCFFAFE)
    AccentPreset.EMERALD -> if (isDark) Color(0xFF065F46) else Color(0xFFD1FAE5)
    AccentPreset.AMBER -> if (isDark) Color(0xFF78350F) else Color(0xFFFEF3C7)
    AccentPreset.ROSE -> if (isDark) Color(0xFF881337) else Color(0xFFFFE4E6)
}

private fun accentSecondaryColor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.VIOLET -> Color(0xFF7DD3FC)
    AccentPreset.CYAN -> Color(0xFFC4A4EB)
    AccentPreset.EMERALD -> Color(0xFF38BDF8)
    AccentPreset.AMBER -> Color(0xFFFB923C)
    AccentPreset.ROSE -> Color(0xFFC4A4EB)
}

private fun buildDarkVioletScheme(accent: AccentPreset): ColorScheme {
    val primary = accentPrimaryColor(accent)
    val primaryContainer = accentContainerColor(accent, true)
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF1D1229),
        primaryContainer = primaryContainer,
        onPrimaryContainer = Color(0xFFF2EBFA),
        secondary = accentSecondaryColor(accent),
        onSecondary = Color(0xFF0E1D24),
        secondaryContainer = Color(0xFF312838),
        onSecondaryContainer = Color(0xFFE8E1ED),
        tertiary = Color(0xFF7DD3FC),
        background = Color(0xFF120E14),
        onBackground = Color(0xFFECE6F0),
        surface = Color(0xFF120E14),
        onSurface = Color(0xFFECE6F0),
        surfaceVariant = Color(0xFF211B25),
        onSurfaceVariant = Color(0xFFA9A0B0),
        surfaceContainerLowest = Color(0xFF0E0A10),
        surfaceContainerLow = Color(0xFF19141C),
        surfaceContainer = Color(0xFF1E1822),
        surfaceContainerHigh = Color(0xFF261F2C),
        surfaceContainerHighest = Color(0xFF312838),
        outline = Color(0xFF473E4F),
        outlineVariant = Color(0xFF2E2634),
        error = Color(0xFFF87171),
        onError = Color(0xFF3B0909)
    )
}

private fun buildAmoledScheme(accent: AccentPreset): ColorScheme {
    val primary = accentPrimaryColor(accent)
    val primaryContainer = accentContainerColor(accent, true)
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF120B18),
        primaryContainer = primaryContainer,
        onPrimaryContainer = Color(0xFFF7F2FC),
        secondary = accentSecondaryColor(accent),
        onSecondary = Color(0xFF041418),
        secondaryContainer = Color(0xFF1B1920),
        onSecondaryContainer = Color(0xFFEBE6EF),
        tertiary = Color(0xFF7DD3FC),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF1ECF5),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFF1ECF5),
        surfaceVariant = Color(0xFF121016),
        onSurfaceVariant = Color(0xFFA39BAC),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF09080B),
        surfaceContainer = Color(0xFF0F0D12),
        surfaceContainerHigh = Color(0xFF17141C),
        surfaceContainerHighest = Color(0xFF211C28),
        outline = Color(0xFF2F2836),
        outlineVariant = Color(0xFF1D1822),
        error = Color(0xFFF87171),
        onError = Color(0xFF3B0909)
    )
}

private fun buildLightScheme(accent: AccentPreset): ColorScheme {
    val primary = when (accent) {
        AccentPreset.VIOLET -> Color(0xFF6B46A8)
        AccentPreset.CYAN -> Color(0xFF0E7490)
        AccentPreset.EMERALD -> Color(0xFF047857)
        AccentPreset.AMBER -> Color(0xFFB45309)
        AccentPreset.ROSE -> Color(0xFFBE123C)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = accentContainerColor(accent, false),
        onPrimaryContainer = Color(0xFF1E132B),
        secondary = Color(0xFF0369A1),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE7F3),
        onSecondaryContainer = Color(0xFF23192D),
        background = Color(0xFFF7F4FA),
        onBackground = Color(0xFF1C1821),
        surface = Color(0xFFF7F4FA),
        onSurface = Color(0xFF1C1821),
        surfaceVariant = Color(0xFFECE6F2),
        onSurfaceVariant = Color(0xFF5A5263),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFBF9FD),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF1ECF6),
        surfaceContainerHighest = Color(0xFFE7E0EE),
        outline = Color(0xFFC4BACC),
        outlineVariant = Color(0xFFDDD5E4),
        error = Color(0xFFDC2626),
        onError = Color.White
    )
}

@Composable
fun TaskManagerTheme(
    themeMode: ThemeMode,
    accentPreset: AccentPreset,
    dynamicColor: Boolean,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isAmoled = themeMode == ThemeMode.AMOLED
    val isDark = when (themeMode) {
        ThemeMode.DARK_VIOLET, ThemeMode.AMOLED -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (isAmoled) {
                dynamic.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF08080A),
                    surfaceContainer = Color(0xFF101014),
                    surfaceContainerHigh = Color(0xFF18181E)
                )
            } else dynamic
        }
        isAmoled -> buildAmoledScheme(accentPreset)
        isDark -> buildDarkVioletScheme(accentPreset)
        else -> buildLightScheme(accentPreset)
    }

    val extraColors = ExtraColors(
        isAmoled = isAmoled,
        isDark = isDark,
        accent = colorScheme.primary,
        accentSecondary = if (isDark) accentSecondaryColor(accentPreset) else colorScheme.secondary,
        cardBorder = if (isAmoled) Color(0xFF1D1924) else if (isDark) Color(0xFF2D2534) else Color(0xFFE2DAE9),
        railBackground = if (isAmoled) Color(0xFF050507) else if (isDark) Color(0xFF151018) else Color(0xFFF0EAF5),
        positive = if (isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
        warning = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
        danger = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
        downloadColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        uploadColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
        mutedText = if (isDark) Color(0xFF9F96A6) else Color(0xFF6B6275),
        chartGrid = if (isDark) Color(0x1EFFFFFF) else Color(0x16000000)
    )

    val useArabic = when (language) {
        AppLanguage.ARABIC -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> Locale.getDefault().language == "ar"
    }
    val strings = if (useArabic) ArabicStrings else EnglishStrings
    val layoutDirection = if (useArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surfaceContainerLow.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalExtraColors provides extraColors,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
