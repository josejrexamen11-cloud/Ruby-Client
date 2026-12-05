package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import org.lwjgl.glfw.CallbackBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val HUD_DEFAULTS: Map<String, Pair<Dp, Dp>> = mapOf(
    "keystrokes" to (8.dp to 8.dp),
    "fps" to (8.dp to 150.dp),
    "ping" to (8.dp to 176.dp),
    "cps" to (8.dp to 202.dp),
    "clock" to (8.dp to 228.dp),
    "battery" to (8.dp to 254.dp),
    "ram" to (8.dp to 280.dp),
)
private val ACCENT = Color(0xFFE32645)
private val EDIT_BAR = Color(0xF0282828)

/** Ruby Client in-game HUD. Modules remain independently draggable in edit mode. */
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

    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) withFrameNanos { tick++ }
    }
    val frameTick = tick

    if (!keystrokes && !cps && !ping && !fps && !clock && !battery && !ram && !crosshair && !editing) return

    Box(modifier = modifier.fillMaxSize().zIndex(if (editing) 10f else 0f)) {
        if (editing) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0x66000000)))
            EditBar(modifier = Modifier.align(Alignment.TopCenter))
        }
        if (crosshair && !editing) Crosshair(modifier = Modifier.align(Alignment.Center))

        if (keystrokes) {
            HudItem("keystrokes", editing) { RubyKeystrokesHud() }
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
    // Keep the HUD observing the display-frame ticker for live key and readout refreshes.
    @Suppress("UNUSED_EXPRESSION")
    frameTick
}

@Composable
private fun HudItem(id: String, editing: Boolean, content: @Composable () -> Unit) {
    val (baseX, baseY) = HUD_DEFAULTS[id] ?: (8.dp to 8.dp)
    val drag = FastClientModules.hudOffset(id)
    val editModifier = if (editing) {
        Modifier
            .border(1.dp, ACCENT, RoundedCornerShape(6.dp))
            .pointerInput(id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    FastClientModules.moveHud(id, dragAmount.x, dragAmount.y)
                }
            }
    } else Modifier

    Box(
        modifier = Modifier
            .offset(baseX, baseY)
            .offset { IntOffset(drag.x.roundToInt(), drag.y.roundToInt()) }
            .then(editModifier)
            .padding(4.dp)
    ) {
        content()
    }
}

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
        Text("HUD EDITOR", color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text("Drag each module", color = Color(0xAAFFFFFF), fontSize = 12.sp)
        Spacer(Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ACCENT)
                .clickable { FastClientModules.saveHudEdit() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("Save", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x33FFFFFF))
                .clickable { FastClientModules.cancelHudEdit() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("Cancel", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Crosshair(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val gap = 4.dp.toPx()
        val length = 6.dp.toPx()
        val stroke = 2.dp.toPx()
        drawLine(Color.White, Offset(cx - gap - length, cy), Offset(cx - gap, cy), stroke)
        drawLine(Color.White, Offset(cx + gap, cy), Offset(cx + gap + length, cy), stroke)
        drawLine(Color.White, Offset(cx, cy - gap - length), Offset(cx, cy - gap), stroke)
        drawLine(Color.White, Offset(cx, cy + gap), Offset(cx, cy + gap + length), stroke)
    }
}

@Composable
private fun Readout(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 14.sp,
        modifier = Modifier
            .background(Color(0x88000000))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
