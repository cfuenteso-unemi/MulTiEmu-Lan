package com.multiemulan.app

import com.multiemulan.shared.Console
import com.multiemulan.shared.NeoGeoSets

/** Name shown for a game. Neo Geo sets get their real title when known (mslug2 is Metal Slug 2); the other consoles show the file name. */
internal fun libraryTitle(game: LibraryGame): String =
    if (game.console == Console.NEOGEO) NeoGeoSets.title(game.name.substringBeforeLast('.')) else game.name
