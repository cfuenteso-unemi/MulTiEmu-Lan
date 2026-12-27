package com.multiemulan.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A game as the shared screens see it. Each app maps its own library entry to this. */
data class UiGame(val title: String, val console: UiConsole) {
    /** Same key in every screen: console and title. */
    val key: String get() = "${console.name}/$title"
}

data class DockItem(
    val label: String,
    val icon: String,
    val enabled: Boolean = true,
    val sound: UiSound = UiSound.Open,
    val action: () -> Unit,
)

private fun clockText(): String {
    val now = java.time.LocalTime.now()
    return String.format(java.util.Locale.ROOT, "%02d:%02d", now.hour, now.minute)
}

/** State of the device shown in the top bar, set by each app (battery) or by the library itself (network). */
object UiStatus {
    /** Battery level 0..100, or null when there is no battery or the app does not read it. */
    var battery by mutableStateOf<Int?>(null)

    /** True when the device has a local network address; null while unknown. */
    var online by mutableStateOf<Boolean?>(null)

    /** True when a game controller is connected; null while unknown. */
    var gamepad by mutableStateOf<Boolean?>(null)

    /** Which info sheet is open: "wifi", "battery", "gamepad", "clock" or null. */
    var sheet by mutableStateOf<String?>(null)

    // What each app knows about its device. The sheets read these when they open.
    var wifiName: () -> String? = { null }
    var batteryInfo: () -> List<String> = { emptyList() }
    var gamepadInfo: () -> List<String> = { emptyList() }
    var gamepadActions: () -> List<SheetAction> = { emptyList() }
    var openNetwork: (() -> Unit)? = null
    var openPower: (() -> Unit)? = null

    private var watching = false

    @Synchronized
    fun startNetworkWatch() {
        if (watching) return
        watching = true
        Thread({
            while (true) {
                online = runCatching { hasLanAddress() }.getOrNull()
                Thread.sleep(10_000)
            }
        }, "Network status").apply { isDaemon = true }.start()
    }
}

private fun hasLanAddress(): Boolean = java.net.NetworkInterface.getNetworkInterfaces().toList().any { nic ->
    nic.isUp && !nic.isLoopback && nic.inetAddresses.toList().any { it is java.net.Inet4Address && it.isSiteLocalAddress }
}

@Composable
private fun WifiIcon(color: Color) {
    Canvas(Modifier.size(width = 22.dp, height = 16.dp)) {
        val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        val centerX = size.width / 2
        val baseY = size.height - 1.5.dp.toPx()
        for (step in 1..3) {
            val radius = size.width / 2 * step / 3
            drawArc(color, 225f, 90f, false, Offset(centerX - radius, baseY - radius), Size(radius * 2, radius * 2), style = stroke)
        }
        drawCircle(color, 1.8.dp.toPx(), Offset(centerX, baseY))
    }
}

