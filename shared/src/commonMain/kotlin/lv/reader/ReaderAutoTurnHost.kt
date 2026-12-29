package lv.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.MutableState
import lv.Labels
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

internal val LocalReaderAutoTurnActive = staticCompositionLocalOf { false }
internal val LocalReaderAutoTurnOwnsHold = staticCompositionLocalOf { false }

/** A stable parent owns the hold, so replacing a page cannot cancel playback. */
@Composable
internal fun ReaderAutoTurnHost(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    documentKey: Any = Unit,
    onStart: () -> Unit = {},
    forwardAt: (Offset) -> Boolean = { true },
    onTurn: suspend (Boolean) -> Boolean,
    onContinuousScroll: (suspend (Boolean, Float, Float) -> Boolean)? = null,
    allowModeSwitch: Boolean = false,
    defaultMode: ReaderAutoTurnMode = if (onContinuousScroll == null) ReaderAutoTurnMode.Page else ReaderAutoTurnMode.Scroll,
    modePreference: MutableState<Int>? = null,
    positionPreference: MutableState<Int>,
    horizontalThresholdPx: Float,
    lineScroll: Boolean = false,
    onModeChosen: (ReaderAutoTurnMode) -> Unit = {},
    stopPlayback: Boolean = false,
    onPageActions: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var active by remember(documentKey) { mutableStateOf(false) }
    var holding by remember(documentKey) { mutableStateOf(false) }
    var panelExpanded by remember(documentKey) { mutableStateOf(false) }
    var panelTouched by remember { mutableStateOf(false) }
    var panelInteraction by remember { mutableIntStateOf(0) }
    var forward by rememberSaveable(documentKey) { mutableStateOf(true) }
    var position by rememberSaveable(documentKey) { mutableFloatStateOf(0f) }
    var mode by remember(documentKey) { mutableStateOf(defaultMode) }
    val initialMode by rememberUpdatedState(defaultMode)
    val savedMode by rememberUpdatedState(modePreference)
    val horizontalThreshold = if (allowModeSwitch) horizontalThresholdPx else Float.POSITIVE_INFINITY
    fun savePosition() {
        positionPreference.value = (position * 10_000f).roundToInt()
    }
    var railBounds by remember { mutableStateOf(Rect.Zero) }
    var handleBounds by remember { mutableStateOf(Rect.Zero) }
    val turn by rememberUpdatedState(onTurn)
    val continuous by rememberUpdatedState(onContinuousScroll)
    val direction by rememberUpdatedState(forwardAt)
    val started by rememberUpdatedState(onStart)
    val modeChosen by rememberUpdatedState(onModeChosen)
    val stopTaps = remember(documentKey) { ReaderStopTapTracker() }
    DisposableEffect(documentKey) { onDispose { active = false } }
    LaunchedEffect(active, panelExpanded, holding, panelTouched, panelInteraction) {
        if (active && panelExpanded && !holding && !panelTouched) {
            delay(3_000)
            panelExpanded = false
        }
    }
    LaunchedEffect(stopPlayback) { if (stopPlayback) active = false }
    LaunchedEffect(enabled) { if (!enabled) active = false }
    LaunchedEffect(active, documentKey) {
        if (!active) return@LaunchedEffect
        if (allowModeSwitch) snapshotFlow { holding }.first { !it }
        val clock = ReaderFrameClock(withFrameNanos { it }, mode)
        try {
            while (active) {
                val now = withFrameNanos { it }
                val playbackMode = if (allowModeSwitch) mode else initialMode
                clock.frame(now, playbackMode)
                val rate = readerTurnsPerSecond(position)
                val scroll = continuous.takeIf { playbackMode == ReaderAutoTurnMode.Scroll }
                if (scroll != null) {
                    if (!scroll(forward, rate, clock.dt)) active = false
                } else {
                    if (clock.consumeTurn(rate)) {
                        if (!turn(forward)) active = false
                    }
                }
            }
        } finally {
            active = false
        }
    }
    BoxWithConstraints(
        modifier
            .pointerInput(active) {
                // An idle parent's double-tap detector can consume rapid page taps.
                // Only install the fallback stop gesture while playback is active.
                if (active) detectTapGestures(onDoubleTap = { active = false })
            }
            .pointerInput(documentKey, horizontalThreshold, enabled) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (active && (if (panelExpanded) railBounds else handleBounds).contains(down.position)) return@awaitEachGesture
                val wasActive = active
                if (wasActive) down.consume()
                var held = false
                var moved = false
                var multiple = false
                var last = down
                val completed = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        multiple = event.changes.count { it.pressed } > 1
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        last = change
                        moved = moved || (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                        if (wasActive) event.changes.forEach { it.consume() }
                        if (multiple || moved || !change.pressed) break
                    }
                    true
                }
                if (completed == null && !wasActive) {
                    forward = direction(Offset(down.position.x / size.width, down.position.y / size.height))
                    stopTaps.reset()
                    position = positionPreference.value.coerceIn(-10_000, 10_000) / 10_000f
                    mode = readerAutoTurnMode(savedMode?.value ?: 0, initialMode)
                    // Restore the ebook's vertical line layout before playback.
                    // This does not start anything on document open or resume.
                    modeChosen(mode)
                    started()
                    holding = true
                    panelExpanded = true
                    active = true
                    held = true
                }
                if (multiple) {
                    active = false
                    stopTaps.reset()
                    return@awaitEachGesture
                }
                if (held || wasActive) {
                    if (last.pressed) {
                        val origin = last.position
                        val startingPosition = position
                        var gesture = ReaderHoldGesture.Pending
                        try {
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { it.consume() }
                                if (event.changes.count { it.pressed } > 1) {
                                    multiple = true
                                    active = false
                                }
                                last = event.changes.firstOrNull { it.id == down.id } ?: last
                                if (held && !multiple && active) {
                                    val delta = last.position - origin
                                    gesture = if (allowModeSwitch) {
                                        gesture.update(delta.x, delta.y, horizontalThreshold, viewConfiguration.touchSlop)
                                    } else ReaderHoldGesture.Speed
                                    gesture.mode?.let { mode = it }
                                    val travel = size.height * 0.25f
                                    if (gesture == ReaderHoldGesture.Speed && travel > 0f) {
                                        position = (startingPosition + delta.y / travel).coerceIn(-1f, 1f)
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                            if (held && !multiple && gesture == ReaderHoldGesture.Speed && position != startingPosition) savePosition()
                            if (held && !multiple && active) gesture.mode?.let {
                                savedMode?.value = it.preferenceValue
                                modeChosen(it)
                            }
                        } finally {
                            if (held) holding = false
                        }
                    }
                    if (wasActive && !moved && last.uptimeMillis - down.uptimeMillis < viewConfiguration.longPressTimeoutMillis) {
                        if (stopTaps.tap(last.uptimeMillis, last.position.x, last.position.y,
                                viewConfiguration.doubleTapTimeoutMillis, viewConfiguration.touchSlop * 4)) active = false
                    } else {
                        stopTaps.reset()
                    }
                }
            }
        },
    ) {
        CompositionLocalProvider(
            LocalReaderAutoTurnActive provides active,
            LocalReaderAutoTurnOwnsHold provides enabled,
        ) {
            content()
        }
        if (active) {
            val railHeight = (maxHeight * 0.72f).coerceIn(120.dp, 300.dp)
            val expandLabel = Labels.reader_auto_turn_expand
            AnimatedVisibility(
                visible = !panelExpanded,
                modifier = Modifier.align(AbsoluteAlignment.CenterRight)
                    .onGloballyPositioned { handleBounds = it.boundsInParent() },
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                Box(
                    Modifier.keepScreenOn().size(24.dp, 48.dp)
                        .background(Color.Black.copy(alpha = 0.32f), RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                        .semantics { contentDescription = expandLabel }
                        .clickable { panelExpanded = true },
                    contentAlignment = Alignment.Center,
                ) { Text("‹", color = Color.White, fontSize = 20.sp) }
            }
            AnimatedVisibility(
                visible = panelExpanded,
                modifier = Modifier.align(AbsoluteAlignment.CenterRight)
                    .onGloballyPositioned { railBounds = it.boundsInParent() },
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { it } + fadeOut(),
            ) {
                Column(
                    Modifier.keepScreenOn().padding(end = 8.dp).width(72.dp).height(railHeight)
                        .background(Color.Black.copy(alpha = 0.26f), RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                panelTouched = true
                                try {
                                    do {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                    } while (event.changes.any { it.pressed })
                                } finally {
                                    panelTouched = false
                                    panelInteraction++
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("×", color = Color.White, fontSize = 24.sp,
                        modifier = Modifier.fillMaxWidth().clickable { active = false }.padding(4.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    val multiplier = readerTurnsPerSecond(position) / 2f
                    val speedLabel = formatReaderMultiplier(multiplier)
                    Text(speedLabel, color = Color.White, fontSize = 12.sp)
                    if (allowModeSwitch) {
                        val label = when (mode) {
                            ReaderAutoTurnMode.Scroll -> if (lineScroll) Labels.reader_auto_turn_line else Labels.reader_auto_turn_scroll
                            ReaderAutoTurnMode.Page -> if (lineScroll) Labels.reader_auto_turn_page_scroll else Labels.reader_auto_turn_page
                        }
                        Text(
                            label,
                            color = Color.White,
                            fontSize = 12.sp,
                        )
                    }
                    Box(Modifier.weight(1f).fillMaxWidth().pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            position = (down.position.y / size.height * 2f - 1f).coerceIn(-1f, 1f)
                            do {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                                event.changes.firstOrNull { it.id == down.id }?.let {
                                    position = (it.position.y / size.height * 2f - 1f).coerceIn(-1f, 1f)
                                }
                            } while (event.changes.any { it.pressed })
                            savePosition()
                        }
                    }) {
                        Canvas(Modifier.fillMaxSize().padding(vertical = 6.dp)) {
                            val x = size.width / 2
                            drawLine(Color.White.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                            drawLine(Color.White, Offset(x - 9.dp.toPx(), size.height / 2), Offset(x + 9.dp.toPx(), size.height / 2), 1.dp.toPx())
                            val markX = x + 17.dp.toPx()
                            val markHalf = 3.dp.toPx()
                            drawLine(Color.White, Offset(markX - markHalf, markHalf), Offset(markX + markHalf, markHalf), 1.dp.toPx())
                            drawLine(Color.White, Offset(markX, 0f), Offset(markX, markHalf * 2), 1.dp.toPx())
                            drawLine(Color.White, Offset(markX - markHalf, size.height - markHalf), Offset(markX + markHalf, size.height - markHalf), 1.dp.toPx())
                            drawCircle(Color.White, 6.dp.toPx(), Offset(x, (position + 1f) / 2 * size.height))
                        }
                    }
                    Text("1×", color = Color.White, modifier = Modifier.clickable {
                        position = 0f
                        savePosition()
                    }.padding(5.dp))
                    if (onPageActions != null) {
                        Text("⋯", color = Color.White, fontSize = 20.sp,
                            modifier = Modifier.clickable { active = false; onPageActions() }.padding(horizontal = 20.dp))
                    }
                }
            }
        }
    }
}
