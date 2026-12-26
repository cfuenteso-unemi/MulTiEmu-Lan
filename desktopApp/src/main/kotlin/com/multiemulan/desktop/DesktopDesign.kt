package com.multiemulan.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.multiemulan.shared.Console
import com.multiemulan.ui.ConsoleTabs
import com.multiemulan.ui.GameTile
import com.multiemulan.ui.LibraryTools
import com.multiemulan.ui.LibraryUi
import com.multiemulan.ui.HomeTopBar
import com.multiemulan.ui.UiConsole
import com.multiemulan.ui.UiGame
import com.multiemulan.ui.WiiDock

// Colors and basic components come from the shared :ui module. These forwards keep the existing call sites unchanged.
internal val Blue = com.multiemulan.ui.Blue
internal val Cyan = com.multiemulan.ui.Cyan
internal val Ink = com.multiemulan.ui.Ink

internal typealias DockItem = com.multiemulan.ui.DockItem

@Composable
internal fun Waves(theme: ConsoleThemeSpec) = com.multiemulan.ui.Waves(theme)

@Composable
internal fun GlassAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    sound: com.multiemulan.ui.UiSound = com.multiemulan.ui.UiSound.Confirm,
    content: @Composable RowScope.() -> Unit) = com.multiemulan.ui.GlassAction(onClick, modifier, enabled, sound, content)

@Composable
internal fun Pill(label: String, click: () -> Unit) = com.multiemulan.ui.Pill(label, click)

@Composable
internal fun PanelAction(theme: ConsoleThemeSpec, label: String, click: () -> Unit) =
    com.multiemulan.ui.PanelAction(theme, label, click)

@Composable
internal fun LibraryHeader(theme: ConsoleThemeSpec, filter: Console?, games: List<LibraryGame>,
    downloading: Boolean, change: (Console?) -> Unit, download: () -> Unit, folder: () -> Unit) {
    val counts = remember(games) {
        mapOf<UiConsole?, Int>(null to games.size) + games.groupingBy { it.console.toUi() }.eachCount()
    }
    val label = "${filter?.label ?: "Todas"} · ${counts[filter?.toUi()] ?: 0}" +
        (if (LibraryUi.query.isNotBlank()) " · búsqueda" else "") + (if (LibraryUi.favoritesOnly) " · ★" else "")
    Column(Modifier.fillMaxWidth().padding(horizontal = theme.spacing)) {
        HomeTopBar(theme, "Local", label, LibraryUi.filtersOpen, { LibraryUi.filtersOpen = !LibraryUi.filtersOpen })
        if (LibraryUi.filtersOpen) {
            ConsoleTabs(theme, filter?.toUi(), counts) { change(it.toConsole()) }
            LibraryTools(theme)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                GlassAction(download, enabled = !downloading && (counts[filter?.toUi()] ?: 0) > 0) {
                    Text(if (downloading) "Descargando…" else "Descargar portadas")
                }
            GlassAction(folder) { Text("Carpeta") }
            }
        }
    }
}

@Composable
internal fun LibraryCard(theme: ConsoleThemeSpec, game: LibraryGame, cover: ImageBitmap?, ready: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1f), play: () -> Unit) {
    val ui = UiGame(game.file.nameWithoutExtension, game.console.toUi())
    GameTile(theme, ui, cover, ready, favorite = LibraryUi.meta.get(ui.key).favorite,
        onFavorite = { LibraryUi.meta.toggleFavorite(ui.key) }, modifier = modifier, onClick = play)
}

@Composable
internal fun HomeDock(theme: ConsoleThemeSpec, items: List<DockItem>) = WiiDock(theme, items)

internal fun Console.toUi() = UiConsole.valueOf(name)

internal fun UiConsole?.toConsole(): Console? = this?.let { Console.valueOf(it.name) }
