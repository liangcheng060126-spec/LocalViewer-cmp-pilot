package lv.reader

import kotlin.math.abs
import kotlin.math.pow

internal enum class ReaderAutoTurnMode(val preferenceValue: Int) {
    Scroll(1),
    Page(2),
}

/** Unknown or unset preferences retain the viewer's original first-use default. */
internal fun readerAutoTurnMode(saved: Int, fallback: ReaderAutoTurnMode): ReaderAutoTurnMode = when (saved) {
    1 -> ReaderAutoTurnMode.Scroll
    2 -> ReaderAutoTurnMode.Page
    else -> fallback
}

internal enum class ReaderHoldGesture(val mode: ReaderAutoTurnMode? = null) {
    Pending,
    Speed,
    Scroll(ReaderAutoTurnMode.Scroll),
    Page(ReaderAutoTurnMode.Page),
}

/** Lock the first clear axis so drifting sideways during speed adjustment cannot switch modes. */
internal fun ReaderHoldGesture.update(dx: Float, dy: Float, horizontalThreshold: Float, touchSlop: Float): ReaderHoldGesture {
    if (this != ReaderHoldGesture.Pending) return this
    val horizontal = abs(dx)
    val vertical = abs(dy)
    return when {
        horizontal >= horizontalThreshold && horizontal > vertical * 1.25f ->
            if (dx < 0f) ReaderHoldGesture.Scroll else ReaderHoldGesture.Page
        vertical > touchSlop && vertical > horizontal * 1.25f -> ReaderHoldGesture.Speed
        else -> ReaderHoldGesture.Pending
    }
}

/** Signed rail position: top -1, initial speed 0, bottom +1. */
internal fun readerTurnsPerSecond(position: Float): Float {
    val p = position.coerceIn(-1f, 1f)
    // The slow end allows a full minute per page while keeping the center at 2/s.
    return 2f * if (p < 0f) 6f.pow(-p) else (1f / 120f).pow(p)
}

/** Only used while auto-turn is active; ordinary taps never wait for another tap. */
internal class ReaderStopTapTracker {
    private var time: Long? = null
    private var x = 0f
    private var y = 0f

    fun tap(now: Long, px: Float, py: Float, timeout: Long, slop: Float): Boolean {
        val previous = time
        val stop = previous != null && now - previous in 0..timeout &&
            (px - x) * (px - x) + (py - y) * (py - y) <= slop * slop
        time = if (stop) null else now
        x = px
        y = py
        return stop
    }

    fun reset() { time = null }
}
