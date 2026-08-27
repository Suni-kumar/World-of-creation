package com.sepfol.app.ui.flashcards.theme

import androidx.compose.ui.graphics.Color

data class DeckPaletteConfig(
    val id: Int,
    val name: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val lightTint: Color,
    val darkTint: Color,
    val iconTint: Color
)

val DECK_PALETTES = listOf(
    // 0: Indigo (Cyber Core)
    DeckPaletteConfig(
        id = 0,
        name = "Indigo Core",
        primaryColor = Color(0xFF6366F1),
        secondaryColor = Color(0xFFA855F7),
        accentColor = Color(0xFF4F46E5),
        lightTint = Color(0x1F6366F1),
        darkTint = Color(0x146366F1),
        iconTint = Color(0xFF818CF8)
    ),
    // 1: Crimson (Deep Velvet)
    DeckPaletteConfig(
        id = 1,
        name = "Crimson Pulse",
        primaryColor = Color(0xFFEF4444),
        secondaryColor = Color(0xFFF43F5E),
        accentColor = Color(0xFFDC2626),
        lightTint = Color(0x1FEF4444),
        darkTint = Color(0x14EF4444),
        iconTint = Color(0xFFFB7185)
    ),
    // 2: Emerald (Bio Matrix)
    DeckPaletteConfig(
        id = 2,
        name = "Emerald Matrix",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF14B8A6),
        accentColor = Color(0xFF059669),
        lightTint = Color(0x1F10B981),
        darkTint = Color(0x1410B981),
        iconTint = Color(0xFF34D399)
    ),
    // 3: Cyber (Neon Electric)
    DeckPaletteConfig(
        id = 3,
        name = "Cyber Cyan",
        primaryColor = Color(0xFF06B6D4),
        secondaryColor = Color(0xFF3B82F6),
        accentColor = Color(0xFF0891B2),
        lightTint = Color(0x1F06B6D4),
        darkTint = Color(0x1406B6D4),
        iconTint = Color(0xFF38BDF8)
    ),
    // 4: Gold (Solar Flare)
    DeckPaletteConfig(
        id = 4,
        name = "Solar Gold",
        primaryColor = Color(0xFFF59E0B),
        secondaryColor = Color(0xFFEAB308),
        accentColor = Color(0xFFD97706),
        lightTint = Color(0x1FF59E0B),
        darkTint = Color(0x14F59E0B),
        iconTint = Color(0xFFFBBF24)
    ),
    // 5: Violet (Liquid Quartz)
    DeckPaletteConfig(
        id = 5,
        name = "Liquid Violet",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFFD946EF),
        accentColor = Color(0xFF9333EA),
        lightTint = Color(0x1FA855F7),
        darkTint = Color(0x14A855F7),
        iconTint = Color(0xFFC084FC)
    ),
    // 6: Rose Quartz
    DeckPaletteConfig(
        id = 6,
        name = "Rose Quartz",
        primaryColor = Color(0xFFF43F5E),
        secondaryColor = Color(0xFFFB7185),
        accentColor = Color(0xFFE11D48),
        lightTint = Color(0x1FF43F5E),
        darkTint = Color(0x14F43F5E),
        iconTint = Color(0xFFFDA4AF)
    ),
    // 7: Obsidian Slate
    DeckPaletteConfig(
        id = 7,
        name = "Obsidian Slate",
        primaryColor = Color(0xFF64748B),
        secondaryColor = Color(0xFF94A3B8),
        accentColor = Color(0xFF475569),
        lightTint = Color(0x1F64748B),
        darkTint = Color(0x1464748B),
        iconTint = Color(0xFFCBD5E1)
    )
)

fun getDeckPalette(paletteIndex: Int): DeckPaletteConfig {
    val safeIndex = if (paletteIndex >= 0) paletteIndex % DECK_PALETTES.size else 0
    return DECK_PALETTES[safeIndex]
}
