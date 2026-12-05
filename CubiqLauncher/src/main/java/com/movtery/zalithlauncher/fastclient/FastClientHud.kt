package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.lwjgl.glfw.CallbackBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val KEY_W = 87   // GLFW code for 'W'
private const val KEY_A = 65   // 'A'
private const val KEY_S = 83   // 'S'
private const val KEY_D = 68   // 'D'
private const val KEY_SPACE = 32   // space bar
private val KEY_SIZE = 40.dp
private val KEY_GAP = 3.dp
private val ACCENT = Color(0xFFE0233C)   // Ruby red for the HUD editor
private val EDIT_BAR = Color(0xF0282828)

/** Where each module sits before it is dragged: x and y in dp from the top-left corner. */
private val HUD_DEFAULTS: Map<String, Pair<Dp, Dp>> = mapOf(
    "keystrokes" to (8.dp to 8.dp),
    "fps" to (8.dp to 150.dp),
    "ping" to (8.dp to 176.dp),
    "cps" to (8.dp to 202.dp),
    "clock" to (8.dp to 228.dp),
    "battery" to (8.dp to 254.dp),
    "ram" to (8.dp to 280.dp),
)

/** On-screen HUD. Each module can be dragged on its own while HUD editing is on. */
@Composable
fun FastClientHud(modifier: Modifier = Modifier) {
    val keystrokes = FastClientModules.keystrokesEnabled
    val cps = FastClientModules.cpsEnabled
    val ping = FastClientModules.pingEnabled
    val fps = FastClientModules.fpsEnabled
    val clock = FastClientModules.clockEnabled
    val battery = FastClientModules.batteryEnabled
    val ram = FastClientModules.ramEnabled
    val crosshair = FastClientModules.crosshairEnabled
    val editing = FastClientModules.hudEditing

    remember { FastClientModules.ensureHudPositionLoaded() }

    // Advances once per display frame so key flashes, the clock and the counters stay current.
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { tick++ }
        }
    }

    if (!keystrokes && !cps && !ping && !fps && !clock && !battery && !ram && !crosshair && !editing) return

    // Reading tick here redraws the HUD every 40 ms without recreating the modules,
    // so a drag in progress is not cancelled.
    run {
        // While editing, the HUD sits above the touch controls so its modules can be dragged.
        Box(modifier = modifier.fillMaxSize().zIndex(if (editing) 10f else 0f)) {
            if (editing) {
                // Dims the game while editing, like Lunar's HUD editor.
                Box(modifier = Modifier.fillMaxSize().background(Color(0x66000000)))
                EditBar(modifier = Modifier.align(Alignment.TopCenter))
            }
            if (crosshair && !editing) {
                Crosshair(modifier = Modifier.align(Alignment.Center))
            }
            if (keystrokes) {
                HudItem("keystrokes", editing) { KeystrokeLayout() }
            }
            if (fps) {
                HudItem("fps", editing) {
                    Readout("FPS: ${CallbackBridge.getCurrentFps()}")
                    Readout("dbg k${FastClientModules.keyEventCount} m${FastClientModules.mouseEventCount} ${FastClientModules.serverForDebug()}")
                }
            }
            if (ping) {
                HudItem("ping", editing) {
                    val ms = FastClientModules.pingMs
                    Readout(if (ms == null) "Ping: --" else "Ping: ${ms}ms")
                }
            }
            if (cps) {
                HudItem("cps", editing) { Readout("CPS: ${FastClientModules.currentCps()}") }
            }
            if (clock) {
                HudItem("clock", editing) {
                    Readout(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                }
            }
            if (battery) {
                HudItem("battery", editing) {
                    val pct = FastClientModules.batteryPercent()
                    Readout(if (pct == null) "Battery: --" else "Battery: $pct%")
                }
            }
            if (ram) {
                HudItem("ram", editing) { Readout("RAM: ${FastClientModules.ramUsedMb()} MB") }
            }
        }
    }
}

/** One HUD module: placed at its default spot plus its saved drag offset, draggable while editing. */
@Composable
private fun HudItem(id: String, editing: Boolean, content: @Composable () -> Unit) {
    val (baseX, baseY) = HUD_DEFAULTS[id] ?: (8.dp to 8.dp)
    val drag = FastClientModules.hudOffset(id)
    val editMod = if (editing) {
        Modifier
            .border(1.dp, ACCENT, RoundedCornerShape(4.dp))
            .pointerInput(id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    FastClientModules.moveHud(id, dragAmount.x, dragAmount.y)
                }
            }
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .offset(baseX, baseY)
            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
            .then(editMod)
            .padding(4.dp)
    ) {
        content()
    }
}

/** Top bar shown during HUD editing: drag each module, then Save or Cancel. */
@Composable
private fun EditBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(EDIT_BAR)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "HUD EDITOR", color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Drag each module", color = Color(0xAAFFFFFF), fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ACCENT)
                .clickable { FastClientModules.saveHudEdit() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = "Save", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x33FFFFFF))
                .clickable { FastClientModules.cancelHudEdit() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = "Cancel", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** WASD keycaps with a full-width space bar below. Keys light up while held. */
@Composable
private fun KeystrokeLayout() {
    Column(verticalArrangement = Arrangement.spacedBy(KEY_GAP)) {
        Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP)) {
            Spacer(modifier = Modifier.width(KEY_SIZE + KEY_GAP))
            KeyCap("W", FastClientModules.isHeld(KEY_W), KEY_SIZE)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP)) {
            KeyCap("A", FastClientModules.isHeld(KEY_A), KEY_SIZE)
            KeyCap("S", FastClientModules.isHeld(KEY_S), KEY_SIZE)
            KeyCap("D", FastClientModules.isHeld(KEY_D), KEY_SIZE)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KEY_GAP)) {
            KeyCap("LMB", FastClientModules.isHeld(FastClientModules.mouseCode(0)), KEY_SIZE * 1.5f + KEY_GAP * 0.5f)
            KeyCap("RMB", FastClientModules.isHeld(FastClientModules.mouseCode(1)), KEY_SIZE * 1.5f + KEY_GAP * 0.5f)
        }
    }
}

@Composable
private fun KeyCap(label: String, held: Boolean, width: Dp) {
    Box(
        modifier = Modifier
            .size(width = width, height = KEY_SIZE)
            .background(if (held) Color(0xEEFFFFFF) else Color(0xAA000000)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (held) Color.Black else Color.White,
            fontSize = 14.sp
        )
    }
}

/** Small white crosshair at the centre of the screen. */
@Composable
private fun Crosshair(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val gap = 4.dp.toPx()
        val len = 6.dp.toPx()
        val stroke = 2.dp.toPx()
        val color = Color.White
        drawLine(color, Offset(cx - gap - len, cy), Offset(cx - gap, cy), stroke)
        drawLine(color, Offset(cx + gap, cy), Offset(cx + gap + len, cy), stroke)
        drawLine(color, Offset(cx, cy - gap - len), Offset(cx, cy - gap), stroke)
        drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + gap + len), stroke)
    }
}

@Composable
private fun Readout(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 14.sp,
        modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
