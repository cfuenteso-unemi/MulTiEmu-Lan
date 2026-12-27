package com.multiemulan.app

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multiemulan.shared.Console
import com.multiemulan.shared.NesButton
import kotlin.math.roundToInt

/** Where a control sits (center, as a fraction of the screen) and how much bigger or smaller than normal it is. */
internal data class PadSpec(val x: Float, val y: Float, val scale: Float = 1f)

private enum class Kind { Direction, Face, Shoulder, System }

private class PadControl(val id: String, val kind: Kind, val button: NesButton?, val label: String, val color: Color = Color.Gray)

/** Edit mode of the on-screen controls: drag to move, tap to pick, − and + to resize. */
internal object ControlsEditor {
    var editing by mutableStateOf(false)
    var selected by mutableStateOf<String?>(null)

    fun start() {
        selected = null
        editing = true
    }
}

private val red = Color(0xFFD83A3A)
private val teal = Color(0xFF2FB5A5)
private val blue = Color(0xFF2C82D6)
private val yellow = Color(0xFFE8B730)
private val green = Color(0xFF3FAE5A)
private val violet = Color(0xFF7A6FD0)
private val direction = PadControl("dir", Kind.Direction, null, "")

private fun controlsFor(console: Console): List<PadControl> = when (console) {
    Console.NEOGEO -> listOf(
        direction,
        PadControl("nd", Kind.Face, NesButton.X, "D", blue), PadControl("na", Kind.Face, NesButton.B, "A", red),
        PadControl("nc", Kind.Face, NesButton.Y, "C", teal), PadControl("nb", Kind.Face, NesButton.A, "B", red),
        PadControl("select", Kind.System, NesButton.SELECT, "Coin"), PadControl("start", Kind.System, NesButton.START, "Start"),
    )
    Console.NES -> listOf(
        direction, PadControl("b", Kind.Face, NesButton.B, "B", red), PadControl("a", Kind.Face, NesButton.A, "A", red),
        PadControl("select", Kind.System, NesButton.SELECT, "Select"), PadControl("start", Kind.System, NesButton.START, "Start"),
    )
    Console.SNES -> listOf(
        direction,
        PadControl("y", Kind.Face, NesButton.Y, "Y", green), PadControl("x", Kind.Face, NesButton.X, "X", blue),
        PadControl("b", Kind.Face, NesButton.B, "B", yellow), PadControl("a", Kind.Face, NesButton.A, "A", red),
        PadControl("l", Kind.Shoulder, NesButton.L, "L"), PadControl("r", Kind.Shoulder, NesButton.R, "R"),
        PadControl("select", Kind.System, NesButton.SELECT, "Select"), PadControl("start", Kind.System, NesButton.START, "Start"),
    )
    Console.GBA -> listOf(
        direction, PadControl("b", Kind.Face, NesButton.B, "B", violet), PadControl("a", Kind.Face, NesButton.A, "A", violet),
        PadControl("l", Kind.Shoulder, NesButton.L, "L"), PadControl("r", Kind.Shoulder, NesButton.R, "R"),
        PadControl("select", Kind.System, NesButton.SELECT, "Select"), PadControl("start", Kind.System, NesButton.START, "Start"),
    )
}

