package lv

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.backhandler.BackHandler
import lv.navigation.*
import lv.reader.ReaderFixture
import lv.screens.*
import lv.theme.*

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun App(host: Host, foreground: Boolean = true) {
    var prefs by remember(host) { mutableStateOf(UiPreferences.load(host::read)) }
    var tabs by remember { mutableStateOf(TabState(selected = MainTab.entries[prefs.launchPage])) }
    var themeOpen by remember { mutableStateOf(false) }
    var reader by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val dark = prefs.dark(isSystemInDarkTheme())
    fun change(next: UiPreferences) {
        val old = prefs.values()
        prefs = next
        next.values().forEach { (key, value) -> if(old[key] != value) host.write(key, value) }
    }
    SideEffect { host.appearance(dark, prefs.enableSecure) }
    BackHandler(enabled = reader != null || themeOpen || notice != null || tabs.settingsSection != null || tabs.browsePanel) {
        when {
            notice != null -> notice = null
            themeOpen -> themeOpen = false
            reader != null -> reader = null
            tabs.browsePanel -> tabs = tabs.copy(browsePanel = false)
            else -> tabs = tabs.copy(settingsSection = null)
        }
    }
    EhTheme(prefs, dark, host.dynamicColors(dark)) {
        Surface {
            if(reader != null) ReaderFixture(reader!!, prefs, host, foreground, ::change, { reader = null })
            else MainScaffold(tabs, { tabs = it }) { tab -> when(tab) {
                MainTab.Library -> LibraryFixture(prefs, tabs.grouped, tabs.libraryScrollRequest, ::change, { themeOpen = true }, { reader = it })
                MainTab.Browse -> BrowseFixture(tabs.browsePanel, { themeOpen = true }, { notice = "$it：Stage 0 使用内置样本，不请求文件或网络权限。" })
                MainTab.History -> HistoryFixture(tabs.historyScrollRequest, { themeOpen = true }, { reader = it })
                MainTab.Settings -> SettingsFixture(prefs, tabs.settingsSection, { tabs = tabs.copy(settingsSection = it) }, ::change, { themeOpen = true })
            } }
            if(themeOpen) ThemeSelectorDialog(prefs, dark, host.profile == CapabilityProfile.Ios, ::change) { themeOpen = false }
            notice?.let { text -> AlertDialog(onDismissRequest = { notice = null }, title = { Text("示范来源") }, text = { Text(text) }, confirmButton = { TextButton({ notice = null }) { Text("知道了") } }) }
        }
    }
}
