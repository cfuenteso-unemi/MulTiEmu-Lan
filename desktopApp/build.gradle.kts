import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val generateAppVersion by tasks.registering {
    val source = rootProject.file("app/build.gradle.kts")
    val output = layout.buildDirectory.dir("generated/appversion")
    inputs.file(source)
    outputs.dir(output)
    doLast {
        val text = source.readText()
        val code = Regex("""versionCode\s*=?\s*(\d+)""").find(text)?.groupValues?.get(1)
            ?: error("No se encontró versionCode en app/build.gradle.kts")
        val name = Regex("""versionName\s*=?\s*"([^"]+)"""").find(text)?.groupValues?.get(1) ?: "?"
        val dir = output.get().asFile.apply { mkdirs() }
        File(dir, "appversion.properties").writeText("versionCode=$code\nversionName=$name\n")
    }
}

sourceSets.main {
    resources.srcDir(layout.buildDirectory.dir("generated/appversion"))
}

tasks.processResources {
    dependsOn(generateAppVersion)
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":ui"))
    implementation(libs.libretro.kmp)
    implementation("org.jmdns:jmdns:3.6.5")
    implementation("net.java.dev.jna:jna:5.17.0")
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    testImplementation(libs.junit)
}

compose.desktop {
    application {
        mainClass = "com.multiemulan.desktop.MainKt"
    }
}
