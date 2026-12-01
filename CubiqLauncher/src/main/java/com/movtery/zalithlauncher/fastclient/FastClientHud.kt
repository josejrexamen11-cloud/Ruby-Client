package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.lwjgl.glfw.CallbackBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val KEY_W = 87   // GLFW code for 'W'
private const val KEY_A = 65   // 'A'
private const val KEY_S = 83   // 'S'
private const val KEY_D = 68   // 'D'
private val KEY_SIZE = 40.dp
private val KEY_GAP = 3.dp
private val ACCENT = Color(0xFF55C7FF)

/** On-screen readout for the Keystrokes, CPS, Ping and FPS modules. Drag it while HUD editing is on. */
@Composable
fun FastClientHud(modifier: Modifier = Modifier) {
    val keystrokes = FastClientModules.keystrokesEnabled
    val cps = FastClientModules.cpsEnabled
    val ping = FastClientModules.pingEnabled
    val fps = FastClientModules.fpsEnabled
    val editing = FastClientModules.hudEditing
    val clock = FastClientModules.clockEnabled
    val battery = FastClientModules.batteryEnabled
    val ram = FastClientModules.ramEnabled

    remember { FastClientModules.ensureHudPositionLoaded() }

    // Redraws about every 40 ms so key flashes and the counters stay current.
    val tick by produceState(initialValue = 0L) {
        while (true) {
            value = value + 1L
            delay(40L)
        }
    }

    if (!keystrokes && !cps && !ping && !fps && !clock && !battery && !ram && !editing) return

    key(tick) {
        val dragModifier: Modifier = if (editing) {
            Modifier
                .border(1.dp, ACCENT)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        FastClientModules.hudOffsetX += drag.x
                        FastClientModules.hudOffsetY += drag.y
                    }
                }
        } else {
            Modifier
        }

        Column(
            modifier = modifier
                .offset {
                    IntOffset(
                        FastClientModules.hudOffsetX.roundToInt(),
                        FastClientModules.hudOffsetY.roundToInt()
                    )
                }
                .then(dragModifier)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (keystrokes) {
                KeystrokeLayout()
            }
            if (fps) {
                val fpsValue = CallbackBridge.getCurrentFps()
                Readout("FPS: $fpsValue", valueColor(fpsValue, good = 100, okay = 50))
            }
            if (ping) {
                val ms = FastClientModules.pingMs
                Readout(
                    if (ms == null) "Ping: --" else "Ping: ${ms}ms",
                    if (ms == null) Color.White else lowerIsBetterColor(ms, good = 100L, okay = 200L)
                )
            }
            if (cps) {
                Readout("CPS: ${FastClientModules.currentCps()}")
            }
            if (clock) {
                Readout(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
            }
            if (battery) {
                val pct = FastClientModules.batteryPercent()
                Readout(
                    if (pct == null) "Battery: --" else "Battery: $pct%",
                    if (pct == null) Color.White else valueColor(pct, good = 50, okay = 20)
                )
            }
            if (ram) {
                Readout("RAM: ${FastClientModules.ramUsedMb()} MB")
            }
            if (editing) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ACCENT)
                            .clickable { FastClientModules.saveHudEdit() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "Save", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xAA000000))
                            .clickable { FastClientModules.cancelHudEdit() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "Cancel", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** WASD keycaps with LMB and RMB below, like the reference layout. Keys light up while held. */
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
            KeyCap("LMB", FastClientModules.isHeld(FastClientModules.mouseCode(0)), KEY_SIZE * 2 + KEY_GAP)
            KeyCap("RMB", FastClientModules.isHeld(FastClientModules.mouseCode(1)), KEY_SIZE * 2 + KEY_GAP)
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

/** Green when the value is high enough, yellow when it's middling, red otherwise. */
private fun valueColor(value: Int, good: Int, okay: Int): Color = when {
    value >= good -> Color(0xFF6BE675)
    value >= okay -> Color(0xFFFFD166)
    else -> Color(0xFFFF6B6B)
}

/** Green when the value is low enough, yellow when it's middling, red otherwise. */
private fun lowerIsBetterColor(value: Long, good: Long, okay: Long): Color = when {
    value <= good -> Color(0xFF6BE675)
    value <= okay -> Color(0xFFFFD166)
    else -> Color(0xFFFF6B6B)
}

@Composable
private fun Readout(text: String, valueColor: Color = Color.White) {
    Text(
        text = text,
        color = valueColor,
        fontSize = 14.sp,
        modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
