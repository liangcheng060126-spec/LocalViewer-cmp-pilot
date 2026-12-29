package lv

/** ObjC-exportable boundary. Swift owns only its isolated defaults and native appearance. */
interface AppleHost {
    fun read(key: String): String?
    fun write(key: String, value: String)
    fun appearance(dark: Boolean, secure: Boolean)
}

internal class IosHost(private val native: AppleHost) : Host {
    override val profile = CapabilityProfile.Ios
    override fun read(key: String) = native.read(key)
    override fun write(key: String, value: String) = native.write(key, value)
    // Estimate in logical points, then convert to Compose pointer pixels; never treat scale as PPI.
    override fun horizontalThreshold(density: Float) = 126f * density
    override fun appearance(dark: Boolean, secure: Boolean) = native.appearance(dark, secure)
}
