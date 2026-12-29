package lv

import androidx.compose.material3.ColorScheme

enum class CapabilityProfile { Android, Ios }

interface Host {
    val profile: CapabilityProfile
    /** Physical 2 cm in the same pixel coordinates used by Compose pointers. */
    fun horizontalThreshold(density: Float): Float
    fun read(key: String): String?
    fun write(key: String, value: String)
    fun dynamicColors(dark: Boolean): ColorScheme? = null
    fun appearance(dark: Boolean, secure: Boolean) {}
}