private fun landscapeDefaults(console: Console): Map<String, PadSpec> = when (console) {
    Console.NEOGEO -> mapOf(
        "dir" to PadSpec(.13f, .68f), "nd" to PadSpec(.80f, .50f), "na" to PadSpec(.92f, .46f),
        "nc" to PadSpec(.77f, .74f), "nb" to PadSpec(.89f, .80f),
        "select" to PadSpec(.12f, .10f), "start" to PadSpec(.86f, .10f),
    )
    Console.NES -> mapOf(
        "dir" to PadSpec(.13f, .68f), "b" to PadSpec(.78f, .72f), "a" to PadSpec(.90f, .58f),
        "select" to PadSpec(.43f, .92f), "start" to PadSpec(.57f, .92f),
    )
    Console.SNES -> mapOf(
        "dir" to PadSpec(.13f, .68f), "y" to PadSpec(.76f, .62f), "x" to PadSpec(.85f, .45f),
        "b" to PadSpec(.85f, .79f), "a" to PadSpec(.94f, .62f), "l" to PadSpec(.10f, .12f), "r" to PadSpec(.90f, .12f),
        "select" to PadSpec(.43f, .92f), "start" to PadSpec(.57f, .92f),
    )
    Console.GBA -> mapOf(
        "dir" to PadSpec(.13f, .68f), "b" to PadSpec(.80f, .72f), "a" to PadSpec(.92f, .58f),
        "l" to PadSpec(.10f, .12f), "r" to PadSpec(.90f, .12f),
        "select" to PadSpec(.43f, .92f), "start" to PadSpec(.57f, .92f),
    )
}

private fun portraitDefaults(console: Console): Map<String, PadSpec> = when (console) {
    Console.NEOGEO -> mapOf(
        "dir" to PadSpec(.25f, .58f), "nd" to PadSpec(.60f, .38f), "na" to PadSpec(.84f, .34f),
        "nc" to PadSpec(.58f, .68f), "nb" to PadSpec(.82f, .72f),
        "select" to PadSpec(.36f, .93f), "start" to PadSpec(.64f, .93f),
    )
    Console.NES -> mapOf(
        "dir" to PadSpec(.25f, .55f), "b" to PadSpec(.62f, .68f), "a" to PadSpec(.84f, .55f),
        "select" to PadSpec(.38f, .92f), "start" to PadSpec(.62f, .92f),
    )
    Console.SNES -> mapOf(
        "dir" to PadSpec(.22f, .60f), "y" to PadSpec(.58f, .62f), "x" to PadSpec(.74f, .40f),
        "b" to PadSpec(.74f, .82f), "a" to PadSpec(.90f, .62f), "l" to PadSpec(.15f, .12f), "r" to PadSpec(.85f, .12f),
        "select" to PadSpec(.40f, .93f), "start" to PadSpec(.60f, .93f),
    )
    Console.GBA -> mapOf(
        "dir" to PadSpec(.24f, .58f), "b" to PadSpec(.64f, .70f), "a" to PadSpec(.84f, .55f),
        "l" to PadSpec(.15f, .12f), "r" to PadSpec(.85f, .12f),
        "select" to PadSpec(.40f, .93f), "start" to PadSpec(.60f, .93f),
    )
}

/** Saved positions and sizes, one set per console and orientation, plus the choice between cross and stick. */
private class PadLayouts(context: Context) {
    private val prefs = context.getSharedPreferences("controls", Context.MODE_PRIVATE)
    private val overrides = mutableStateMapOf<String, PadSpec>()
    private val styles = mutableStateMapOf<String, Int>()

    private fun key(console: Console, landscape: Boolean, id: String) = "${console.name}_${if (landscape) "l" else "p"}_$id"

    fun spec(console: Console, landscape: Boolean, id: String): PadSpec {
        val k = key(console, landscape, id)
        overrides[k]?.let { return it }
        val stored = prefs.getString(k, null)?.split(';')?.mapNotNull { it.toFloatOrNull() }
        if (stored != null && stored.size == 3) {
            return PadSpec(stored[0].coerceIn(0f, 1f), stored[1].coerceIn(0f, 1f), stored[2].coerceIn(.5f, 2.2f))
        }
        val defaults = if (landscape) landscapeDefaults(console) else portraitDefaults(console)
        return defaults[id] ?: PadSpec(.5f, .5f)
    }

    fun set(console: Console, landscape: Boolean, id: String, spec: PadSpec) {
        val k = key(console, landscape, id)
        overrides[k] = spec
        prefs.edit().putString(k, "${spec.x};${spec.y};${spec.scale}").apply()
    }

