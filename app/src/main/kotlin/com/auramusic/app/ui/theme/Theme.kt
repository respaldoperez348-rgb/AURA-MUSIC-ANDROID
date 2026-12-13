package com.auramusic.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.auramusic.app.data.models.AccentColor
import com.auramusic.app.data.models.AppTheme

fun AccentColor.toColor(isDark: Boolean = false): Color = when (this) {
    AccentColor.VIOLET -> AuraViolet
    AccentColor.GOLD -> AuraGold
    AccentColor.CYAN -> AuraCyan
    AccentColor.BLUE -> AuraBlue
    AccentColor.TEAL -> AuraTeal
    AccentColor.ORANGE -> AuraOrange
    AccentColor.CRIMSON -> AuraCrimson
    AccentColor.SAKURA -> AuraSakura
    AccentColor.LAVENDER -> AuraLavender
    AccentColor.LIME -> AuraLime
    AccentColor.COPPER -> AuraCopper
    AccentColor.GRAPHITE -> if (isDark) AuraGraphiteDark else AuraGraphiteLight
}

/**
 * Radios contenidos: las portadas y superficies se leen como objetos físicos
 * (fundas, etiquetas), no como burbujas.
 */
val AuraShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AuraMusicTheme(
    appTheme: AppTheme = AppTheme.DARK,
    accentColor: AccentColor = AccentColor.GOLD,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (appTheme) {
        AppTheme.LIGHT -> false
        AppTheme.AUTO -> systemDark
        else -> true
    }

    val primaryColor = accentColor.toColor(isDark = isDark)
    val onPrimaryColor = if (primaryColor.luminance() > 0.36f) {
        Color(0xFF12110F)
    } else {
        Color.White
    }

    val (bg, surf, surfSubtle) = when (appTheme) {
        AppTheme.LIGHT -> Triple(LightBackground, LightSurface, LightSurfaceSubtle)
        AppTheme.AMOLED -> Triple(AmoledBackground, AmoledSurface, AmoledSurfaceSubtle)
        AppTheme.MIDNIGHT_VIOLET -> Triple(MidnightVioletBg, MidnightVioletSurface, MidnightVioletSubtle)
        AppTheme.CYBER_CARBON -> Triple(CyberCarbonBg, CyberCarbonSurface, CyberCarbonSubtle)
        AppTheme.WARM_ESPRESSO -> Triple(WarmEspressoBg, WarmEspressoSurface, WarmEspressoSubtle)
        AppTheme.DARK -> Triple(DarkBackground, DarkSurface, DarkSurfaceSubtle)
        AppTheme.AUTO -> if (systemDark) {
            Triple(DarkBackground, DarkSurface, DarkSurfaceSubtle)
        } else {
            Triple(LightBackground, LightSurface, LightSurfaceSubtle)
        }
    }

    val (textPrimary, textSecondary) = when (appTheme) {
        AppTheme.LIGHT -> LightTextPrimary to LightTextSecondary
        AppTheme.CYBER_CARBON -> CyberTextPrimary to CyberTextSecondary
        AppTheme.MIDNIGHT_VIOLET -> MidnightTextPrimary to MidnightTextSecondary
        AppTheme.AUTO -> if (systemDark) DarkTextPrimary to DarkTextSecondary else LightTextPrimary to LightTextSecondary
        else -> DarkTextPrimary to DarkTextSecondary
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            secondary = primaryColor,
            background = bg,
            onBackground = textPrimary,
            surface = surf,
            onSurface = textPrimary,
            surfaceContainerLow = bg,
            surfaceContainer = surf,
            surfaceContainerHigh = surfSubtle,
            surfaceContainerHighest = surfSubtle,
            surfaceVariant = surfSubtle,
            onSurfaceVariant = textSecondary,
            outline = DarkBorder,
            outlineVariant = DarkBorder,
            scrim = Color(0xCC000000)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            secondary = primaryColor,
            background = bg,
            onBackground = textPrimary,
            surface = surf,
            onSurface = textPrimary,
            surfaceContainerLow = bg,
            surfaceContainer = surf,
            surfaceContainerHigh = surfSubtle,
            surfaceContainerHighest = surfSubtle,
            surfaceVariant = surfSubtle,
            onSurfaceVariant = textSecondary,
            outline = LightBorder,
            outlineVariant = LightBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }
            val insetsController = WindowCompat.getInsetsController(window, view)
            // En temas oscuros (isDark = true), los iconos de hora/batería/wifi y botones inferiores salen en BLANCO nítido
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AuraTypography,
        shapes = AuraShapes
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
            content()
        }
    }
}
