package lv.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import lv.Labels
import lv.navigation.MainTab

@Composable
fun HistoryFixture(scrollRequest: Int, theme: () -> Unit, open: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var empty by rememberSaveable { mutableStateOf(false) }
    var grid by rememberSaveable { mutableStateOf(false) }
    val list = rememberLazyListState()
    LaunchedEffect(scrollRequest) { list.animateScrollToItem(0) }
    val titles = if(empty) emptyList() else fixtureBooks.take(3).filter { it.contains(query, true) }
    Column(Modifier.fillMaxSize()) {
        SearchCapsule(Labels.history, query, { query = it }, grid, { grid = !grid }, theme)
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!empty, { empty = false }, label = { Text("全部") })
            FilterChip(empty, { empty = true }, label = { Text("空态示例") })
        }
        if(titles.isEmpty()) EmptyFixture("没有历史记录")
        else LazyColumn(state = list) {
            item { Text("今天 · 示例", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(16.dp)) }
            items(titles) { title ->
                if(grid) Card(onClick = { open(title) }, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Column(Modifier.padding(20.dp)) { Text(title, style = MaterialTheme.typography.titleMedium); Text("阅读进度 1 / 8 · 内置样本") }
                } else FixtureRow(title, "阅读进度 1 / 8 · 内置样本", MainTab.History) { open(title) }
            }
        }
    }
}
