plugins {
    alias(libs.plugins.kmp)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}
kotlin {
    jvmToolchain(21)
    android {
        namespace = "lv.shared"
        compileSdk = 36
        minSdk = 31
        compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
        withHostTestBuilder {}
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework { baseName = "LVShared"; isStatic = true }
    }
    sourceSets {
        all { languageSettings.optIn("androidx.compose.material3.ExperimentalMaterial3Api"); languageSettings.optIn("androidx.compose.material3.ExperimentalMaterial3ExpressiveApi") }
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:1.11.0")
            implementation("org.jetbrains.compose.ui:ui:1.11.0")
            implementation("org.jetbrains.compose.ui:ui-backhandler:1.11.0")
            implementation("org.jetbrains.compose.foundation:foundation:1.11.0")
            implementation("org.jetbrains.compose.animation:animation:1.11.0")
            implementation("org.jetbrains.compose.material3:material3:1.9.0")
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        compilerOptions { freeCompilerArgs.add("-Xoverride-konan-properties=osVersionMin.ios_arm64=16.0;osVersionMin.ios_simulator_arm64=16.0") }
    }
}
