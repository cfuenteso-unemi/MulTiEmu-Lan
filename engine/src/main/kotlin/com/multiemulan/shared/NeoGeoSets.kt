package com.multiemulan.shared

/** Neo Geo games are ZIP sets named like the MAME set. Real titles for the common ones, and the BIOS sets that are not games. */
object NeoGeoSets {
    private val bios = setOf("neogeo", "aes", "neocdz", "neocd", "unibios")

    private val titles = mapOf(
        "mslug" to "Metal Slug", "mslug2" to "Metal Slug 2", "mslug2t" to "Metal Slug 2 Turbo",
        "mslug3" to "Metal Slug 3", "mslug3h" to "Metal Slug 3 (hack)", "mslug4" to "Metal Slug 4",
        "mslug5" to "Metal Slug 5", "ms5plus" to "Metal Slug 5 Plus", "mslugx" to "Metal Slug X",
        "kof94" to "The King of Fighters '94", "kof95" to "The King of Fighters '95",
        "kof96" to "The King of Fighters '96", "kof97" to "The King of Fighters '97",
        "kof98" to "The King of Fighters '98", "kof99" to "The King of Fighters '99",
        "kof2000" to "The King of Fighters 2000", "kof2001" to "The King of Fighters 2001",
        "kof2002" to "The King of Fighters 2002", "kof2002b" to "The King of Fighters 2002 (bootleg)",
        "kf2k2pls" to "The King of Fighters 2002 Plus", "kf2k2pla" to "The King of Fighters 2002 Plus (set 2)",
        "kf2k2mp" to "The King of Fighters 2002 Magic Plus", "kf2k2mp2" to "The King of Fighters 2002 Magic Plus II",
        "kof2003" to "The King of Fighters 2003", "kof2003h" to "The King of Fighters 2003 (hack)",
        "kof10th" to "The King of Fighters 10th Anniversary", "kf10thep" to "The King of Fighters 10th Anniversary Extra Plus",
        "garou" to "Garou - Mark of the Wolves", "samsho" to "Samurai Shodown", "samsho2" to "Samurai Shodown II",
        "samsho3" to "Samurai Shodown III", "samsho4" to "Samurai Shodown IV", "samsho5" to "Samurai Shodown V",
        "samsh5sp" to "Samurai Shodown V Special", "fatfury1" to "Fatal Fury", "fatfury2" to "Fatal Fury 2",
        "fatfursp" to "Fatal Fury Special", "fatfury3" to "Fatal Fury 3", "rbff1" to "Real Bout Fatal Fury",
        "rbff2" to "Real Bout Fatal Fury 2", "rbffspec" to "Real Bout Fatal Fury Special",
        "lastblad" to "The Last Blade", "lastbld2" to "The Last Blade 2", "svc" to "SNK vs. Capcom - SVC Chaos",
        "matrim" to "Power Instinct Matrimelee", "sengoku" to "Sengoku", "sengoku2" to "Sengoku 2",
        "sengoku3" to "Sengoku 3", "aof" to "Art of Fighting", "aof2" to "Art of Fighting 2",
        "aof3" to "Art of Fighting 3", "ssideki" to "Super Sidekicks", "wh1" to "World Heroes",
        "wh2" to "World Heroes 2", "wh2j" to "World Heroes 2 Jet", "whp" to "World Heroes Perfect",
        "doubledr" to "Double Dragon", "burningf" to "Burning Fight", "cyberlip" to "Cyber-Lip",
        "ncombat" to "Ninja Combat", "pbobble" to "Puzzle Bobble", "bstars" to "Baseball Stars",
        "lresort" to "Last Resort", "bjourney" to "Blue's Journey", "neodrift" to "Neo Drift Out",
        "nam1975" to "NAM-1975", "pulstar" to "Pulstar", "shocktro" to "Shock Troopers",
        "ragnagrd" to "Ragnagard", "breakers" to "Breakers", "gpilots" to "Ghost Pilots",
        "spinmast" to "Spin Master", "zedblade" to "Zed Blade", "magdrop2" to "Magical Drop II",
        "magdrop3" to "Magical Drop III", "twinspri" to "Twinkle Star Sprites", "viewpoin" to "Viewpoint",
        "tpgolf" to "Top Player's Golf", "ctomaday" to "Captain Tomaday",
    )

    fun isBios(stem: String) = stem.lowercase() in bios

    fun title(stem: String): String = titles[stem.lowercase()] ?: stem
}
