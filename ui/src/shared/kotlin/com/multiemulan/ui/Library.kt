package com.multiemulan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class LibrarySort(val label: String) { Name("A–Z"), Recent("Recientes"), Played("Más jugados") }

/** What the library remembers about one game. [lastPlayed] is in seconds since 1970. */
data class GameMeta(val favorite: Boolean = false, val lastPlayed: Long = 0, val seconds: Long = 0)

/** Favorites, last played and play time of every game. Each app gives the storage; the cache makes the screens update. */
class LibraryMeta(private val read: (String) -> String?, private val write: (String, String) -> Unit) {
    private val cache = mutableStateMapOf<String, GameMeta>()

    private fun parse(text: String?): GameMeta {
        val parts = text?.split(',') ?: return GameMeta()
        if (parts.size != 3) return GameMeta()
        return GameMeta(parts[0] == "1", parts[1].toLongOrNull() ?: 0, parts[2].toLongOrNull() ?: 0)
    }

    fun get(key: String): GameMeta = cache[key] ?: parse(read(key))

    private fun update(key: String, change: (GameMeta) -> GameMeta) {
        val next = change(get(key))
        cache[key] = next
        write(key, "${if (next.favorite) 1 else 0},${next.lastPlayed},${next.seconds}")
    }

    fun toggleFavorite(key: String) = update(key) { it.copy(favorite = !it.favorite) }

    fun started(key: String) = update(key) { it.copy(lastPlayed = System.currentTimeMillis() / 1000) }

    fun addSeconds(key: String, seconds: Long) {
        if (seconds > 0) update(key) { it.copy(seconds = it.seconds + seconds) }
    }

    fun summary(key: String): String? {
        val meta = get(key)
        if (meta.lastPlayed == 0L && meta.seconds == 0L) return null
        val minutes = meta.seconds / 60
        val played = when {
            minutes < 1 -> "menos de 1 min"
            minutes < 60 -> "$minutes min"
            else -> "${minutes / 60} h ${minutes % 60} min"
        }
        val day = java.time.Instant.ofEpochSecond(meta.lastPlayed).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return "Jugado: $played · Último: " +
            String.format(java.util.Locale.ROOT, "%02d/%02d/%d", day.dayOfMonth, day.monthValue, day.year)
    }
}

/** State of the library tools. [meta] is replaced by each app at start with its own storage. */
object LibraryUi {
    var query by mutableStateOf("")
    var sort by mutableStateOf(LibrarySort.Name)
    var favoritesOnly by mutableStateOf(false)
    var filtersOpen by mutableStateOf(false)
    var meta = LibraryMeta({ null }, { _, _ -> })
}

private fun fold(text: String): String =
    java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase()

/** Applies the search, the favorites filter and the sort order of [LibraryUi] to [items]. */
fun <T> arrangeLibrary(items: List<T>, key: (T) -> String, title: (T) -> String): List<T> {
    val needle = fold(LibraryUi.query.trim())
    var list = items
    if (needle.isNotEmpty()) list = list.filter { fold(title(it)).contains(needle) }
    if (LibraryUi.favoritesOnly) list = list.filter { LibraryUi.meta.get(key(it)).favorite }
    val byName = compareBy<T> { fold(title(it)) }
    return when (LibraryUi.sort) {
        LibrarySort.Name -> list.sortedWith(byName)
        LibrarySort.Recent -> list.sortedWith(compareByDescending<T> { LibraryUi.meta.get(key(it)).lastPlayed }.then(byName))
        LibrarySort.Played -> list.sortedWith(compareByDescending<T> { LibraryUi.meta.get(key(it)).seconds }.then(byName))
    }
}

@Composable
private fun ToolChip(theme: ConsoleThemeSpec, label: String, active: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Text(label, Modifier.onFocusChanged { focused = it.isFocused }.clip(theme.shape)
        .background(if (active) theme.accent else theme.surface.copy(alpha = .85f))
        .border(if (focused) 3.dp else 1.dp, if (focused) Cyan else theme.accent.copy(alpha = .35f), theme.shape)
        .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 12.dp),
        color = if (active) Color.White else Ink, style = theme.label, maxLines = 1)
}

/** Search box, favorites filter and sort order, under the console tabs. */
@Composable
fun LibraryTools(theme: ConsoleThemeSpec) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = LibraryUi.query, onValueChange = { LibraryUi.query = it },
            modifier = Modifier.weight(1f), singleLine = true, shape = theme.shape,
            textStyle = theme.label, placeholder = { Text("Buscar juego…", style = theme.label) },
        )
        ToolChip(theme, if (LibraryUi.favoritesOnly) "★" else "☆", LibraryUi.favoritesOnly) {
            LibraryUi.favoritesOnly = !LibraryUi.favoritesOnly
            UiSounds.move()
        }
        ToolChip(theme, "⇅ ${LibraryUi.sort.label}", false) {
            LibraryUi.sort = LibrarySort.entries[(LibraryUi.sort.ordinal + 1) % LibrarySort.entries.size]
            UiSounds.move()
        }
    }
}
