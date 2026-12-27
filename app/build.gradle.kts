plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val mgbaSioSource = providers.gradleProperty("mgbaSioSource").orNull
val gpspSource = providers.gradleProperty("gpspSource").orNull

android {
    namespace = "com.multiemulan.app"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.multiemulan.app"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 28
        versionName = "0.15.2"
        if (mgbaSioSource != null) {
            externalNativeBuild.cmake {
                arguments += "-DMGBA_SIO_SOURCE=${rootProject.file(mgbaSioSource).invariantSeparatorsPath}"
                targets += "mgba_libretro"
            }
        }
        if (gpspSource != null) {
            externalNativeBuild.cmake {
                arguments += "-DGPSP_SOURCE=${rootProject.file(gpspSource).invariantSeparatorsPath}"
                targets += "gpsp_rfu"
            }
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    if (mgbaSioSource != null || gpspSource != null) {
        externalNativeBuild.cmake {
            path = file("src/main/cpp/CMakeLists.txt")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }


    buildFeatures {
        compose = true
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":ui"))
    implementation(libs.archive.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
}
