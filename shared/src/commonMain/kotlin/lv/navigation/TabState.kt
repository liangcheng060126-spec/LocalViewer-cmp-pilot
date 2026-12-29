package lv.navigation

enum class MainTab { Library, Browse, History, Settings }
data class TabState(
    val selected: MainTab = MainTab.Library,
    val browsePanel: Boolean = false,
    val libraryScrollRequest: Int = 0,
    val historyScrollRequest: Int = 0,
    val grouped: Boolean = false,
    val settingsSection: String? = null,
) {
    fun select(tab: MainTab): TabState = if (tab != selected) copy(selected = tab, browsePanel = false) else when(tab) {
        MainTab.Library -> copy(libraryScrollRequest = libraryScrollRequest + 1)
        MainTab.History -> copy(historyScrollRequest = historyScrollRequest + 1)
        MainTab.Browse -> copy(browsePanel = !browsePanel)
        MainTab.Settings -> copy(settingsSection = null)
    }
    fun libraryLongPress() = copy(selected = MainTab.Library, grouped = !grouped, browsePanel = false)
}
fun useNavigationRail(width: Int) = width >= 600
fun railSpacing(width: Int) = if (width >= 840) 12 else 4
