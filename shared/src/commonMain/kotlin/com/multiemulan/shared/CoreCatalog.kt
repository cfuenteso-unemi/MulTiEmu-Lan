package com.multiemulan.shared

enum class Console(val label: String) { NES("NES"), SNES("SNES") }

enum class CoreSpec(
    val console: Console,
    val title: String,
    val library: String,
    val license: String,
    val licenseUrl: String,
    val architectures: Set<String>,
    val bundled: Boolean,
) {
    FCEUMM(Console.NES, "FCEUmm", "libfceumm_libretro_android.so", "GPLv2",
        "https://github.com/libretro/libretro-fceumm", setOf("arm64-v8a"), true),
    SNES9X(Console.SNES, "Snes9x", "snes9x_libretro_android.so", "Licencia no comercial",
        "https://github.com/snes9xgit/snes9x/blob/master/LICENSE", setOf("arm64-v8a", "x86_64"), false),
}
