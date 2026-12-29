package lv.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import lv.Host
import lv.UiPreferences
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

internal fun formatReaderMultiplier(value: Float): String {
    val digits = if(value < 0.1f) 3 else 2
    val scale = if(digits == 3) 1000 else 100
    val scaled = (value * scale).roundToInt()
    return "${scaled / scale}.${(scaled % scale).toString().padStart(digits, '0')}×"
}

@Composable
fun ReaderFixture(title: String, prefs: UiPreferences, host: Host, foreground: Boolean, change: (UiPreferences) -> Unit, close: () -> Unit) {
    var page by remember(title) { mutableIntStateOf(0) }
    var mode by remember(title) { mutableStateOf(readerAutoTurnMode(prefs.readerImageMode, ReaderAutoTurnMode.Scroll)) }
    val position = remember { mutableStateOf(prefs.readerPosition) }
    val savedMode = remember { mutableStateOf(prefs.readerImageMode) }
    val currentPrefs by rememberUpdatedState(prefs)
    LaunchedEffect(position.value, savedMode.value) {
        if(currentPrefs.readerPosition != position.value || currentPrefs.readerImageMode != savedMode.value)
            change(currentPrefs.copy(readerPosition = position.value, readerImageMode = savedMode.value))
    }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val horizontalThreshold = host.horizontalThreshold(density)
    fun showPage(target: Int) {
        page = target.coerceIn(0, 7)
        if(mode == ReaderAutoTurnMode.Scroll) scope.launch { scroll.animateScrollTo((page * 600 * density).roundToInt()) }
    }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("${page + 1} / 8 · 连翻试验", maxLines = 1) }, navigationIcon = { TextButton(close) { Text("‹") } },
            actions = { TextButton({ showPage(0) }) { Text("重置") } })
        Text("长按启动；上下调速；左滑 2cm 连续、右滑翻页；双击停止。", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
        if(host.profile == lv.CapabilityProfile.Ios) Text("横向门槛暂按约 126 逻辑单位估算，需 iPhone 尺测校准。", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelSmall)
        ReaderAutoTurnHost(
            modifier = Modifier.weight(1f).fillMaxWidth(), documentKey = title,
            enabled = foreground, stopPlayback = !foreground, allowModeSwitch = true,
            positionPreference = position, modePreference = savedMode, horizontalThresholdPx = horizontalThreshold,
            onModeChosen = { next ->
                val changed = mode != next
                mode = next
                if(changed && next == ReaderAutoTurnMode.Scroll) scope.launch { scroll.scrollTo((page * 600 * density).roundToInt()) }
            }, forwardAt = { it.x >= 0.33f },
            onTurn = { forward -> val next = page + if(forward) 1 else -1; if(next in 0..7) { page = next; true } else false },
            onContinuousScroll = { forward, rate, dt ->
                val delta = scroll.viewportSize * rate * dt * if(forward) 1 else -1
                scroll.scrollBy(delta)
                page = (scroll.value / (600 * density)).toInt().coerceIn(0,7)
                if(forward) scroll.value < scroll.maxValue else scroll.value > 0
            },
        ) {
            val active = LocalReaderAutoTurnActive.current
            if(mode == ReaderAutoTurnMode.Scroll) {
                Column(Modifier.fillMaxSize().verticalScroll(scroll).pointerInput(active) {
                    if(!active) detectTapGestures { point -> showPage(page + if(point.x > size.width * 0.33f) 1 else -1) }
                }) { repeat(8) { sample -> SampleComicPage(sample, title, Modifier.fillMaxWidth().height(600.dp)) } }
            } else SampleComicPage(page, title, Modifier.fillMaxSize().pointerInput(active, page) {
                if(!active) detectTapGestures { point -> showPage(page + if(point.x > size.width * 0.33f) 1 else -1) }
            })
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({ showPage(page - 1) }) { Text("上一页") }
            Text(if(mode == ReaderAutoTurnMode.Scroll) "滚动模式" else "翻页模式", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(12.dp))
            TextButton({ showPage(page + 1) }) { Text("下一页") }
        }
    }
}

@Composable
private fun SampleComicPage(page: Int, title: String, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.padding(12.dp).background(scheme.secondaryContainer), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val margin = size.width * 0.08f
            val top = size.height * 0.10f
            val panel = size.height * 0.32f
            drawRect(scheme.primary.copy(alpha = 0.16f), Offset(margin, top), androidx.compose.ui.geometry.Size(size.width - margin * 2, panel))
            drawCircle(scheme.tertiary.copy(alpha = 0.34f), size.width * 0.12f, Offset(size.width * (0.25f + page * 0.06f), top + panel * 0.4f))
            drawLine(scheme.primary, Offset(margin, top + panel * 0.82f), Offset(size.width - margin, top + panel * 0.5f), 3.dp.toPx())
            drawRect(scheme.tertiary.copy(alpha = 0.10f), Offset(margin, top + panel + margin), androidx.compose.ui.geometry.Size(size.width - margin * 2, panel))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text("${page + 1}".padStart(2, '0'), style = MaterialTheme.typography.displayLarge, color = scheme.onSecondaryContainer)
            Text(title.substringBefore(" · "), textAlign = TextAlign.Center, color = scheme.onSecondaryContainer)
            Text("原创几何示范漫画 · 第 ${page + 1} 页", style = MaterialTheme.typography.labelSmall)
        }
    }
}
