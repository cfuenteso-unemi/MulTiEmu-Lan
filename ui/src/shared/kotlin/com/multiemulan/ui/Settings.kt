package com.multiemulan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.window.Dialog
import kotlin.math.roundToInt

/** One line of a settings page. Values are integers: a switch is 0 or 1, a choice is its index (or the matching entry of [ChoiceItem.values]). */
sealed interface SettingItem

data class ToggleItem(val key: String, val label: String, val default: Boolean = false) : SettingItem

data class ChoiceItem(
    val key: String,
    val label: String,
    val options: List<String>,
    val default: Int = 0,
    val values: List<Int>? = null,
) : SettingItem

data class SliderItem(
    val key: String,
    val label: String,
    val min: Int,
    val max: Int,
    val default: Int,
    val unit: String = "%",
) : SettingItem

data class ActionItem(val label: String, val icon: String = "▸", val onClick: () -> Unit) : SettingItem

/** Anything else an app needs on a page, for example a switch tied to its own state. */
data class CustomItem(val content: @Composable ColumnScope.() -> Unit) : SettingItem

data class SettingsCategory(val title: String, val icon: String, val items: List<SettingItem>)

/** Where the values live. Each app gives its own storage; the cache makes the screen update when a value changes. */
class SettingsStore(private val read: (String) -> Int?, private val write: (String, Int) -> Unit) {
    private val cache = mutableStateMapOf<String, Int>()

    fun get(key: String, default: Int): Int = cache[key] ?: read(key) ?: default

    fun set(key: String, value: Int) {
        cache[key] = value
        write(key, value)
    }
}

@Composable
private fun CategoryTab(theme: ConsoleThemeSpec, category: SettingsCategory, active: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(Modifier.onFocusChanged { focused = it.isFocused }.clip(theme.shape)
        .background(if (active) theme.accent else theme.middle.copy(alpha = .55f))
        .border(if (focused) 3.dp else 0.dp, if (focused) Cyan else Color.Transparent, theme.shape)
        .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(category.icon, color = if (active) Color.White else theme.accent, fontSize = 16.sp)
        Text(category.title, color = if (active) Color.White else Ink, style = theme.label, maxLines = 1)
    }
}

@Composable
private fun SettingRow(theme: ConsoleThemeSpec, store: SettingsStore, item: SettingItem) {
    when (item) {
        is ToggleItem -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.label, Modifier.weight(1f), color = Ink)
            Switch(store.get(item.key, if (item.default) 1 else 0) == 1, {
                store.set(item.key, if (it) 1 else 0)
                UiSounds.toggle()
            })
        }
        is ChoiceItem -> {
            val stored = store.get(item.key, item.values?.getOrNull(item.default) ?: item.default)
            val found = item.values?.indexOf(stored) ?: stored
            val index = if (found in item.options.indices) found else item.default
            SheetButton(theme, SheetAction("${item.label} · ${item.options[index]}", "⇄") {
                val next = (index + 1) % item.options.size
                store.set(item.key, item.values?.get(next) ?: next)
            })
        }
        is SliderItem -> {
            val value = store.get(item.key, item.default).coerceIn(item.min, item.max)
            Text("${item.label} · $value ${item.unit}", color = Ink)
            Slider(
                value = value.toFloat(),
                onValueChange = { store.set(item.key, it.roundToInt()) },
                valueRange = item.min.toFloat()..item.max.toFloat(),
                onValueChangeFinished = { UiSounds.move() },
            )
        }
        is ActionItem -> SheetButton(theme, SheetAction(item.label, item.icon, onClick = item.onClick))
        is CustomItem -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { item.content(this) }
    }
}

/** Settings window of both apps: categories on top, the lines of the chosen one below. */
@Composable
fun SettingsPanel(theme: ConsoleThemeSpec, title: String, store: SettingsStore,
    categories: List<SettingsCategory>, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf(0) }
    val current = categories[selected.coerceIn(0, categories.lastIndex)]
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = theme.shape, color = theme.surface) {
            NavTarget()
            Column(Modifier.widthIn(max = 520.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = Ink, style = MaterialTheme.typography.titleLarge)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEachIndexed { index, category ->
                        CategoryTab(theme, category, index == selected) {
                            selected = index
                            UiSounds.move()
                        }
                    }
                }
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    current.items.forEach { SettingRow(theme, store, it) }
                }
                SheetButton(theme, SheetAction("Volver", "←", sound = UiSound.Back, onClick = onDismiss))
            }
        }
    }
}
