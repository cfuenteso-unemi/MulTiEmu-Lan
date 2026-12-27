package com.multiemulan.desktop

import com.multiemulan.shared.Console
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class LibraryGame(val name: String, val console: Console, val file: File)

object DesktopLibrary {
    /** Neo Geo games are ZIP sets named like the MAME set. These ZIPs are BIOS, not games, and stay out of the library. */
    private val biosSets = setOf("neogeo", "aes", "neocdz", "neocd", "unibios")

    private val neoGeoTitles = mapOf(
        "mslug" to "Metal Slug",
        "mslug2" to "Metal Slug 2",
        "mslug3" to "Metal Slug 3",
        "mslug4" to "Metal Slug 4",
        "mslug5" to "Metal Slug 5",
        "mslugx" to "Metal Slug X",
        "kof94" to "The King of Fighters '94",
        "kof95" to "The King of Fighters '95",
        "kof96" to "The King of Fighters '96",
        "kof97" to "The King of Fighters '97",
        "kof98" to "The King of Fighters '98",
        "kof99" to "The King of Fighters '99",
        "kof2000" to "The King of Fighters 2000",
        "kof2001" to "The King of Fighters 2001",
        "kof2002" to "The King of Fighters 2002",
        "kof2003" to "The King of Fighters 2003",
        "garou" to "Garou - Mark of the Wolves",
        "samsho" to "Samurai Shodown",
        "samsho2" to "Samurai Shodown II",
        "samsho3" to "Samurai Shodown III",
        "samsho4" to "Samurai Shodown IV",
        "samsho5" to "Samurai Shodown V",
        "fatfury1" to "Fatal Fury",
        "fatfury2" to "Fatal Fury 2",
        "fatfury3" to "Fatal Fury 3",
        "rbff1" to "Real Bout Fatal Fury",
        "rbff2" to "Real Bout Fatal Fury 2",
        "rbffspec" to "Real Bout Fatal Fury Special",
        "lastblad" to "The Last Blade",
        "lastbld2" to "The Last Blade 2",
        "svc" to "SNK vs. Capcom - SVC Chaos",
        "matrim" to "Power Instinct Matrimelee",
        "sengoku" to "Sengoku",
        "sengoku2" to "Sengoku 2",
        "sengoku3" to "Sengoku 3",
        "aof" to "Art of Fighting",
        "aof2" to "Art of Fighting 2",
        "aof3" to "Art of Fighting 3",
        "ssideki" to "Super Sidekicks",
        "wh1" to "World Heroes",
        "wh2" to "World Heroes 2",
        "wh2j" to "World Heroes 2 Jet",
        "whp" to "World Heroes Perfect",
        "doubledr" to "Double Dragon",
        "burningf" to "Burning Fight",
        "cyberlip" to "Cyber-Lip",
        "ncombat" to "Ninja Combat",
        "pbobble" to "Puzzle Bobble",
        "bstars" to "Baseball Stars",
        "lresort" to "Last Resort",
        "bjourney" to "Blue's Journey",
        "neodrift" to "Neo Drift Out",
        "nam1975" to "NAM-1975",
        "pulstar" to "Pulstar",
        "shocktro" to "Shock Troopers",
        "ragnagrd" to "Ragnagard",
        "breakers" to "Breakers",
        "gpilots" to "Ghost Pilots",
        "spinmast" to "Spin Master",
        "zedblade" to "Zed Blade",
        "magdrop2" to "Magical Drop II",
        "magdrop3" to "Magical Drop III",
        "twinspri" to "Twinkle Star Sprites",
        "viewpoin" to "Viewpoint",
        "tpgolf" to "Top Player's Golf",
        "ctomaday" to "Captain Tomaday",
    )

    fun consoleOf(file: File): Console? = when (file.extension.lowercase()) {
        "nes" -> Console.NES
        "sfc", "smc" -> Console.SNES
        "gba" -> Console.GBA
        "zip" -> Console.NEOGEO
        else -> null
    }

    fun isBios(file: File) = file.nameWithoutExtension.lowercase() in biosSets

    /** Name shown for a game. Neo Geo sets get their real title when known (mslug is Metal Slug). */
    fun titleOf(file: File, console: Console): String {
        val stem = file.nameWithoutExtension
        return if (console == Console.NEOGEO) com.multiemulan.shared.NeoGeoSets.title(stem) else stem
    }

    fun title(game: LibraryGame) = titleOf(game.file, game.console)

    /** ROMs in each console's roms folder (and one level of subfolders), sorted by name. */
    fun scan(): List<LibraryGame> = Console.entries.flatMap { console ->
        DesktopStorage.dir(console, "roms").walkTopDown().maxDepth(2)
            .filter { it.isFile && consoleOf(it) == console && !isBios(it) }
            .map { LibraryGame(it.name, console, it) }
            .toList()
    }.sortedBy { title(it).lowercase() }

    /** Copies [source] into the roms folder of its console unless an identical copy is already there. */
    @Synchronized
    fun keep(source: File): LibraryGame {
        val console = checkNotNull(consoleOf(source)) { "Formato no admitido: .${source.extension}" }
        val dir = DesktopStorage.dir(console, "roms")
        val extension = source.extension.lowercase()
        val stem = source.nameWithoutExtension.take(100).ifBlank { "ROM" }
        var target = File(dir, "$stem.$extension")
        var suffix = 1
        while (target.exists()) {
            if (target.canonicalFile == source.canonicalFile || Files.mismatch(target.toPath(), source.toPath()) == -1L) {
                return LibraryGame(target.name, console, target)
            }
            suffix++
            target = File(dir, "$stem ($suffix).$extension")
        }
        val temp = File(dir, target.name + ".tmp")
        Files.copy(source.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING)
        Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
        return LibraryGame(target.name, console, target)
    }
}
