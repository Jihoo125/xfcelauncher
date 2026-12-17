package com.jihoo125.xfcelauncher.data.model

enum class AppCategory(val displayName: String) {
    ACCESSORIES("Accessories"),
    DEVELOPMENT("Development"),
    EDUCATION("Education"),
    GAMES("Games"),
    GRAPHICS("Graphics"),
    INTERNET("Internet"),
    MULTIMEDIA("Multimedia"),
    OFFICE("Office"),
    SETTINGS("Settings"),
    SYSTEM("System")
}

enum class WhiskerSection(val displayName: String) {
    FAVORITES("Favorites"),
    RECENT("Recently Used"),
    ALL("All Applications"),
    ACCESSORIES("Accessories"),
    DEVELOPMENT("Development"),
    EDUCATION("Education"),
    GAMES("Games"),
    GRAPHICS("Graphics"),
    INTERNET("Internet"),
    MULTIMEDIA("Multimedia"),
    OFFICE("Office"),
    SETTINGS("Settings"),
    SYSTEM("System");

    fun toAppCategoryOrNull(): AppCategory? = when (this) {
        ACCESSORIES -> AppCategory.ACCESSORIES
        DEVELOPMENT -> AppCategory.DEVELOPMENT
        EDUCATION -> AppCategory.EDUCATION
        GAMES -> AppCategory.GAMES
        GRAPHICS -> AppCategory.GRAPHICS
        INTERNET -> AppCategory.INTERNET
        MULTIMEDIA -> AppCategory.MULTIMEDIA
        OFFICE -> AppCategory.OFFICE
        SETTINGS -> AppCategory.SETTINGS
        SYSTEM -> AppCategory.SYSTEM
        else -> null
    }
}
