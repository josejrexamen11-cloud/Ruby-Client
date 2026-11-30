package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.lwjgl.glfw.CallbackBridge

private const val KEY_W = 87   // GLFW code for 'W'
private const val KEY_A = 65   // 'A'
private const val KEY_S = 83   // 'S'
private const val KEY_D = 68   // 'D'
private val KEY_SIZE = 40.dp
private val KEY_GAP = 3.dp

/** On-screen readout for the Keystrokes, CPS, Ping and FPS modules. Draws nothing when all are off. */
@Composable
fun FastClientHud(modifier: Modifier = Modifier) {
    val keystrokes = FastClientModules.keystrokesEnabled
    val cps = FastClientModules.cpsEnabled
    val ping = FastClientModules.pingEnabled
    val fps = FastClientModules.fpsEnabled
    if (!keystrokes && !cps && !ping && !fps) return

    // Redraws roughly every 100 ms so held keys and the counters stay current.
    val tick by produceState(initialValue = 0L) {
        while (true) {
            value = value + 1L
            delay(100L)
        }
    }

    key(tick) {
        Column(modifier = modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (keystrokes) {
                KeystrokeLayout()
            }
            if (fps) {
                Readout("FPS: ${CallbackBridge.getCurrentFps()}")
            }
            if (ping) {
                val ms = FastClientModules.pingMs
                Readout(if (ms == null) "Ping: --" else "Ping: ${ms}ms")
            }
            if (cps) {
                Readout("CPS: ${FastClientModules.currentCps()}")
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
            .background(if (held) Color(0xDDFFFFFF) else Color(0x66000000)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (held) Color.Black else Color.White,
            fontSize = 14.sp
        )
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
