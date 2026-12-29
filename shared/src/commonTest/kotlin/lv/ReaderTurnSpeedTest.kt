package lv

import lv.reader.*

import kotlin.test.*

class ReaderTurnSpeedTest {
    @Test fun savedSelectionOverridesEitherViewerDefault() {
        for (fallback in ReaderAutoTurnMode.entries) {
            for (chosen in ReaderAutoTurnMode.entries) {
                assertEquals(chosen, readerAutoTurnMode(chosen.preferenceValue, fallback))
            }
        }
    }

    @Test fun unsetAndInvalidSelectionsRetainFirstUseDefault() {
        for (fallback in ReaderAutoTurnMode.entries) {
            for (value in listOf(0, -1, 3, Int.MIN_VALUE, Int.MAX_VALUE)) {
                assertEquals(fallback, readerAutoTurnMode(value, fallback))
            }
        }
    }

    @Test fun savedValuesStayStableAcrossEnumReordering() {
        assertEquals(1, ReaderAutoTurnMode.Scroll.preferenceValue)
        assertEquals(2, ReaderAutoTurnMode.Page.preferenceValue)
    }

    @Test fun horizontalSwipeRequiresFullDistanceInEitherDirection() {
        val pending = ReaderHoldGesture.Pending
        assertEquals(pending, pending.update(-199f, 0f, 200f, 10f))
        assertEquals(pending, pending.update(199f, 0f, 200f, 10f))
        assertEquals(ReaderHoldGesture.Scroll, pending.update(-200f, 0f, 200f, 10f))
        assertEquals(ReaderHoldGesture.Page, pending.update(200f, 0f, 200f, 10f))
    }

    @Test fun speedDragCannotSwitchModeEvenAfterLargeSidewaysDrift() {
        val pending = ReaderHoldGesture.Pending
        assertEquals(pending, pending.update(210f, 200f, 200f, 10f))
        val speed = pending.update(12f, 100f, 200f, 10f)
        assertEquals(ReaderHoldGesture.Speed, speed)
        assertEquals(speed, speed.update(-300f, 100f, 200f, 10f))
    }

    @Test fun centerAndLimits() {
        assertEquals(2f, readerTurnsPerSecond(0f), 0.0001f)
        assertEquals(12f, readerTurnsPerSecond(-1f), 0.0001f)
        assertEquals(1f / 60f, readerTurnsPerSecond(1f), 0.0001f)
        assertEquals(12f, readerTurnsPerSecond(-5f), 0.0001f)
        assertEquals(1f / 60f, readerTurnsPerSecond(5f), 0.0001f)
    }

    @Test fun continuouslySlowerFromTopToBottom() {
        for (step in -100 until 100) {
            assertTrue(readerTurnsPerSecond(step / 100f) > readerTurnsPerSecond((step + 1) / 100f))
        }
    }

    @Test fun twoNearbyTapsStopAndReset() {
        val taps = ReaderStopTapTracker()
        assertFalse(taps.tap(1000, 20f, 30f, 300, 50f))
        assertTrue(taps.tap(1200, 21f, 31f, 300, 50f))
        assertFalse(taps.tap(1300, 20f, 30f, 300, 50f))
    }

    @Test fun distantOrLateTapsDoNotStop() {
        val taps = ReaderStopTapTracker()
        assertFalse(taps.tap(1000, 20f, 30f, 300, 50f))
        assertFalse(taps.tap(1400, 20f, 30f, 300, 50f))
        assertFalse(taps.tap(1500, 200f, 300f, 300, 50f))
        assertTrue(taps.tap(1600, 200f, 300f, 300, 50f))
    }

    @Test fun restartingDoesNotReusePreviousTap() {
        val taps = ReaderStopTapTracker()
        taps.tap(1000, 20f, 30f, 300, 50f)
        taps.reset()
        assertFalse(taps.tap(1100, 20f, 30f, 300, 50f))
    }
}
