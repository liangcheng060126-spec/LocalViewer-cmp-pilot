package lv

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.*
import lv.theme.*

class PaletteContractTest {
    private fun verify(id: Int, raw: List<Long>) {
        assertEquals(5, raw.size)
        val stops = raw.map { Color(it) }.sortedBy { it.luminance() }
        val light = paletteColorScheme(id, false)!!
        val dark = paletteColorScheme(id, true)!!
        val colorful = paletteColorScheme(id, true, true)!!
        assertEquals(stops[0], light.onSurface.takeUnless { id == 1 } ?: stops[0])
        assertEquals(stops[1], light.primary)
        assertEquals(stops[1], light.secondary)
        assertEquals(stops[0], light.tertiary)
        assertEquals(stops[3], light.primaryContainer)
        assertEquals(stops[4], light.surface)
        assertEquals(stops[0], light.inverseSurface)
        assertEquals(stops[0], dark.surface)
        assertEquals(stops[3], dark.primary)
        assertEquals(stops[2], dark.secondary)
        assertEquals(stops[4], dark.tertiary)
        assertEquals(stops[1], dark.primaryContainer)
        assertEquals(stops[4], dark.inverseSurface)
        assertEquals(stops[1], colorful.surface)
        assertEquals(stops[4], colorful.primary)
        assertEquals(stops[3], colorful.secondary)
        assertEquals(stops[2], colorful.primaryContainer)
        assertEquals(light.primary, light.surfaceTint)
        assertEquals(dark.primary, dark.surfaceTint)
        for(scheme in listOf(light, dark, colorful)) {
            assertTrue(scheme.surfaceContainerHigh.alpha > 0.99f)
            val blackContrast = contrast(scheme.primary, Color(0xFF0A0A0A))
            val whiteContrast = contrast(scheme.primary, Color.White)
            assertEquals(if(blackContrast >= whiteContrast) Color(0xFF0A0A0A) else Color.White, scheme.onPrimary)
        }
    }
    private fun contrast(a: Color, b: Color) = (maxOf(a.luminance(), b.luminance()) + 0.05f) / (minOf(a.luminance(), b.luminance()) + 0.05f)
    @Test fun palette01() = verify(1, listOf(0xFF002B36L, 0xFF586E75L, 0xFF657B83L, 0xFFEEE8D5L, 0xFFFDF6E3L))
    @Test fun palette02() = verify(2, listOf(0xFF002B36L, 0xFF073642L, 0xFF586E75L, 0xFF839496L, 0xFF93A1A1L))
    @Test fun palette03() = verify(3, listOf(0xFF23395BL, 0xFF406E8EL, 0xFF8EA8C3L, 0xFFCBF7EDL, 0xFFF4F4F9L))
    @Test fun palette04() = verify(4, listOf(0xFF2E4A3FL, 0xFF3D6F5DL, 0xFF7E9F8AL, 0xFFC2D1C8L, 0xFFF0F4F1L))
    @Test fun palette05() = verify(5, listOf(0xFF6B4226L, 0xFFC97C5DL, 0xFFE7AD99L, 0xFFF2D0A9L, 0xFFF9EAE1L))
    @Test fun palette06() = verify(6, listOf(0xFF0D1B2AL, 0xFF1B263BL, 0xFF415A77L, 0xFF778DA9L, 0xFFE0E1DDL))
    @Test fun palette07() = verify(7, listOf(0xFF2A1E5CL, 0xFF643173L, 0xFF8B5FBFL, 0xFFD9BBF9L, 0xFFF1EAFFL))
    @Test fun palette08() = verify(8, listOf(0xFF05668DL, 0xFF028090L, 0xFF00A896L, 0xFF02C39AL, 0xFFF0F3BDL))
    @Test fun palette09() = verify(9, listOf(0xFF2D3142L, 0xFF4F5D75L, 0xFFBFC0C0L, 0xFFFFFFFFL, 0xFFEF8354L))
    @Test fun palette10() = verify(10, listOf(0xFF3A3335L, 0xFFD81E5BL, 0xFFF0544FL, 0xFFFDF0D5L, 0xFFC6D8D3L))
    @Test fun palette11() = verify(11, listOf(0xFF001524L, 0xFF15616DL, 0xFFFFECD1L, 0xFFFF7D00L, 0xFF78290FL))
    @Test fun palette12() = verify(12, listOf(0xFF36213EL, 0xFF554971L, 0xFF63768DL, 0xFF8AC6D0L, 0xFFB8F3FFL))
    @Test fun palette13() = verify(13, listOf(0xFF5E503FL, 0xFFC6AC8FL, 0xFFEAE0D5L, 0xFFC1BDB3L, 0xFFA9927DL))
    @Test fun palette14() = verify(14, listOf(0xFF0B132BL, 0xFF1C2541L, 0xFF3A506BL, 0xFF5BC0BEL, 0xFF6FFFE9L))
    @Test fun palette15() = verify(15, listOf(0xFF3E2723L, 0xFF6D4C41L, 0xFFA1887FL, 0xFFD7CCC8L, 0xFFF5F5F5L))
    @Test fun palette16() = verify(16, listOf(0xFF2D2A32L, 0xFFF49FB6L, 0xFFFFD6A5L, 0xFFFFF1E6L, 0xFF90DBF4L))
    @Test fun palette17() = verify(17, listOf(0xFF0B3D2EL, 0xFF12664FL, 0xFF13A571L, 0xFF7FD1B9L, 0xFFE8F6EFL))
    @Test fun palette18() = verify(18, listOf(0xFF2B2D42L, 0xFF8D99AEL, 0xFFF2D0D9L, 0xFFF9EAEAL, 0xFFEDF2F4L))
    @Test fun palette19() = verify(19, listOf(0xFF2C0735L, 0xFF6A0572L, 0xFFAB83A1L, 0xFFEBD4E8L, 0xFFF7F2F9L))
    @Test fun palette20() = verify(20, listOf(0xFF0F4C5CL, 0xFF56A3A6L, 0xFFFFC86EL, 0xFFFF9F1CL, 0xFFFFEBCBL))
    @Test fun palette21() = verify(21, listOf(0xFF1B232AL, 0xFF2D4A53L, 0xFF86B3C4L, 0xFFD0E4EEL, 0xFFF7FBFFL))
    @Test fun palette22() = verify(22, listOf(0xFF2F3E46L, 0xFF354F52L, 0xFF52796FL, 0xFF84A98CL, 0xFFCAD2C5L))
    @Test fun palette23() = verify(23, listOf(0xFF403D39L, 0xFFE0AFA0L, 0xFFF2E9E4L, 0xFFA3C4BCL, 0xFF6B9080L))
    @Test fun palette24() = verify(24, listOf(0xFF463F3AL, 0xFFE0AFA0L, 0xFFF4F3EEL, 0xFFBCB8B1L, 0xFF8A817CL))
    @Test fun palette25() = verify(25, listOf(0xFF14213DL, 0xFF1F3C88L, 0xFFA8DADCL, 0xFFF1FAEEL, 0xFFE9C46AL))
    @Test fun palette26() = verify(26, listOf(0xFF2A1A3DL, 0xFF5C2A9DL, 0xFFD90368L, 0xFFF3C4FBL, 0xFFFFE5ECL))
    @Test fun palette27() = verify(27, listOf(0xFF0E0E10L, 0xFF1E1E24L, 0xFF4E4E50L, 0xFFD3D3D3L, 0xFFFFFFFFL))
    @Test fun palette28() = verify(28, listOf(0xFF3A4E48L, 0xFF5E7C5EL, 0xFFA7C4A0L, 0xFFE3F2E1L, 0xFFF8FFF4L))
    @Test fun palette29() = verify(29, listOf(0xFF16324FL, 0xFF1E6091L, 0xFF3A86FFL, 0xFFA9DEF9L, 0xFFEAF4FFL))
    @Test fun palette30() = verify(30, listOf(0xFF2D1E2FL, 0xFFEDAE49L, 0xFFF9DF74L, 0xFFF6E7CBL, 0xFFFEF9E7L))
    @Test fun palette31() = verify(31, listOf(0xFF120309L, 0xFF2E0F15L, 0xFF5B2333L, 0xFFA33F64L, 0xFFF7CAD0L))
    @Test fun palette32() = verify(32, listOf(0xFF1F2833L, 0xFF2C5F2DL, 0xFF97BC62L, 0xFFC5DCA0L, 0xFFF1F7EDL))
    @Test fun palette33() = verify(33, listOf(0xFF2D2D44L, 0xFFB8E1FFL, 0xFFEFB0C9L, 0xFFFFE0ACL, 0xFFFFF7DFL))
    @Test fun palette34() = verify(34, listOf(0xFF0B0A10L, 0xFF00F5D4L, 0xFF00BBF9L, 0xFFFEE440L, 0xFFF15BB5L))
    @Test fun palette35() = verify(35, listOf(0xFF1F1F1FL, 0xFF5C4033L, 0xFFCBB59DL, 0xFFE6CCB2L, 0xFFFAEDCDL))
    @Test fun palette36() = verify(36, listOf(0xFF00171FL, 0xFF003459L, 0xFF007EA7L, 0xFF00A8E8L, 0xFFE6F8FFL))
    @Test fun palette37() = verify(37, listOf(0xFF2E2137L, 0xFF7B2CBFL, 0xFFC77DFFL, 0xFFF3D1F4L, 0xFFFFF0F6L))
    @Test fun palette38() = verify(38, listOf(0xFF2A2D34L, 0xFF774936L, 0xFFB07D62L, 0xFFFFE6A7L, 0xFFFFF4D6L))
    @Test fun palette39() = verify(39, listOf(0xFF0A0A0AL, 0xFF3D5A80L, 0xFF98C1D9L, 0xFFE0FBFCL, 0xFFEE6C4DL))
    @Test fun palette40() = verify(40, listOf(0xFF0B132BL, 0xFF1C2541L, 0xFF3A506BL, 0xFF5BC0BEL, 0xFFCFF9FFL))
    @Test fun palette41() = verify(41, listOf(0xFF2B193DL, 0xFF5E315BL, 0xFF964F8EL, 0xFFE7C5EBL, 0xFFFFF0FFL))
    @Test fun palette42() = verify(42, listOf(0xFF2D3142L, 0xFFEF476FL, 0xFFFFD166L, 0xFF06D6A0L, 0xFF118AB2L))
    @Test fun palette43() = verify(43, listOf(0xFF3D2C2EL, 0xFF8C5E58L, 0xFFC17C74L, 0xFFE6B8A2L, 0xFFFFF0E6L))
    @Test fun palette44() = verify(44, listOf(0xFF1E2D2FL, 0xFF2D3E40L, 0xFF5B8A8FL, 0xFF9ACBD0L, 0xFFEAF0F1L))
    @Test fun palette45() = verify(45, listOf(0xFF2D2424L, 0xFF5C3D2EL, 0xFFB85C38L, 0xFFE0C097L, 0xFFF7E2D5L))
    @Test fun palette46() = verify(46, listOf(0xFF2F1B25L, 0xFF6B2737L, 0xFFC05746L, 0xFFFDB07DL, 0xFFFFE7D1L))
    @Test fun palette47() = verify(47, listOf(0xFF1E2D2FL, 0xFF2D4D4FL, 0xFF6BCB77L, 0xFFB8E6C8L, 0xFFF2FFF7L))
    @Test fun palette48() = verify(48, listOf(0xFF1A1423L, 0xFF372549L, 0xFF774C60L, 0xFFB75D69L, 0xFFEACDC2L))
    @Test fun palette49() = verify(49, listOf(0xFF0F2027L, 0xFF203A43L, 0xFF2C5364L, 0xFF88D498L, 0xFFE8F6EFL))
    @Test fun palette50() = verify(50, listOf(0xFF0F0F0FL, 0xFF3D3D3DL, 0xFF7A7A7AL, 0xFFBFD200L, 0xFFE9F5A6L))
    @Test fun palette51() = verify(51, listOf(0xFF2C1A1DL, 0xFF6E294EL, 0xFFB66AAEL, 0xFFF5C0C0L, 0xFFFFF1F3L))
    @Test fun palette52() = verify(52, listOf(0xFF132A13L, 0xFF31572CL, 0xFF4F772DL, 0xFF90A955L, 0xFFECF39EL))
    @Test fun palette53() = verify(53, listOf(0xFF0B132BL, 0xFF1C2541L, 0xFF3A86FFL, 0xFFFF6B6BL, 0xFFFFD6A5L))
    @Test fun palette54() = verify(54, listOf(0xFF2F3E46L, 0xFF52796FL, 0xFFCAD2C5L, 0xFFE9F5DBL, 0xFFCCD5AEL))
    @Test fun palette55() = verify(55, listOf(0xFF0D0C1DL, 0xFF232946L, 0xFFB8C1ECL, 0xFFEAEAEAL, 0xFFF6F7F8L))
    @Test fun palette56() = verify(56, listOf(0xFF3B2C35L, 0xFFA53860L, 0xFFF49C6EL, 0xFFFFD6A5L, 0xFFFFF1E6L))
    @Test fun palette57() = verify(57, listOf(0xFF0B1D26L, 0xFF1B3A4BL, 0xFF74C69DL, 0xFFB7E4C7L, 0xFFE9F5DBL))
    @Test fun palette58() = verify(58, listOf(0xFF220C10L, 0xFF4A2040L, 0xFF6D2E46L, 0xFFF3A712L, 0xFFFFF2B2L))
    @Test fun palette59() = verify(59, listOf(0xFF0D1B2AL, 0xFF1B263BL, 0xFF4C6E91L, 0xFFC57B57L, 0xFFFFD9C0L))
    @Test fun palette60() = verify(60, listOf(0xFF0B132BL, 0xFF1B3A4BL, 0xFF2E8A99L, 0xFF98C1D9L, 0xFFF1FAFFL))
    @Test fun palette61() = verify(61, listOf(0xFF2E2A24L, 0xFF6A8E7FL, 0xFFA7C957L, 0xFFF4ACB7L, 0xFFFFE5ECL))
    @Test fun palette62() = verify(62, listOf(0xFF0D1B2AL, 0xFF415A77L, 0xFF778DA9L, 0xFFC2D3E9L, 0xFFF1F5FFL))
    @Test fun palette63() = verify(63, listOf(0xFF2A2A2AL, 0xFF5D5A58L, 0xFFC89B3CL, 0xFFE6C57BL, 0xFFFFF3C4L))
    @Test fun palette64() = verify(64, listOf(0xFF1B2D2AL, 0xFF2E4F4FL, 0xFF84A98CL, 0xFFCAD2C5L, 0xFFF0EFEBL))
    @Test fun palette65() = verify(65, listOf(0xFF14213DL, 0xFF1F3C88L, 0xFFA8DADCL, 0xFFFFE066L, 0xFFFFF6D5L))
    @Test fun palette66() = verify(66, listOf(0xFF344E41L, 0xFF3A5A40L, 0xFF588157L, 0xFFA3B18AL, 0xFFDAD7CDL))
    @Test fun palette67() = verify(67, listOf(0xFF012A4AL, 0xFF01497CL, 0xFF2A6F97L, 0xFF61A5C2L, 0xFFA9D6E5L))
    @Test fun palette68() = verify(68, listOf(0xFF212529L, 0xFF495057L, 0xFFADB5BDL, 0xFFDEE2E6L, 0xFFF8F9FAL))
    @Test fun palette69() = verify(69, listOf(0xFF03045EL, 0xFF0077B6L, 0xFF00B4D8L, 0xFF90E0EFL, 0xFFCAF0F8L))

