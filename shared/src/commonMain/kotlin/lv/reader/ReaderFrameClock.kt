package lv.reader

/** Original host frame integration, extracted for deterministic 60/120 Hz replay. */
internal class ReaderFrameClock(startNanos: Long, initialMode: ReaderAutoTurnMode) {
    private var previous = startNanos
    private var previousMode = initialMode
    var credit = 1f
        private set
    var dt = 0f
        private set

    fun frame(nowNanos: Long, mode: ReaderAutoTurnMode) {
        dt = ((nowNanos - previous) / 1_000_000_000f).coerceIn(0f, 0.1f)
        previous = nowNanos
        if(mode != previousMode) { credit = 0f; previousMode = mode }
    }

    fun consumeTurn(rate: Float): Boolean {
        credit = (credit + dt * rate).coerceAtMost(2f)
        if(credit < 1f) return false
        credit -= 1f
        return true
    }
}
