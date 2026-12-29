plugins { alias(libs.plugins.android.app); alias(libs.plugins.compose.compiler) }
val capabilityProfile = providers.gradleProperty("capabilityProfile").getOrElse("android")
require(capabilityProfile in setOf("ios", "android")) { "capabilityProfile must be ios or android" }
android {
    namespace = "lv.preview"
    compileSdk = 36
    defaultConfig {
        applicationId = "moe.tarsin.localviewer.cmppreview"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "CAPABILITY_PROFILE", "\"$capabilityProfile\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(21); compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(project(":shared"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("org.jetbrains.compose.runtime:runtime:1.11.0")
    implementation("org.jetbrains.compose.ui:ui:1.11.0")
}
