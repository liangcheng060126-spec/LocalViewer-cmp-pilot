package lv.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import lv.Labels
import lv.navigation.MainTab

@Composable
fun BrowseFixture(panel: Boolean, theme: () -> Unit, show: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var grid by rememberSaveable { mutableStateOf(false) }
    val sources = listOf("内部存储" to "存储 · 示例", "示范书架" to "文件夹 · 内置样本", "WebDAV" to "网络 · 未连接", "SMB" to "网络 · 未连接").filter { it.first.contains(query, true) }
    Column(Modifier.fillMaxSize()) {
        SearchCapsule(Labels.browse, query, { query = it }, grid, { grid = !grid }, theme)
        if(panel) Surface(Modifier.fillMaxWidth().padding(12.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(16.dp)) { Text("来源面板", style = MaterialTheme.typography.titleMedium); Text("再次点击浏览可收起。示范来源不会访问真实文件或网络。") }
        }
        if(sources.isEmpty()) EmptyFixture("没有来源")
        else if(grid) LazyVerticalGrid(GridCells.Adaptive(160.dp), contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sources) { (name, detail) -> Card(onClick = { show(name) }) { Column(Modifier.padding(16.dp)) { Text(name, style = MaterialTheme.typography.titleMedium); Text(detail, style = MaterialTheme.typography.bodySmall) } } }
        } else LazyColumn { items(sources.size) { index -> val (name, detail) = sources[index]; FixtureRow(name, detail, MainTab.Browse) { show(name) } } }
    }
}
