package lv.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import lv.*
import lv.navigation.MainTab

internal val fixtureBooks = listOf("连翻手势试验 · 8 页示范漫画", "海岸漫步", "森林手记", "城市素描", "冬日来信", "午后光影", "山间小路", "夜航星图")

@Composable
fun LibraryFixture(prefs: UiPreferences, grouped: Boolean, scrollRequest: Int, change: (UiPreferences) -> Unit, theme: () -> Unit, open: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val grid = prefs.listMode == 1
    val list = rememberLazyListState()
    val cells = rememberLazyGridState()
    LaunchedEffect(scrollRequest) { list.animateScrollToItem(0); cells.animateScrollToItem(0) }
    val books = fixtureBooks.filter { it.contains(query, ignoreCase = true) }
    Column(Modifier.fillMaxSize()) {
        SearchCapsule(Labels.library, query, { query = it }, grid, { change(prefs.copy(listMode = if(grid) 0 else 1)) }, theme)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if(grouped) "示范分组" else "全部", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("${books.size}", style = MaterialTheme.typography.labelLarge)
        }
        if(books.isEmpty()) EmptyFixture(Labels.library_empty)
        else if(grid) LazyVerticalGrid(GridCells.Adaptive(prefs.gridCellSize.dp), state = cells,
            modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(books, key = { it }) { title ->
                Card(onClick = { open(title) }, colors = CardDefaults.cardColors(containerColor = if(prefs.gridCards) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface)) {
                    Box(Modifier.fillMaxWidth().aspectRatio(0.72f).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${fixtureBooks.indexOf(title) + 1}".padStart(2, '0'), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text("LOCAL VIEWER", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, modifier = Modifier.padding(8.dp))
                }
            }
        } else LazyColumn(state = list, modifier = Modifier.weight(1f)) { items(books, key = { it }) { title ->
            FixtureRow(title, if(title == fixtureBooks.first()) "长按启动 · 纵向调速 · 横向切换" else "内置示范 · 无需文件授权", MainTab.Library) { open(title) }
        } }
    }
}