@Composable
private fun BatteryMeter(level: Int) {
    val fill = if (level <= 20) Color(0xFFE53935) else Color(0xFF43A047)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(Modifier.size(width = 28.dp, height = 14.dp)) {
            val body = size.width - 3.dp.toPx()
            val inset = 3.dp.toPx()
            drawRoundRect(Ink, size = Size(body, size.height), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(1.6.dp.toPx()))
            drawRoundRect(fill, topLeft = Offset(inset, inset),
                size = Size((body - 2 * inset) * level.coerceIn(0, 100) / 100f, size.height - 2 * inset),
                cornerRadius = CornerRadius(1.5.dp.toPx()))
            drawRoundRect(Ink, topLeft = Offset(body + 0.5.dp.toPx(), size.height * .3f),
                size = Size(2.dp.toPx(), size.height * .4f), cornerRadius = CornerRadius(1.dp.toPx()))
        }
        Text("$level %", color = Ink, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
internal fun GamepadIcon(color: Color, detail: Color = Color.White) {
    Canvas(Modifier.size(width = 26.dp, height = 16.dp)) {
        drawRoundRect(color, size = size, cornerRadius = CornerRadius(size.height * .45f))
        val centerY = size.height / 2
        val left = size.width * .27f
        val arm = size.height * .22f
        val line = 2.dp.toPx()
        drawLine(detail, Offset(left - arm, centerY), Offset(left + arm, centerY), strokeWidth = line, cap = StrokeCap.Round)
        drawLine(detail, Offset(left, centerY - arm), Offset(left, centerY + arm), strokeWidth = line, cap = StrokeCap.Round)
        drawCircle(detail, 1.8.dp.toPx(), Offset(size.width * .68f, centerY + 2.dp.toPx()))
        drawCircle(detail, 1.8.dp.toPx(), Offset(size.width * .80f, centerY - 2.dp.toPx()))
    }
}

private fun localAddresses(): String = runCatching {
    java.net.NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback }
        .flatMap { it.inetAddresses.toList() }.filterIsInstance<java.net.Inet4Address>().filter { it.isSiteLocalAddress }
        .mapNotNull { it.hostAddress }.distinct().joinToString()
}.getOrDefault("")

/** One icon of the status capsule. It can be pressed, and it shows the focus ring for keyboard and gamepad. */
@Composable
private fun StatusButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(Modifier.onFocusChanged { focused = it.isFocused }.clip(CircleShape)
        .then(if (focused) Modifier.border(3.dp, Cyan, CircleShape) else Modifier)
        .clickable {
            UiSounds.play(UiSound.Open)
            onClick()
        }.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}

/** The info sheet of the icon that was pressed, with the actions of this device. */
@Composable
private fun StatusSheetHost(theme: ConsoleThemeSpec) {
    val kind = UiStatus.sheet ?: return
    val close = { UiStatus.sheet = null }
    val closeAction = SheetAction("Cerrar", "✕", sound = UiSound.Back, onClick = close)
    when (kind) {
        "wifi" -> HomeMenu(theme, "Red",
            info = listOfNotNull(
                UiStatus.wifiName()?.let { "Red Wi‑Fi: $it" },
                localAddresses().takeIf { it.isNotBlank() }?.let { "Dirección IP: $it" },
                if (UiStatus.online == true) "Estado: conectado a la red local" else "Estado: sin red local",
            ),
            actions = listOfNotNull(UiStatus.openNetwork?.let { open -> SheetAction("Ajustes de red del sistema", "⚙") { open() } }) + closeAction,
            onDismiss = close)
        "battery" -> HomeMenu(theme, "Batería",
            info = listOf("Nivel: ${UiStatus.battery ?: "?"} %") + UiStatus.batteryInfo(),
            actions = listOfNotNull(UiStatus.openPower?.let { open -> SheetAction("Ajustes de energía del sistema", "⚙") { open() } }) + closeAction,
            onDismiss = close)
        "gamepad" -> HomeMenu(theme, "Mando",
            info = UiStatus.gamepadInfo().ifEmpty { listOf(if (UiStatus.gamepad == true) "Mando conectado" else "No hay mandos conectados.") },
            actions = UiStatus.gamepadActions() + closeAction,
            onDismiss = close)
        else -> {
            val now = java.time.ZonedDateTime.now()
            val date = now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy",
                java.util.Locale.forLanguageTag("es"))).replaceFirstChar { it.uppercase() }
            HomeMenu(theme, "Fecha y hora", info = listOf(date, "Hora: ${clockText()}", "Zona horaria: ${now.zone}"),
                actions = listOf(closeAction), onDismiss = close)
        }
    }
}

/** Glass capsule of the top right corner: controller, network, battery and clock. Every part opens its info. */
@Composable
private fun StatusCapsule(theme: ConsoleThemeSpec, time: String) {
    remember { UiStatus.startNetworkWatch() }
    val glass = Brush.verticalGradient(listOf(Color.White.copy(alpha = .96f), Color.White.copy(alpha = .72f)))
    val rim = Brush.verticalGradient(listOf(Color.White, theme.accent.copy(alpha = .4f)))
    Row(Modifier.shadow(3.dp, CircleShape).clip(CircleShape).background(glass).border(2.dp, rim, CircleShape)
        .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        if (UiStatus.gamepad != null) StatusButton({ UiStatus.sheet = "gamepad" }) {
            GamepadIcon(if (UiStatus.gamepad == true) theme.accent else theme.accent.copy(alpha = .35f))
        }
        if (UiStatus.online != null) StatusButton({ UiStatus.sheet = "wifi" }) {
            WifiIcon(if (UiStatus.online == true) theme.accent else theme.accent.copy(alpha = .35f))
        }
        UiStatus.battery?.let { level -> StatusButton({ UiStatus.sheet = "battery" }) { BatteryMeter(level) } }
        StatusButton({ UiStatus.sheet = "clock" }) { Text(time, color = Ink, style = theme.label, fontWeight = FontWeight.Bold) }
    }
    StatusSheetHost(theme)
}

