// M3 1.9.0 keeps expressive MotionScheme internal on both targets. This adapter
// is intentionally bounded to the pinned artifact; verify-contract checks it.
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")

package lv.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import lv.UiPreferences

/** Theme.kt role behavior, with platform dynamic colors injected at the boundary. */
fun resolveEhColorScheme(prefs: UiPreferences, dark: Boolean, dynamic: ColorScheme? = null): ColorScheme {
    val amoled = prefs.blackDark && !prefs.colorfulDark
    val useDefaultBackground = prefs.defaultBackground && !prefs.colorfulDark
    val selection = selectedPaletteForTheme(prefs.lightPalette, prefs.darkPalette, dark)
    val solarized = selection == 1 || selection == 2
    val selected = paletteColorScheme(selection, dark, prefs.colorfulDark)
    // iOS / iOS capability profile cannot derive Android wallpaper colors.
    val base = selected ?: dynamic ?: paletteColorScheme(if (dark) 21 else 22, dark, prefs.colorfulDark)!!
    val colors = if (dark && amoled) base.copy(
        background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black,
        onBackground = if(solarized) base.onBackground else Color.White,
        onSurface = if(solarized) base.onSurface else Color.White,
    ) else if (dark && selected == null && dynamic != null) base.copy(
        background = Color(0xFF2A2A2A), surface = Color(0xFF2A2A2A),
        surfaceDim = Color(0xFF222222), surfaceBright = Color(0xFF3C3C3C),
        surfaceContainerLowest = Color(0xFF1E1E1E), surfaceContainerLow = Color(0xFF262626),
        surfaceContainer = Color(0xFF303030), surfaceContainerHigh = Color(0xFF383838),
        surfaceContainerHighest = Color(0xFF424242), surfaceVariant = Color(0xFF3A3A3A),
        onBackground = Color(0xFFECECEC), onSurface = Color(0xFFECECEC), onSurfaceVariant = Color(0xFFC8C8C8),
        outline = Color(0xFF9A9A9A), outlineVariant = Color(0xFF5C5C5C),
    ) else base
    return if (useDefaultBackground && !(dark && amoled)) {
        val background = if(dark) Color(0xFF2A2A2A) else Color.White
        colors.copy(background = background, surface = background, surfaceContainerLowest = background,
            onBackground = if(dark && !solarized) Color(0xFFECECEC) else colors.onBackground,
            onSurface = if(dark && !solarized) Color(0xFFECECEC) else colors.onSurface)
    } else colors
}

internal object CustomMotionScheme : MotionScheme by MotionScheme.expressive() {
    override fun <T> defaultSpatialSpec() = defaultEffectsSpec<T>()
}

@Composable
fun EhTheme(prefs: UiPreferences, dark: Boolean, dynamic: ColorScheme?, content: @Composable () -> Unit) {
    val colors = resolveEhColorScheme(prefs, dark, dynamic)
    MaterialTheme(colorScheme = colors, motionScheme = CustomMotionScheme) {
        CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
}
