package com.sepfol.app.data.preferences

enum class WorkspaceType {
    FILES,
    FLASHCARDS
}

enum class SepFolTheme(val displayName: String, val subtitle: String) {
    INDIGO("Indigo", "Cyber Core"),
    CRIMSON("Crimson", "Deep Velvet"),
    EMERALD("Emerald", "Bio Matrix"),
    CYBER("Cyber", "Neon Electric"),
    GOLD("Gold", "Solar Flare"),
    AMOLED("Amoled", "Pure Void")
}

enum class LiquidColor(val displayName: String, val hexCode: String) {
    VIOLET("Violet Glow", "#A855F7"),
    DEFAULT("Indigo Core", "#6366F1"),
    CYAN("Cyber Cyan", "#06B6D4"),
    ROSE("Rose Velvet", "#F43F5E"),
    EMERALD("Bio Emerald", "#10B981"),
    AMBER("Solar Amber", "#F59E0B")
}

enum class ThemeMode(val displayName: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}