    fun reset(console: Console, landscape: Boolean, ids: List<String>) {
        val editor = prefs.edit()
        for (id in ids) {
            val k = key(console, landscape, id)
            overrides.remove(k)
            editor.remove(k)
        }
        editor.apply()
    }

    /** 0 cross, 1 analog stick. Neo Geo starts with the stick, like an arcade cabinet. */
    fun style(console: Console): Int =
        styles[console.name] ?: prefs.getInt("${console.name}_dir", if (console == Console.NEOGEO) 1 else 0)

    fun setStyle(console: Console, value: Int) {
        styles[console.name] = value
        prefs.edit().putInt("${console.name}_dir", value).apply()
    }
}

private fun dims(control: PadControl, unit: Dp, scale: Float, console: Console): Pair<Dp, Dp> = when (control.kind) {
    Kind.Direction -> (unit * .50f * scale).let { it to it }
    Kind.Face -> (unit * (if (console == Console.NES || console == Console.GBA) .22f else .19f) * scale).let { it to it }
    Kind.Shoulder -> unit * .30f * scale to unit * .12f * scale
    Kind.System -> unit * .26f * scale to unit * .11f * scale
}

private fun Modifier.touch(enabled: Boolean, onChange: (Boolean) -> Unit): Modifier =
    if (!enabled) this else pointerInput(Unit) {
        awaitPointerEventScope {
            var held = false
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val down = event.changes.any { it.pressed }
                    if (down != held) {
                        held = down
                        onChange(down)
                    }
                    event.changes.forEach { it.consume() }
                }
            } finally {
                if (held) onChange(false)
            }
        }
    }

@Composable
private fun FaceButton(control: PadControl, diameter: Dp, editing: Boolean, onChange: (Boolean) -> Unit) {
    var held by remember { mutableStateOf(false) }
    val update by rememberUpdatedState(onChange)
    Box(Modifier.size(diameter).scale(if (held) .92f else 1f).touch(!editing) { down ->
        held = down
        update(down)
    }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val base = if (held) lerp(control.color, Color.White, .3f) else control.color
            drawCircle(Color.Black.copy(alpha = .35f), r * .94f, center + Offset(0f, r * .07f))
            drawCircle(
                Brush.radialGradient(
                    colors = listOf(lerp(base, Color.White, .55f), base, lerp(base, Color.Black, .45f)),
                    center = Offset(size.width * .38f, size.height * .32f), radius = r * 1.3f,
                ),
                r * .94f,
            )
            drawCircle(Color.White.copy(alpha = .8f), r * .94f, style = Stroke(r * .07f))
            drawOval(Color.White.copy(alpha = .3f), Offset(r * .45f, r * .16f), Size(r * 1.1f, r * .55f))
        }
        Text(control.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (diameter.value * .38f).sp)
    }
}

