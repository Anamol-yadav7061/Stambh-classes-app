package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.example.model.InstituteConfig
import com.example.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = StambhBluePrimary,
    onPrimary = StambhBlueOnPrimary,
    primaryContainer = StambhBlueContainer,
    onPrimaryContainer = StambhOnBlueContainer,
    secondary = StambhTealSecondary,
    onSecondary = StambhTealOnSecondary,
    secondaryContainer = StambhTealContainer,
    onSecondaryContainer = StambhOnTealContainer,
    tertiary = StambhSaffronTertiary,
    onTertiary = StambhSaffronOnTertiary,
    tertiaryContainer = StambhSaffronContainer,
    onTertiaryContainer = StambhOnSaffronContainer,
    background = StambhLightBackground,
    onBackground = StambhLightOnBackground,
    surface = StambhLightSurface,
    onSurface = StambhLightOnBackground,
    surfaceVariant = StambhLightSurfaceVariant,
    onSurfaceVariant = StambhLightOnSurfaceVariant,
    outline = StambhOutlineLight
)

private val DarkColors = darkColorScheme(
    primary = StambhDarkPrimary,
    onPrimary = StambhDarkOnPrimary,
    primaryContainer = StambhDarkPrimaryContainer,
    onPrimaryContainer = StambhDarkOnPrimaryContainer,
    secondary = StambhDarkSecondary,
    onSecondary = StambhDarkOnSecondary,
    secondaryContainer = StambhDarkSecondaryContainer,
    onSecondaryContainer = StambhDarkOnSecondaryContainer,
    tertiary = StambhDarkTertiary,
    onTertiary = StambhDarkOnTertiary,
    tertiaryContainer = StambhDarkTertiaryContainer,
    onTertiaryContainer = StambhDarkOnTertiaryContainer,
    background = StambhDarkBackground,
    onBackground = StambhDarkOnBackground,
    surface = StambhDarkSurface,
    onSurface = StambhDarkOnBackground,
    surfaceVariant = StambhDarkSurfaceVariant,
    onSurfaceVariant = StambhDarkOnSurfaceVariant,
    outline = StambhOutlineDark
)

val LocalAppStyleConfig = staticCompositionLocalOf { InstituteConfig() }

@Composable
fun StambhClassesTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    config: InstituteConfig = InstituteConfig(),
    customPrimaryHex: String? = null,
    customAccentHex: String? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val customPrimary = parseColorOrNull(customPrimaryHex ?: config.primaryColorHex)
    val customSecondary = parseColorOrNull(config.secondaryColorHex)
    val customAccent = parseColorOrNull(customAccentHex ?: config.accentColorHex)
    val customBg = parseColorOrNull(config.backgroundColorHex)
    val customCard = parseColorOrNull(config.cardColorHex)
    val customText = parseColorOrNull(config.textColorHex)

    val baseScheme = if (isDark) DarkColors else LightColors
    val finalScheme = if (!isDark) {
        baseScheme.copy(
            primary = customPrimary ?: baseScheme.primary,
            secondary = customSecondary ?: baseScheme.secondary,
            tertiary = customAccent ?: baseScheme.tertiary,
            background = customBg ?: baseScheme.background,
            surface = customCard ?: baseScheme.surface,
            onBackground = customText ?: baseScheme.onBackground,
            onSurface = customText ?: baseScheme.onSurface
        )
    } else {
        baseScheme
    }

    val radius = config.cornerRadiusDp.coerceIn(4L, 28L).toInt()
    val dynamicShapes = Shapes(
        small = RoundedCornerShape((radius * 0.65f).toInt().dp),
        medium = RoundedCornerShape(radius.dp),
        large = RoundedCornerShape((radius + 6).dp)
    )
    val dynamicTypography = buildTypography(config.fontFamily, config.fontScaleMode)

    val view = LocalView.current
    val statusBarColor = parseColorOrNull(config.statusBarColorHex)
    val navBarColor = parseColorOrNull(config.navBarColorHex)
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                if (statusBarColor != null) window.statusBarColor = statusBarColor.toArgb()
                @Suppress("DEPRECATION")
                if (navBarColor != null) window.navigationBarColor = navBarColor.toArgb()
            }
        }
    }

    CompositionLocalProvider(LocalAppStyleConfig provides config) {
        MaterialTheme(
            colorScheme = finalScheme,
            typography = dynamicTypography,
            shapes = dynamicShapes,
            content = content
        )
    }
}
