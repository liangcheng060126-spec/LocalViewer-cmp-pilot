package lv

object ThemeChoices {
    val color_theme_entries = listOf("Dynamic (system)", "Solarized 浅色", "Coastal Breeze", "Forest Hike", "Desert Dawn", "Nordic Frost", "Lavender Fields", "Island Vibes", "Minimal Stone", "Soft Cream", "Skyline", "Blush & Ash", "Soft Earth", "Deep Sea", "Mocha & Cream", "Peachy Dream", "Emerald Lake", "Dusty Rose", "Plum Sorbet", "Tropical Mango", "Glacier Mist", "Charcoal Mint", "Butterfly Garden", "Sunbleached", "Azure Sands", "Berry Smoothie", "Ink & Paper", "Sage & Olive", "Cerulean Tide", "Golden Hour", "Velvet Night", "Copper Patina", "Pastel Sky", "Neon Soda", "Vintage Film", "Ocean Spray", "Blossom Fade", "Terra & Clay", "Glass Morph", "Arctic Dawn", "Mulled Wine", "Candy Shop", "Sandstone", "Rainy Window", "Coffee Break", "Canyon Sunset", "Mint Breeze", "Royal Plum", "Seaglass", "Graphite & Lime", "Blush Cloud", "Tundra Moss", "Cobalt Ember", "Stone & Pear", "Twilight Ink", "Apricot Cream", "Polar Mint", "Aubergine & Gold", "Denim & Rust", "Lagoon Pearl", "Pistachio & Rose", "Moonstone", "Orchard Honey", "Fog & Cedar", "Glacier Sun", "Sage Grove", "Blue Depths", "Slate Scale", "Azure Coast")
    val color_theme_values = listOf(0, 1, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69)
    val dark_color_theme_entries = listOf("跟随主题", "Dynamic (system)", "Solarized 深色", "Coastal Breeze", "Forest Hike", "Desert Dawn", "Nordic Frost", "Lavender Fields", "Island Vibes", "Minimal Stone", "Soft Cream", "Skyline", "Blush & Ash", "Soft Earth", "Deep Sea", "Mocha & Cream", "Peachy Dream", "Emerald Lake", "Dusty Rose", "Plum Sorbet", "Tropical Mango", "Glacier Mist", "Charcoal Mint", "Butterfly Garden", "Sunbleached", "Azure Sands", "Berry Smoothie", "Ink & Paper", "Sage & Olive", "Cerulean Tide", "Golden Hour", "Velvet Night", "Copper Patina", "Pastel Sky", "Neon Soda", "Vintage Film", "Ocean Spray", "Blossom Fade", "Terra & Clay", "Glass Morph", "Arctic Dawn", "Mulled Wine", "Candy Shop", "Sandstone", "Rainy Window", "Coffee Break", "Canyon Sunset", "Mint Breeze", "Royal Plum", "Seaglass", "Graphite & Lime", "Blush Cloud", "Tundra Moss", "Cobalt Ember", "Stone & Pear", "Twilight Ink", "Apricot Cream", "Polar Mint", "Aubergine & Gold", "Denim & Rust", "Lagoon Pearl", "Pistachio & Rose", "Moonstone", "Orchard Honey", "Fog & Cedar", "Glacier Sun", "Sage Grove", "Blue Depths", "Slate Scale", "Azure Coast")
    val dark_color_theme_values = listOf(-1, 0, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69)
    val night_mode_entries = listOf("跟随系统", "总是关闭", "总是开启")
    val night_mode_values = listOf(-1, 1, 2)
    fun name(id: Int): String = when(id) {
        -1 -> dark_color_theme_entries.first()
        0 -> color_theme_entries.first()
        2 -> dark_color_theme_entries[2]
        else -> color_theme_entries.getOrElse(color_theme_values.indexOf(id)) { color_theme_entries.first() }
    }
    fun next(light: Int, dark: Int, isDark: Boolean, delta: Int): Pair<Int, Int> {
        val changeLight = !isDark || dark == -1
        val choices = (if (changeLight) color_theme_values else dark_color_theme_values).filter { it != -1 }
        val index = choices.indexOf(if(changeLight) light else dark).coerceAtLeast(0)
        val next = choices[((index + delta) % choices.size + choices.size) % choices.size]
        return if(changeLight) next to dark else light to next
    }
}