@Composable
private fun PillButton(control: PadControl, width: Dp, height: Dp, editing: Boolean, onChange: (Boolean) -> Unit) {
    var held by remember { mutableStateOf(false) }
    val update by rememberUpdatedState(onChange)
    val shape = RoundedCornerShape(50)
    Box(Modifier.size(width, height).clip(shape)
        .background(if (held) Cyan else Color.White.copy(alpha = .85f))
        .border(1.5.dp, Color.White, shape)
        .touch(!editing) { down ->
            held = down
            update(down)
        }, contentAlignment = Alignment.Center) {
        Text(control.label, color = Ink, fontWeight = FontWeight.Bold, maxLines = 1,
            fontSize = (height.value * .42f).coerceIn(9f, 14f).sp)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.arrow(from: Offset, dir: Offset, length: Float, color: Color) {
    val side = Offset(-dir.y, dir.x)
    val path = Path().apply {
        moveTo(from.x + dir.x * length, from.y + dir.y * length)
        lineTo(from.x - dir.x * length * .4f + side.x * length * .75f, from.y - dir.y * length * .4f + side.y * length * .75f)
        lineTo(from.x - dir.x * length * .4f - side.x * length * .75f, from.y - dir.y * length * .4f - side.y * length * .75f)
        close()
    }
    drawPath(path, color)
}

/** Cross or analog stick. One finger can slide across all four directions, and two at once make a diagonal. */
@Composable
private fun DirectionPad(diameter: Dp, stick: Boolean, editing: Boolean, send: (NesButton, Boolean) -> Unit) {
    val callback by rememberUpdatedState(send)
    var knob by remember { mutableStateOf(Offset.Zero) }
    var pressed by remember { mutableStateOf(emptySet<NesButton>()) }
    Box(Modifier.size(diameter).pointerInput(editing) {
        if (editing) return@pointerInput
        awaitPointerEventScope {
            var current = emptySet<NesButton>()
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val touch = event.changes.firstOrNull { it.pressed }
                    var next = emptySet<NesButton>()
                    if (touch != null) {
                        val radius = size.width / 2f
                        var v = touch.position - Offset(radius, size.height / 2f)
                        val length = v.getDistance()
                        if (length > radius) v = v * (radius / length)
                        knob = v
                        val limit = radius * .33f
                        if (v.x < -limit) next = next + NesButton.LEFT
                        if (v.x > limit) next = next + NesButton.RIGHT
                        if (v.y < -limit) next = next + NesButton.UP
                        if (v.y > limit) next = next + NesButton.DOWN
                        event.changes.forEach { it.consume() }
                    } else {
                        knob = Offset.Zero
                    }
                    if (next != current) {
                        (current - next).forEach { callback(it, false) }
                        (next - current).forEach { callback(it, true) }
                        current = next
                        pressed = next
                    }
                }
            } finally {
                current.forEach { callback(it, false) }
            }
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            if (stick) {
                drawCircle(Color.Black.copy(alpha = .30f), r)
                drawCircle(Color.White.copy(alpha = .7f), r * .98f, style = Stroke(r * .04f))
                val kr = r * .38f
                val c = center + knob * .62f
                drawCircle(Color.Black.copy(alpha = .35f), kr, c + Offset(0f, kr * .12f))
                drawCircle(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8A80), Color(0xFFD32F2F), Color(0xFF7F1717)),
                        center = c + Offset(-kr * .3f, -kr * .35f), radius = kr * 1.5f,
                    ),
                    kr, c,
                )
                drawCircle(Color.White.copy(alpha = .8f), kr, c, style = Stroke(kr * .06f))
            } else {
                val w = size.width
                val arm = w * .34f
                val body = Color(0xFFEDE3BD).copy(alpha = .9f)
                val corner = CornerRadius(arm * .28f)
                drawRoundRect(body, Offset((w - arm) / 2f, 0f), Size(arm, w), corner)
                drawRoundRect(body, Offset(0f, (w - arm) / 2f), Size(w, arm), corner)
                drawRoundRect(Color.White, Offset((w - arm) / 2f, 0f), Size(arm, w), corner, style = Stroke(w * .018f))
                drawRoundRect(Color.White, Offset(0f, (w - arm) / 2f), Size(w, arm), corner, style = Stroke(w * .018f))
                val len = w * .075f
                val mid = w / 2f
                fun tint(b: NesButton) = if (b in pressed) Cyan else Ink.copy(alpha = .6f)
                arrow(Offset(mid, w * .15f), Offset(0f, -1f), len, tint(NesButton.UP))
                arrow(Offset(mid, w * .85f), Offset(0f, 1f), len, tint(NesButton.DOWN))
                arrow(Offset(w * .15f, mid), Offset(-1f, 0f), len, tint(NesButton.LEFT))
                arrow(Offset(w * .85f, mid), Offset(1f, 0f), len, tint(NesButton.RIGHT))
            }
        }
    }
}

