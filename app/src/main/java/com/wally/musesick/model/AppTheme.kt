package com.wally.musesick.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

data class ThemeVariantOption(
    val id: String,
    val displayName: String
)

enum class AppTheme(
    val displayName: String,
    val description: String,
    val defaultVariant: String = "",
    val availableVariants: List<ThemeVariantOption> = emptyList()
) {
    DEFAULT(
        displayName = "Default",
        description = "Dynamic ambient gradient wallpaper based on the local time of day with floating glassmorphism"
    ),
    AQUA(
        displayName = "Aqua",
        description = "Immersive water goddess theme with Darugami artwork background, golden-ochre accents and vibrant glassmorphism"
    ),
    KENJI(
        displayName = "Kenji",
        description = "Warm Golden Retriever theme featuring Kenji wallpaper, honey-gold accents, peeking puppy buddies and paw-themed icons"
    ),
    CUSTOM_IMAGE(
        displayName = "Custom Image",
        description = "Uses your custom photo as a darkened and blurred wallpaper background with floating glassmorphism"
    ),
    CUSTOM_COLOR(
        displayName = "Choose Color",
        description = "Deep black background styled with your selected accent color and floating glassmorphism"
    ),
    METRO(
        displayName = "Metro",
        description = "Windows Phone 8 inspired pure #000000 AMOLED black UI with colorful Live Tiles and thin lowercase typography",
        defaultVariant = "custom_color",
        availableVariants = listOf(
            ThemeVariantOption("win81_purple", "8.1 Purple"),
            ThemeVariantOption("win81_orbs", "8.1 Orbs"),
            ThemeVariantOption("win81_floral", "8.1 Tattoo"),
            ThemeVariantOption("win81_facets", "8.1 Facets"),
            ThemeVariantOption("win81_stripes", "8.1 Stripes"),
            ThemeVariantOption("win81_teal", "8.1 Teal"),
            ThemeVariantOption("aqua", "Aqua"),
            ThemeVariantOption("kenji", "Kenji"),
            ThemeVariantOption("custom_image", "Custom Background"),
            ThemeVariantOption("custom_color", "Custom Color")
        )
    );

    val isClassic: Boolean
        get() = this != METRO

    companion object {
        val classicThemes: List<AppTheme> = listOf(
            DEFAULT,
            AQUA,
            KENJI,
            CUSTOM_IMAGE,
            CUSTOM_COLOR
        )
        fun fromString(value: String?): AppTheme {
            return try {
                if (value == null) DEFAULT
                else if (value == "AMBIENT") CUSTOM_IMAGE
                else if (value == "MATERIAL_YOU" || value == "GRUVBOX" || value == "EVERFOREST" ||
                    value == "TOKYO_NIGHT" || value == "CATPPUCCIN" || value == "ROSE_PINE" ||
                    value == "KANAGAWA" || value == "NORD") DEFAULT
                else valueOf(value)
            } catch (e: Exception) {
                DEFAULT
            }
        }
    }
}

data class ColorPreset(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val hexCode: String
)

val AccentColorPresets: List<ColorPreset> = listOf(
    ColorPreset("amber_gold", "Amber Gold", Color(0xFFFFA000), "#FFA000"),
    ColorPreset("royal_violet", "Royal Violet", Color(0xFF6750A4), "#6750A4"),
    ColorPreset("electric_blue", "Electric Blue", Color(0xFF007AFF), "#007AFF"),
    ColorPreset("emerald_green", "Emerald Green", Color(0xFF00A86B), "#00A86B"),
    ColorPreset("crimson_red", "Crimson Red", Color(0xFFD32F2F), "#D32F2F"),
    ColorPreset("sunset_orange", "Sunset Orange", Color(0xFFFF6F00), "#FF6F00"),
    ColorPreset("radiant_cyan", "Radiant Cyan", Color(0xFF00BCD4), "#00BCD4"),
    ColorPreset("rose_pink", "Rose Pink", Color(0xFFE91E63), "#E91E63"),
    ColorPreset("midnight_slate", "Midnight Slate", Color(0xFF607D8B), "#607D8B"),
    ColorPreset("neon_lime", "Neon Lime", Color(0xFF76FF03), "#76FF03")
)

@Immutable
data class MetroFontSizes(
    val panoramaSp: Int = 46,
    val pivotSp: Int = 32,
    val sectionSp: Int = 26,
    val tileSp: Int = 16,
    val listTitleSp: Int = 18,
    val listSubtitleSp: Int = 13
) {
    fun clamped(): MetroFontSizes = copy(
        panoramaSp = panoramaSp.coerceIn(28, 96),
        pivotSp = pivotSp.coerceIn(18, 84),
        sectionSp = sectionSp.coerceIn(16, 64),
        tileSp = tileSp.coerceIn(11, 44),
        listTitleSp = listTitleSp.coerceIn(12, 44),
        listSubtitleSp = listSubtitleSp.coerceIn(10, 32)
    )

    companion object {
        val Default = MetroFontSizes()
    }
}

enum class PanoramaHeaderMode(val label: String) {
    BRAND("musesick"),
    TIME_GREETING("Time-Based Greeting"),
    CUSTOM("Custom Text");

    companion object {
        fun fromString(value: String?): PanoramaHeaderMode {
            return entries.firstOrNull { it.name == value } ?: BRAND
        }
    }
}
