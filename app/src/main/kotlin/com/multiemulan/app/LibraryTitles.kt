package com.multiemulan.app

import com.multiemulan.shared.Console
import com.multiemulan.shared.NeoGeoSets

/** Key of a game in favorites and sorting. Neo Geo sets use their real title (mslug2 is Metal Slug 2); the others keep the file name. */
internal fun libraryTitle(game: LibraryGame): String =
    if (game.console == Console.NEOGEO) NeoGeoSets.title(game.name.substringBeforeLast('.')) else game.name

/** Text shown on the tile, the same as on the PC app: the title without the file extension. */
internal fun libraryLabel(game: LibraryGame): String =
    if (game.console == Console.NEOGEO) NeoGeoSets.title(game.name.substringBeforeLast('.')) else game.name.substringBeforeLast('.')
