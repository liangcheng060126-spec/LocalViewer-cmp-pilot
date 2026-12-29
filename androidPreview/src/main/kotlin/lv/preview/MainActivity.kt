package lv.preview

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import lv.*

class MainActivity : ComponentActivity() {
    private val foreground = mutableStateOf(true)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val host = PreviewHost(this, if(BuildConfig.CAPABILITY_PROFILE == "ios") CapabilityProfile.Ios else CapabilityProfile.Android) { dark, secure ->
            WindowCompat.getInsetsController(window, window.decorView).apply { isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark }
            if(secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        setContent { App(host, foreground.value) }
    }
    override fun onPause() { foreground.value = false; super.onPause() }
    override fun onResume() { super.onResume(); foreground.value = true }
}
