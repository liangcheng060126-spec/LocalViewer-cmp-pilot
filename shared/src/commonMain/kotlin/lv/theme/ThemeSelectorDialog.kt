package lv.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import lv.*

@Composable
fun PreferenceSwitch(title: String, checked: Boolean, change: (Boolean) -> Unit) {
    ListItem(headlineContent = { Text(title) }, trailingContent = {
        DarkSwitchTheme { Switch(checked = checked, onCheckedChange = change) }
    })
}

@Composable
private fun ChoiceRow(title: String, value: Int, values: List<Int>, labels: List<String>, change: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(labels.getOrElse(values.indexOf(value)) { ThemeChoices.name(value) }, style = MaterialTheme.typography.bodyMedium)
            }
        }
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            values.forEachIndexed { index, id -> DropdownMenuItem(text = { Text(labels[index]) }, onClick = { change(id); expanded = false }) }
        }
    }
}

@Composable
fun ThemeSelectorDialog(prefs: UiPreferences, dark: Boolean, ios: Boolean, change: (UiPreferences) -> Unit, dismiss: () -> Unit) {
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(0.94f).fillMaxHeight(0.86f)) {
            Column {
                Text(Labels.theme_selector, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    PreferenceSwitch(Labels.colorful_dark_theme, prefs.colorfulDark) { change(prefs.copy(colorfulDark = it)) }
                    PreferenceSwitch(Labels.grid_cards, prefs.gridCards) { change(prefs.copy(gridCards = it)) }
                    Text("网格大小：${prefs.gridCellSize} dp", Modifier.padding(horizontal = 16.dp))
                    Slider(prefs.gridCellSize.toFloat(), { change(prefs.copy(gridCellSize = it.toInt())) }, valueRange = 60f..240f, modifier = Modifier.padding(horizontal = 20.dp))
                    ChoiceRow(Labels.color_theme, prefs.lightPalette, ThemeChoices.color_theme_values, ThemeChoices.color_theme_entries) { change(prefs.copy(lightPalette = it)) }
                    ChoiceRow(Labels.color_theme_dark, prefs.darkPalette, ThemeChoices.dark_color_theme_values, ThemeChoices.dark_color_theme_entries) { change(prefs.copy(darkPalette = it)) }
                    ChoiceRow(Labels.dark_theme, prefs.theme, ThemeChoices.night_mode_values, ThemeChoices.night_mode_entries) { change(prefs.copy(theme = it)) }
                    PreferenceSwitch(Labels.black_dark_theme, prefs.blackDark) { change(prefs.copy(blackDark = it)) }
                    PreferenceSwitch(Labels.default_background_color, prefs.defaultBackground) { change(prefs.copy(defaultBackground = it)) }
                    if(ios) Text("系统动态色 0：iOS 使用浅色 22／深色 21 后备，保留原选择。", Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fun move(delta: Int) { val (light, night) = ThemeChoices.next(prefs.lightPalette, prefs.darkPalette, dark, delta); change(prefs.copy(lightPalette = light, darkPalette = night)) }
                    TextButton({ move(-1) }, Modifier.weight(1f)) { Text(Labels.nav_zone_prev) }
                    TextButton({ move(1) }, Modifier.weight(1f)) { Text(Labels.nav_zone_next) }
                    TextButton(dismiss) { Text("完成") }
                }
            }
        }
    }
}
