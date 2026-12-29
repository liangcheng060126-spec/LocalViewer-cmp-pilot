package lv.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScaffold(state: TabState, change: (TabState) -> Unit, content: @Composable (MainTab) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val savedState = rememberSaveableStateHolder()
        val width = maxWidth.value.toInt()
        val rail = useNavigationRail(width)
        @Composable fun navIcon(tab: MainTab) {
            val selected = state.selected == tab
            Icon(tab.icon(selected), tab.label(), modifier = if(tab == MainTab.Library) Modifier.combinedClickable(
                onClick = { change(state.select(tab)) }, onLongClick = { change(state.libraryLongPress()) },
            ) else Modifier)
        }
        Scaffold(contentWindowInsets = WindowInsets(0,0,0,0), bottomBar = {
            if (!rail) NavigationBar {
                MainTab.entries.forEach { tab -> NavigationBarItem(
                    selected = state.selected == tab, onClick = { change(state.select(tab)) }, icon = { navIcon(tab) },
                    label = { Text(tab.label()) }, colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary)) }
            }
        }) { padding ->
            Row(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                if(rail) NavigationRail(Modifier.fillMaxHeight()) {
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(railSpacing(width).dp)) {
                        MainTab.entries.forEach { tab -> NavigationRailItem(
                            selected = state.selected == tab, onClick = { change(state.select(tab)) }, icon = { navIcon(tab) },
                            label = { Text(tab.label()) }, colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary)) }
                    }
                    Spacer(Modifier.weight(1f))
                }
                AnimatedContent(state.selected, Modifier.weight(1f).fillMaxHeight(), transitionSpec = { tabMotion() }) { tab ->
                    savedState.SaveableStateProvider(tab.name) { content(tab) }
                }
            }
        }
    }
}
