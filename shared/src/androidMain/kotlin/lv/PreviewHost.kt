package lv

import android.content.Context
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme

class PreviewHost(context: Context, override val profile: CapabilityProfile, private val updateAppearance: (Boolean, Boolean) -> Unit) : Host {
    private val context = context.applicationContext
    private val storage = this.context.getSharedPreferences("lv.cmp.pilot.stage0", Context.MODE_PRIVATE)
    override fun read(key: String): String? = storage.getString(key, null)
    override fun write(key: String, value: String) { storage.edit().putString(key, value).apply() }
    override fun dynamicColors(dark: Boolean) = if(profile == CapabilityProfile.Ios) null else
        if(dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    override fun horizontalThreshold(density: Float): Float {
        if(profile == CapabilityProfile.Ios) return 126f * density
        val metrics = context.resources.displayMetrics
        val dpi = metrics.xdpi.takeIf { it.isFinite() && it > 0f } ?: metrics.densityDpi.toFloat()
        return dpi * (2f / 2.54f)
    }
    override fun appearance(dark: Boolean, secure: Boolean) = updateAppearance(dark, secure)
}