/**
 * Top bar of the home screen: player, mode and the active filter on the left; battery and clock on the right.
 * The filter chip opens and closes the panel with the console tabs and the search.
 */
@Composable
fun HomeTopBar(theme: ConsoleThemeSpec, mode: String, filterLabel: String, filtersOpen: Boolean,
    onToggleFilters: () -> Unit, avatar: String = "P1") {
    var time by remember { mutableStateOf(clockText()) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (nanos - last > 5_000_000_000L) {
                    last = nanos
                    time = clockText()
                }
            }
        }
    }
    var focused by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(40.dp).clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color.White, theme.surface)))
            .border(2.dp, theme.accent.copy(alpha = .6f), CircleShape), contentAlignment = Alignment.Center) {
            Text(avatar, color = theme.accent, style = theme.label)
        }
        Text(mode, Modifier.background(theme.surface, theme.shape).padding(horizontal = 10.dp, vertical = 6.dp),
            color = Ink, style = theme.label, maxLines = 1)
        Text("$filterLabel ${if (filtersOpen) "▴" else "▾"}", Modifier.widthIn(max = 220.dp)
            .onFocusChanged { focused = it.isFocused }.clip(theme.shape)
            .background(if (filtersOpen) theme.accent else theme.surface.copy(alpha = .85f))
            .border(if (focused) 3.dp else 1.dp, if (focused) Cyan else theme.accent.copy(alpha = .35f), theme.shape)
            .clickable {
                UiSounds.move()
                onToggleFilters()
            }.padding(horizontal = 12.dp, vertical = 8.dp),
            color = if (filtersOpen) Color.White else Ink, style = theme.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        StatusCapsule(theme, time)
    }
}

