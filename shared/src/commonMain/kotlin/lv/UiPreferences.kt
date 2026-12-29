package lv

/** Original Settings.kt defaults; persisted values are explicit, never enum ordinals. */
data class UiPreferences(
    val theme: Int = -1,
    val lightPalette: Int = 22,
    val darkPalette: Int = 21,
    val defaultBackground: Boolean = false,
    val colorfulDark: Boolean = true,
    val blackDark: Boolean = false,
    val gridCards: Boolean = false,
    val launchPage: Int = 0,
    val listMode: Int = 1,
    val gridCellSize: Int = 100,
    val enableSecure: Boolean = false,
    val browseContentMode: Int = 5,
    val persistMainNav: Boolean = false,
    val readerPosition: Int = 0,
    val readerImageMode: Int = 0,
    val readerEbookMode: Int = 0,
) {
    fun dark(system: Boolean) = when(theme) { 1 -> false; 2 -> true; else -> system }

    fun values(): Map<String, String> = linkedMapOf(
        "theme_2" to "$theme", "color_palette" to "$lightPalette", "dark_color_palette" to "$darkPalette",
        "default_background_color" to "$defaultBackground", "colorful_dark_theme" to "$colorfulDark",
        "black_dark_theme" to "$blackDark", "grid_cards" to "$gridCards", "launch_page_2" to "$launchPage",
        "list_mode_2" to "$listMode", "grid_cell_size" to "$gridCellSize", "enable_secure" to "$enableSecure",
        "browse_content_mode" to "$browseContentMode", "persist_main_nav" to "$persistMainNav",
        "reader_auto_turn_position" to "$readerPosition", "image_auto_turn_mode" to "$readerImageMode",
        "ebook_auto_turn_mode" to "$readerEbookMode",
    )

    companion object {
        fun load(read: (String) -> String?): UiPreferences {
            val defaults = UiPreferences()
            fun int(key: String, fallback: Int) = read(key)?.toIntOrNull() ?: fallback
            fun bool(key: String, fallback: Boolean) = read(key)?.toBooleanStrictOrNull() ?: fallback
            return UiPreferences(
                theme = int("theme_2", -1).takeIf { it in listOf(-1, 1, 2) } ?: -1,
                lightPalette = int("color_palette", 22), darkPalette = int("dark_color_palette", 21),
                defaultBackground = bool("default_background_color", false), colorfulDark = bool("colorful_dark_theme", true),
                blackDark = bool("black_dark_theme", false), gridCards = bool("grid_cards", false),
                launchPage = int("launch_page_2", 0).coerceIn(0, 3), listMode = int("list_mode_2", 1).coerceIn(0, 1),
                gridCellSize = int("grid_cell_size", 100).coerceIn(60, 240), enableSecure = bool("enable_secure", false),
                browseContentMode = int("browse_content_mode", 5), persistMainNav = bool("persist_main_nav", false),
                readerPosition = int("reader_auto_turn_position", defaults.readerPosition).coerceIn(-10000, 10000),
                readerImageMode = int("image_auto_turn_mode", 0).takeIf { it in 0..2 } ?: 0,
                readerEbookMode = int("ebook_auto_turn_mode", 0).takeIf { it in 0..2 } ?: 0,
            )
        }
    }
}
