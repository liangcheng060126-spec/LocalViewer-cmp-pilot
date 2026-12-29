package lv.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import lv.navigation.MainTab
import lv.navigation.icon

@Composable
fun SearchCapsule(title: String, query: String, changeQuery: (String) -> Unit, grid: Boolean, toggleGrid: () -> Unit, theme: () -> Unit) {
    Row(Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth()
        .clip(RoundedCornerShape(32.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically) {
        TextButton(theme) { Text("☰", color = MaterialTheme.colorScheme.onSurface) }
        TextField(query, changeQuery, Modifier.weight(1f), singleLine = true,
            placeholder = { Text("搜索$title") }, colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent))
        TextButton(toggleGrid) { Text(if(grid) "☷" else "▦", color = MaterialTheme.colorScheme.onSurface) }
    }
}

@Composable
fun FixtureRow(title: String, subtitle: String, tab: MainTab, click: () -> Unit) {
    ListItem(headlineContent = { Text(title) }, supportingContent = { Text(subtitle) },
        leadingContent = { Icon(tab.icon(false), null) }, trailingContent = { Text("›") }, modifier = Modifier.clickable(onClick = click))
}

@Composable
fun EmptyFixture(title: String) {
    Box(Modifier.fillMaxWidth().heightIn(min = 220.dp), contentAlignment = Alignment.Center) {
        Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