/** One tab per console, like the colored folders of the Wii U menu. [counts] has the number of games per console (null = all). */
@Composable
fun ConsoleTabs(theme: ConsoleThemeSpec, selected: UiConsole?, counts: Map<UiConsole?, Int>,
    modifier: Modifier = Modifier, onSelect: (UiConsole?) -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (console in listOf<UiConsole?>(null) + UiConsole.entries) {
                val accent = consoleAccent(console)
                val active = console == selected
                var focused by remember { mutableStateOf(false) }
                Box(Modifier.weight(1f).onFocusChanged { focused = it.isFocused }.clip(theme.shape)
                    .background(if (active) accent else theme.surface.copy(alpha = .85f))
                    .border(if (focused) 3.dp else 1.dp, if (focused) Cyan else accent.copy(alpha = .35f), theme.shape)
                    .clickable {
                        UiSounds.move()
                        onSelect(console)
                    }.padding(vertical = 10.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    Text("${console?.label ?: "Todas"} · ${counts[console] ?: 0}", color = if (active) Color.White else Ink,
                        style = theme.label, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/** Glass game tile like the Wii U menu: cover in a translucent frame. The title shows when it has the focus or the mouse is over it (or when there is no cover). */
@Composable
fun GameTile(theme: ConsoleThemeSpec, game: UiGame, cover: ImageBitmap?, enabled: Boolean,
    favorite: Boolean = false, onFavorite: (() -> Unit)? = null,
    sound: UiSound = UiSound.Confirm, modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1f),
    onClick: () -> Unit) {
    val shape = theme.shape
    var focused by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val active = focused || hovered
    val scale by animateFloatAsState(if (active && !UiPrefs.reduceMotion) 1.07f else 1f, label = "Escala")
    val glass = Brush.verticalGradient(listOf(Color.White.copy(alpha = .96f), Color.White.copy(alpha = .72f)))
    val rim = Brush.verticalGradient(listOf(Color.White, theme.accent.copy(alpha = .4f)))
    Box(modifier.padding(5.dp)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(if (active) 14.dp else 4.dp, shape)
        .clip(shape).background(glass)
        .then(if (active) Modifier.border(4.dp, Cyan, shape) else Modifier.border(2.dp, rim, shape))
        .onFocusChanged { focused = it.isFocused }
        .hoverable(source)
        .clickable(enabled = enabled, onClick = {
            UiSounds.play(sound)
            onClick()
        }).padding(7.dp)) {
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(maxOf(theme.radius - 4.dp, 0.dp))), contentAlignment = Alignment.Center) {
            if (cover != null) Image(cover, null, Modifier.fillMaxSize())
            else Text(game.console.label, color = theme.accent, style = theme.label)
        }
        Text(game.console.label, Modifier.align(Alignment.TopStart).padding(2.dp)
            .background(consoleAccent(game.console), RoundedCornerShape(6.dp)).padding(horizontal = 5.dp, vertical = 1.dp),
            color = Color.White, fontSize = 10.sp)
        if (onFavorite != null) Text(if (favorite) "★" else "☆", Modifier.align(Alignment.TopEnd).padding(2.dp).clip(CircleShape).background(Color.White.copy(alpha = .8f))
            .clickable {
                UiSounds.move()
                onFavorite()
            }.padding(4.dp),
            color = if (favorite) Color(0xFFFFB300) else theme.accent.copy(alpha = .8f), fontSize = 18.sp)
        if (active || cover == null) Text(game.title, Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(Ink.copy(alpha = .72f)).padding(4.dp),
            color = Color.White, fontSize = 11.sp, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DockButton(theme: ConsoleThemeSpec, item: DockItem, width: Dp, showLabel: Boolean, onActive: (Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val active = focused || hovered
    LaunchedEffect(active) { onActive(active) }
    val scale by animateFloatAsState(if (active && !UiPrefs.reduceMotion) 1.14f else 1f, label = "Dock")
    val glass = Brush.verticalGradient(listOf(Color.White.copy(alpha = .98f), Color.White.copy(alpha = .75f)))
    val rim = Brush.verticalGradient(listOf(Color.White, theme.accent.copy(alpha = .4f)))
    Column(Modifier.width(width).alpha(if (item.enabled) 1f else .45f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(52.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (active) 10.dp else 3.dp, CircleShape)
            .clip(CircleShape).background(glass)
            .then(if (active) Modifier.border(4.dp, Cyan, CircleShape) else Modifier.border(2.dp, rim, CircleShape))
            .onFocusChanged { focused = it.isFocused }
            .hoverable(source)
            .clickable(enabled = item.enabled, onClick = {
                UiSounds.play(item.sound)
                item.action()
            }), contentAlignment = Alignment.Center) {
            Text(item.icon, color = theme.accent, fontSize = 22.sp)
        }
        Text(item.label, Modifier.fillMaxWidth().alpha(if (showLabel) 1f else 0f), color = Ink, style = theme.label,
            maxLines = 1, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Dock of loose round buttons. Each button gets an equal share of the width (at most 88 dp) and its name is cut with an
 * ellipsis instead of touching the next one. Only the name of the focused one shows; with nothing focused (touch) all show.
 */
@Composable
fun WiiDock(theme: ConsoleThemeSpec, items: List<DockItem>, maxWidth: Dp = 840.dp) {
    var active by remember { mutableStateOf(-1) }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(4.dp), contentAlignment = Alignment.Center) {
        val gap = 8.dp
        val available = minOf(this.maxWidth, maxWidth)
        val itemWidth = ((available - gap * (items.size - 1)) / items.size).coerceIn(48.dp, 88.dp)
        Row(Modifier.widthIn(max = maxWidth), horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally)) {
            items.forEachIndexed { index, item ->
                DockButton(theme, item, itemWidth, active < 0 || active == index) { on ->
                    if (on) active = index else if (active == index) active = -1
                }
            }
        }
    }
}
