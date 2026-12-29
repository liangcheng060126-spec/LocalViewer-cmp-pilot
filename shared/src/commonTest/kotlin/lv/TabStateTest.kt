package lv

import kotlin.test.*
import lv.navigation.*

class TabStateTest {
    @Test fun fourTabsAndOriginalOrder() { assertEquals(listOf("图库","浏览","历史","设置"),MainTab.entries.map { it.label() }) }
    @Test fun libraryReselectRequestsScroll() { assertEquals(1,TabState().select(MainTab.Library).libraryScrollRequest) }
    @Test fun historyReselectRequestsScroll() { assertEquals(1,TabState(selected=MainTab.History).select(MainTab.History).historyScrollRequest) }
    @Test fun browseReselectTogglesPanel() { val state=TabState(selected=MainTab.Browse); assertTrue(state.select(MainTab.Browse).browsePanel); assertFalse(state.select(MainTab.Browse).select(MainTab.Browse).browsePanel) }
    @Test fun leavingBrowseClosesPanel() { assertFalse(TabState(selected=MainTab.Browse,browsePanel=true).select(MainTab.History).browsePanel) }
    @Test fun libraryLongPressSelectsAndGroupsExactlyOnce() { val next=TabState(selected=MainTab.Browse).libraryLongPress(); assertTrue(next.grouped); assertEquals(MainTab.Library,next.selected); assertEquals(0,next.libraryScrollRequest) }
    @Test fun longPressGroupingCycles() { assertFalse(TabState().libraryLongPress().libraryLongPress().grouped) }
    @Test fun settingsReselectPopsToRoot() { assertNull(TabState(selected=MainTab.Settings,settingsSection="常规").select(MainTab.Settings).settingsSection) }
    @Test fun tabSwitchKeepsSettingsStackUntilReselect() { assertEquals("常规",TabState(selected=MainTab.Library,settingsSection="常规").select(MainTab.Settings).settingsSection) }
    @Test fun railBoundary599And600() { assertFalse(useNavigationRail(599));assertTrue(useNavigationRail(600)) }
    @Test fun spacingBoundary839And840() { assertEquals(4,railSpacing(839));assertEquals(12,railSpacing(840)) }
    @Test fun originalDefaults() {
        val p=UiPreferences()
        assertEquals(-1,p.theme);assertEquals(22,p.lightPalette);assertEquals(21,p.darkPalette)
        assertFalse(p.defaultBackground);assertTrue(p.colorfulDark);assertFalse(p.blackDark);assertFalse(p.gridCards)
        assertEquals(0,p.launchPage);assertEquals(1,p.listMode);assertEquals(100,p.gridCellSize);assertFalse(p.enableSecure)
        assertEquals(5,p.browseContentMode);assertFalse(p.persistMainNav)
        assertEquals(0,p.readerPosition);assertEquals(0,p.readerImageMode);assertEquals(0,p.readerEbookMode)
    }
    @Test fun emptyStoreUsesDefaults() { assertEquals(UiPreferences(),UiPreferences.load { null }) }
    @Test fun independentStoreRoundTrip() {
        val p=UiPreferences(theme=2,lightPalette=69,darkPalette=-1,gridCards=true,enableSecure=true,readerPosition=-8550,readerImageMode=2)
        assertEquals(p,UiPreferences.load(p.values()::get))
    }
    @Test fun malformedStoreAndUnknownPalette() {
        val data=mapOf("theme_2" to "99","grid_cell_size" to "oops","enable_secure" to "maybe","color_palette" to "999","reader_auto_turn_position" to "20000")
        val p=UiPreferences.load(data::get);assertEquals(-1,p.theme);assertEquals(100,p.gridCellSize);assertFalse(p.enableSecure);assertEquals(999,p.lightPalette);assertEquals(10000,p.readerPosition)
    }
    @Test fun themeExplicitValues() { assertFalse(UiPreferences(theme=1).dark(true));assertTrue(UiPreferences(theme=2).dark(false));assertTrue(UiPreferences().dark(true));assertFalse(UiPreferences().dark(false)) }
    @Test fun originalReaderKeysAreSeparate() { val m=UiPreferences(readerImageMode=1,readerEbookMode=2).values();assertEquals("1",m["image_auto_turn_mode"]);assertEquals("2",m["ebook_auto_turn_mode"]) }
}
