import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

// Shared Compose design system (theme, backgrounds, buttons) used by the Android app and the Windows app.
// The same sources in src/shared/kotlin are compiled once per target against that target's own Compose:
// androidx at the versions of the Compose BOM on Android (so compileSdk stays where it is), and Compose Multiplatform on the PC.
kotlin {
    android {
        namespace = "com.multiemulan.ui"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()
    }
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        androidMain {
            kotlin.srcDir("src/shared/kotlin")
            dependencies {
                implementation(project.dependencies.platform(libs.androidx.compose.bom))
                implementation(libs.androidx.compose.ui)
                implementation(libs.androidx.compose.ui.graphics)
                implementation(libs.androidx.compose.material3)
                implementation("androidx.compose.foundation:foundation")
                implementation("androidx.compose.animation:animation")
            }
        }
        val desktopMain by getting {
            kotlin.srcDir("src/shared/kotlin")
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.animation)
                implementation(compose.material3)
                implementation(compose.ui)
            }
        }
    }
}