@Composable
private fun EditChip(label: String, onClick: () -> Unit) {
    Text(label, Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = .18f)).clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 6.dp), color = Color.White, fontSize = 12.sp, maxLines = 1)
}

/**
 * On-screen controls laid out like an arcade emulator: an analog stick or cross on the left, round colored buttons on the
 * right, and Coin/Start or Select/Start at the edges. Every control can be moved and resized from "Editar controles".
 */
@Composable
internal fun Controller(console: Console, size: Float, send: (NesButton, Boolean) -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember(context) { PadLayouts(context) }
    val editing = ControlsEditor.editing
    DisposableEffect(Unit) { onDispose { ControlsEditor.editing = false } }
    val controls = remember(console) { controlsFor(console) }
    val callback by rememberUpdatedState(send)
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        val unit = minOf(maxWidth, maxHeight) * size
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        if (editing) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .4f))
            .pointerInput(Unit) { detectTapGestures { ControlsEditor.selected = null } })
        for (control in controls) key(control.id) {
            val spec = store.spec(console, landscape, control.id)
            val (w, h) = dims(control, unit, spec.scale, console)
            val wPx = with(density) { w.toPx() }
            val hPx = with(density) { h.toPx() }
            val round = control.kind == Kind.Direction || control.kind == Kind.Face
            val selected = editing && ControlsEditor.selected == control.id
            val latest by rememberUpdatedState(spec)
            Box(Modifier
                .offset { IntOffset((spec.x * widthPx - wPx / 2f).roundToInt(), (spec.y * heightPx - hPx / 2f).roundToInt()) }
                .size(w, h)
                .then(if (!editing) Modifier else Modifier
                    .border(if (selected) 3.dp else 1.5.dp, if (selected) Cyan else Color.White.copy(alpha = .8f),
                        if (round) CircleShape else RoundedCornerShape(50))
                    .pointerInput(control.id) { detectTapGestures { ControlsEditor.selected = control.id } }
                    .pointerInput(control.id, landscape) {
                        var start = PadSpec(0f, 0f)
                        var moved = Offset.Zero
                        detectDragGestures(
                            onDragStart = {
                                ControlsEditor.selected = control.id
                                start = latest
                                moved = Offset.Zero
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                moved += amount
                                store.set(console, landscape, control.id, start.copy(
                                    x = (start.x + moved.x / widthPx).coerceIn(.02f, .98f),
                                    y = (start.y + moved.y / heightPx).coerceIn(.04f, .98f),
                                ))
                            },
                        )
                    })) {
                when (control.kind) {
                    Kind.Direction -> DirectionPad(w, store.style(console) == 1, editing) { b, down -> callback(b, down) }
                    Kind.Face -> FaceButton(control, w, editing) { down -> control.button?.let { callback(it, down) } }
                    else -> PillButton(control, w, h, editing) { down -> control.button?.let { callback(it, down) } }
                }
            }
        }
        if (editing) {
            val chosen = ControlsEditor.selected
            fun resize(delta: Float) {
                val id = chosen ?: return
                val current = store.spec(console, landscape, id)
                store.set(console, landscape, id, current.copy(scale = (current.scale + delta).coerceIn(.5f, 2.2f)))
            }
            Row(Modifier.align(Alignment.TopCenter).padding(top = 8.dp).clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = .75f)).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (chosen == null) "Arrastra para mover · toca para elegir" else "Tamaño del botón elegido",
                    color = Color.White, fontSize = 12.sp, maxLines = 1)
                EditChip("−") { resize(-.1f) }
                EditChip("+") { resize(.1f) }
                if (controls.any { it.kind == Kind.Direction }) {
                    EditChip(if (store.style(console) == 1) "Cruceta" else "Palanca") {
                        store.setStyle(console, if (store.style(console) == 1) 0 else 1)
                    }
                }
                EditChip("Restaurar") { store.reset(console, landscape, controls.map { it.id }) }
                EditChip("Listo") { ControlsEditor.editing = false }
            }
        }
    }
}
