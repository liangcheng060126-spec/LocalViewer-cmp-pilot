package lv

import kotlin.test.*
import lv.reader.*

class ReaderFrameClockTest {
    @Test fun firstFrameHasOneTurnCredit() {
        val clock = ReaderFrameClock(0,ReaderAutoTurnMode.Page)
        clock.frame(0,ReaderAutoTurnMode.Page)
        assertTrue(clock.consumeTurn(2f));assertEquals(0f,clock.credit)
    }
    @Test fun longPauseIsCappedAt100ms() {
        val clock = ReaderFrameClock(0,ReaderAutoTurnMode.Page)
        clock.frame(5_000_000_000,ReaderAutoTurnMode.Page)
        assertEquals(0.1f,clock.dt);assertTrue(clock.consumeTurn(12f));assertEquals(1f,clock.credit)
    }
    @Test fun backwardsClockHasZeroDelta() {
        val clock = ReaderFrameClock(100,ReaderAutoTurnMode.Page);clock.frame(90,ReaderAutoTurnMode.Page);assertEquals(0f,clock.dt)
    }
    @Test fun modeSwitchDiscardsAccumulatedCredit() {
        val clock = ReaderFrameClock(0,ReaderAutoTurnMode.Scroll)
        clock.frame(0,ReaderAutoTurnMode.Page)
        assertFalse(clock.consumeTurn(2f));assertEquals(0f,clock.credit)
    }
    @Test fun sameTimelineAt60And120Hz() {
        fun run(hz: Int): Int {
            val clock=ReaderFrameClock(0,ReaderAutoTurnMode.Page)
            var pages=0
            for(frame in 0..hz*10) { clock.frame(frame*1_000_000_000L/hz,ReaderAutoTurnMode.Page);if(clock.consumeTurn(2f)) pages++ }
            return pages
        }
        val at60=run(60);val at120=run(120)
        assertTrue(at60 in 20..21);assertTrue(at120 in 20..21);assertTrue(kotlin.math.abs(at60-at120)<=1)
    }
    @Test fun lockedModeSurvivesLaterVerticalOrHorizontalDrift() {
        val lock=ReaderHoldGesture.Pending.update(-200f,0f,200f,10f)
        assertEquals(ReaderHoldGesture.Scroll,lock)
        assertEquals(lock,lock.update(400f,900f,200f,10f))
    }
    @Test fun exactOriginalOverlayWording() {
        assertEquals(listOf("滚动模式","翻页模式","展开调速面板","按行滚动","按页滚动"), listOf(Labels.reader_auto_turn_scroll,Labels.reader_auto_turn_page,Labels.reader_auto_turn_expand,Labels.reader_auto_turn_line,Labels.reader_auto_turn_page_scroll))
    }
    @Test fun speedLabelsFormatWithoutJvmLocale() {
        assertEquals("1.00×",formatReaderMultiplier(1f))
        assertEquals("6.00×",formatReaderMultiplier(6f))
        assertEquals("0.008×",formatReaderMultiplier(1f/120f))
    }
}
