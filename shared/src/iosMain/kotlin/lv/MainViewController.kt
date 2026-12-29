package lv

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

private val foreground = mutableStateOf(true)

fun makeRoot(host: AppleHost): UIViewController {
    val services = IosHost(host)
    return ComposeUIViewController { App(services, foreground.value) }
}

/** One scene only. Leaving foreground stops playback; returning never auto-starts it. */
fun setForeground(active: Boolean) { foreground.value = active }
