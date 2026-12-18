package com.wally.musesick.model

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Data model representing a structured theme palette with all UI color roles.
 */
data class ThemePalette(
    val id: String,
    val displayName: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val outline: Color,
    val outlineVariant: Color = outline.copy(alpha = 0.35f),
    val error: Color = Color(0xFFBA1A1A),
    val onError: Color = Color.White
) {
    fun toColorScheme(): ColorScheme {
        return darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            onError = onError
        )
    }
}

object ThemePalettes {
    // AQUA PALETTES (Darugami & Damegami replicating Custom Image theme with signature accents)
    private val AQUA_DARUGAMI = ThemePalette(
        id = "darugami",
        displayName = "Darugami",
        isDark = true,
        background = Color.Transparent,
        surface = Color(0xB3181818),
        surfaceVariant = Color(0x4D2A2A2A),
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = Color(0xFFDDDDDD),
        primary = Color(0xFFE0A82E), // Ochre yellow with golden tint
        onPrimary = Color.Black,
        primaryContainer = Color(0x4DE0A82E),
        onPrimaryContainer = Color(0xFFFFF2C2),
        secondary = Color(0xFF81D4FA), // Celestial Aqua ice-blue
        onSecondary = Color.Black,
        secondaryContainer = Color(0x3381D4FA),
        onSecondaryContainer = Color(0xFFE1F5FE),
        tertiary = Color(0xFFA5D6A7),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0x33A5D6A7),
        onTertiaryContainer = Color(0xFFE8F5E9),
        outline = Color(0x40FFFFFF),
        outlineVariant = Color(0x26FFFFFF),
        error = Color(0xFFFF5252),
        onError = Color.White
    )

    private val AQUA_DAMEGAMI = ThemePalette(
        id = "damegami",
        displayName = "Damegami",
        isDark = true,
        background = Color.Transparent,
        surface = Color(0xB3181818),
        surfaceVariant = Color(0x4D2A2A2A),
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = Color(0xFFDDDDDD),
        primary = Color(0xFF4FC3F7), // Aqua divine radiant sky-blue
        onPrimary = Color.Black,
        primaryContainer = Color(0x4D4FC3F7),
        onPrimaryContainer = Color(0xFFE1F5FE),
        secondary = Color(0xFFFFD54F),
        onSecondary = Color.Black,
        secondaryContainer = Color(0x33FFD54F),
        onSecondaryContainer = Color(0xFFFFF8E1),
        tertiary = Color(0xFFCE93D8),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0x33CE93D8),
        onTertiaryContainer = Color(0xFFF3E5F5),
        outline = Color(0x40FFFFFF),
        outlineVariant = Color(0x26FFFFFF),
        error = Color(0xFFFF5252),
        onError = Color.White
    )

    private val KENJI_GOLDEN = ThemePalette(
        id = "kenji",
        displayName = "Kenji",
        isDark = true,
        background = Color.Transparent,
        surface = Color(0xB31E1810),
        surfaceVariant = Color(0x4D362B1D),
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = Color(0xFFE6DCCE),
        primary = Color(0xFFF5B041), // Warm Golden Retriever honey-amber
        onPrimary = Color.Black,
        primaryContainer = Color(0x4DF5B041),
        onPrimaryContainer = Color(0xFFFFF3D1),
        secondary = Color(0xFFFFD180),
        onSecondary = Color.Black,
        secondaryContainer = Color(0x33FFD180),
        onSecondaryContainer = Color(0xFFFFF8E1),
        tertiary = Color(0xFFD7CCC8),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0x33D7CCC8),
        onTertiaryContainer = Color(0xFFF5EFE6),
        outline = Color(0x40FFFFFF),
        outlineVariant = Color(0x26FFFFFF),
        error = Color(0xFFFF5252),
        onError = Color.White
    )

    private fun metroPalette(
        id: String,
        name: String,
        accent: Color,
        background: Color = Color(0xFF000000)
    ): ThemePalette = ThemePalette(
        id = id,
        displayName = name,
        isDark = true,
        background = background,
        surface = Color(0xFF111111),
        surfaceVariant = Color(0xFF1B1B1B),
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = Color(0xFF9E9E9E),
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.25f),
        onPrimaryContainer = Color.White,
        secondary = accent,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF1A1A1A),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFF00ABA9),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFF141414),
        onTertiaryContainer = Color.White,
        outline = Color(0x4DFFFFFF),
        outlineVariant = Color(0x26FFFFFF),
        error = Color(0xFFE51400),
        onError = Color.White
    )

    private val METRO_COBALT = metroPalette("cobalt", "Cobalt", Color(0xFF1BA1E2))
    private val METRO_CRIMSON = metroPalette("crimson", "Crimson", Color(0xFFE51400))
    private val METRO_EMERALD = metroPalette("emerald", "Emerald", Color(0xFF00A86B))
    private val METRO_AMBER = metroPalette("amber", "Amber", Color(0xFFF0A30A))
    private val METRO_MAGENTA = metroPalette("magenta", "Magenta", Color(0xFFD80073))
    private val METRO_VIOLET = metroPalette("violet", "Violet", Color(0xFF6A00FF))
    private val METRO_WIN81_PURPLE = metroPalette("win81_purple", "8.1 Purple", Color(0xFFB366FF), background = Color.Transparent)
    private val METRO_WIN81_ORBS = metroPalette("win81_orbs", "8.1 Orbs", Color(0xFF9E7BFF), background = Color.Transparent)
    private val METRO_WIN81_FLORAL = metroPalette("win81_floral", "8.1 Tattoo", Color(0xFFE040FB), background = Color.Transparent)
    private val METRO_WIN81_FACETS = metroPalette("win81_facets", "8.1 Facets", Color(0xFFAB47BC), background = Color.Transparent)
    private val METRO_WIN81_STRIPES = metroPalette("win81_stripes", "8.1 Stripes", Color(0xFF7C6DFF), background = Color.Transparent)
    private val METRO_WIN81_TEAL = metroPalette("win81_teal", "8.1 Teal", Color(0xFF00B7C3), background = Color.Transparent)
    private val METRO_AQUA = metroPalette("aqua", "Aqua", Color(0xFFE0A82E), background = Color.Transparent)
    private val METRO_KENJI = metroPalette("kenji", "Kenji", Color(0xFFF5B041), background = Color.Transparent)
    private val METRO_CUSTOM_IMAGE = metroPalette("custom_image", "Custom Background", Color(0xFF1BA1E2), background = Color.Transparent)
    private val METRO_CUSTOM_COLOR = metroPalette("custom_color", "Custom Color", Color(0xFF1BA1E2), background = Color(0xFF000000))

    private val PALETTES: Map<AppTheme, Map<String, ThemePalette>> = mapOf(
        AppTheme.AQUA to mapOf(
            "" to AQUA_DARUGAMI,
            "darugami" to AQUA_DARUGAMI,
            "damegami" to AQUA_DARUGAMI
        ),
        AppTheme.KENJI to mapOf(
            "" to KENJI_GOLDEN
        ),
        AppTheme.METRO to mapOf(
            "" to METRO_CUSTOM_COLOR,
            "cobalt" to METRO_COBALT,
            "crimson" to METRO_CRIMSON,
            "emerald" to METRO_EMERALD,
            "amber" to METRO_AMBER,
            "magenta" to METRO_MAGENTA,
            "violet" to METRO_VIOLET,
            "win81_purple" to METRO_WIN81_PURPLE,
            "win81_orbs" to METRO_WIN81_ORBS,
            "win81_floral" to METRO_WIN81_FLORAL,
            "win81_facets" to METRO_WIN81_FACETS,
            "win81_stripes" to METRO_WIN81_STRIPES,
            "win81_teal" to METRO_WIN81_TEAL,
            "aqua" to METRO_AQUA,
            "kenji" to METRO_KENJI,
            "custom_image" to METRO_CUSTOM_IMAGE,
            "custom_color" to METRO_CUSTOM_COLOR
        )
    )

    fun getPalette(theme: AppTheme, variant: String?): ThemePalette? {
        val themeMap = PALETTES[theme] ?: return null
        val targetVariant = if (variant.isNullOrBlank()) theme.defaultVariant else variant
        return themeMap[targetVariant] ?: themeMap[theme.defaultVariant] ?: themeMap.values.firstOrNull()
    }
}
