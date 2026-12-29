package lv.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import lv.*
import lv.navigation.MainTab
import lv.navigation.icon
import lv.theme.PreferenceSwitch

@Composable
fun SettingsFixture(prefs: UiPreferences, section: String?, changeSection: (String?) -> Unit, change: (UiPreferences) -> Unit, theme: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(section ?: Labels.settings) }, navigationIcon = {
            TextButton({ if(section != null) changeSection(null) else theme() }) { Text(if(section != null) "‹" else "☰") }
        }, windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if(section == null) listOf("常规", "来源", "隐私", "下载", "高级", "关于").forEach { title ->
                ListItem(headlineContent = { Text(title) }, leadingContent = { Icon(MainTab.Settings.icon(true), null) }, trailingContent = { Text("›") }, modifier = Modifier.clickable { changeSection(title) })
            } else when(section) {
                "常规" -> {
                    ListItem(headlineContent = { Text(Labels.theme_selector) }, supportingContent = { Text("${ThemeChoices.name(prefs.lightPalette)} / ${ThemeChoices.name(prefs.darkPalette)}") }, modifier = Modifier.clickable(onClick = theme))
                    PreferenceSwitch(Labels.grid_cards, prefs.gridCards) { change(prefs.copy(gridCards = it)) }
                    PreferenceSwitch("网格布局", prefs.listMode == 1) { change(prefs.copy(listMode = if(it) 1 else 0)) }
                }
                "隐私" -> {
                    PreferenceSwitch("后台隐私保护", prefs.enableSecure) { change(prefs.copy(enableSecure = it)) }
                    ListItem(headlineContent = { Text("默认关闭") }, supportingContent = { Text("开启后失活遮挡任务预览；返回前台不会启动连翻。") })
                }
                "关于" -> ListItem(headlineContent = { Text("LocalViewer CMP 0.1.0 (1)") }, supportingContent = { Text("GPL-3.0 · Stage 0 内置样本\n69 套原版色板 · 共享 Compose UI") })
                else -> ListItem(headlineContent = { Text("${section} · Stage 0") }, supportingContent = { Text("此原型使用内置示范数据。真实来源、下载和高级能力在后续阶段接入。") })
            }
        }
    }
}