    @Test fun dynamicAndOutOfRangeReturnNull() { for(id in listOf(Int.MIN_VALUE, -1, 0, 70, Int.MAX_VALUE)) assertNull(paletteColorScheme(id, false)) }
    @Test fun solarizedFollowMapping() {
        assertEquals(1, selectedPaletteForTheme(1, -1, false)); assertEquals(2, selectedPaletteForTheme(1, -1, true))
        assertEquals(21, selectedPaletteForTheme(22, 21, true)); assertEquals(0, selectedPaletteForTheme(22, 0, true))
    }
    @Test fun solarizedForeground() { assertEquals(Color(0xFF586E75), paletteColorScheme(1, false)!!.onSurface); assertEquals(Color(0xFF93A1A1), paletteColorScheme(2, true, true)!!.onSurface) }
    @Test fun iosDynamicFallbackDoesNotRewriteSelection() {
        val p = UiPreferences(lightPalette = 0, darkPalette = 0)
        assertEquals(paletteColorScheme(22, false, true).toString(), resolveEhColorScheme(p, false).toString())
        assertEquals(paletteColorScheme(21, true, true).toString(), resolveEhColorScheme(p, true).toString()); assertEquals(0, p.lightPalette)
    }
    @Test fun unknownSavedPaletteUsesSameExplicitFallback() { assertEquals(resolveEhColorScheme(UiPreferences(lightPalette=0), false).toString(), resolveEhColorScheme(UiPreferences(lightPalette=999), false).toString()) }
    @Test fun amoledOnlyWhenColorfulOff() {
        assertEquals(Color.Black, resolveEhColorScheme(UiPreferences(blackDark=true,colorfulDark=false), true).surface)
        assertNotEquals(Color.Black, resolveEhColorScheme(UiPreferences(blackDark=true,colorfulDark=true), true).surface)
    }
    @Test fun solarizedAmoledRetainsSolarizedInk() { assertEquals(Color(0xFF93A1A1), resolveEhColorScheme(UiPreferences(lightPalette=1,darkPalette=-1,blackDark=true,colorfulDark=false),true).onSurface) }
    @Test fun defaultBackgroundObeysColorfulAndAmoled() {
        assertEquals(Color.White, resolveEhColorScheme(UiPreferences(defaultBackground=true,colorfulDark=false),false).surface)
        assertEquals(Color(0xFF2A2A2A), resolveEhColorScheme(UiPreferences(defaultBackground=true,colorfulDark=false),true).surface)
        assertEquals(Color.Black, resolveEhColorScheme(UiPreferences(defaultBackground=true,colorfulDark=false,blackDark=true),true).surface)
        assertNotEquals(Color.White, resolveEhColorScheme(UiPreferences(defaultBackground=true,colorfulDark=true),false).surface)
    }
    @Test fun originalLightMenuOrderAndWrapping() {
        assertEquals(listOf(0,1)+(3..69),ThemeChoices.color_theme_values)
        assertEquals(69,ThemeChoices.color_theme_entries.size)
        assertEquals(69 to 21,ThemeChoices.next(0,21,false,-1))
        assertEquals(0 to 21,ThemeChoices.next(69,21,false,1))
    }
    @Test fun originalDarkMenuOrderAndWrapping() {
        assertEquals(listOf(-1,0,2)+(3..69),ThemeChoices.dark_color_theme_values)
        assertEquals(70,ThemeChoices.dark_color_theme_entries.size)
        assertEquals(22 to 0,ThemeChoices.next(22,69,true,1))
        assertEquals(22 to 69,ThemeChoices.next(22,0,true,-1))
    }
    @Test fun followDarkCyclesLightWithoutStoppingAtMinusOne() { assertEquals(23 to -1,ThemeChoices.next(22,-1,true,1)) }
}
