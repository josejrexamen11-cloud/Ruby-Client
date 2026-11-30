package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.lwjgl.glfw.CallbackBridge

/** On-screen readout for the Keystrokes and CPS modules. Draws nothing when both are off. */
@Composable
fun FastClientHud(modifier: Modifier = Modifier) {
    val keystrokes = FastClientModules.keystrokesEnabled
    val cps = FastClientModules.cpsEnabled
    val ping = FastClientModules.pingEnabled
    val fps = FastClientModules.fpsEnabled
    if (!keystrokes && !cps && !ping && !fps) return

    // Redraws roughly every 100 ms so held keys and CPS stay current.
    val tick by produceState(initialValue = 0L) {
        while (true) {
            value = value + 1L
            delay(100L)
        }
    }

    key(tick) {
        Column(modifier = modifier.padding(8.dp)) {
            if (keystrokes) {
                val held = FastClientModules.pressedKeysSnapshot()
                Text(
                    text = if (held.isEmpty()) "" else held.joinToString(" ") { keyLabel(it) },
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (fps) {
                Text(
                    text = "FPS: ${CallbackBridge.getCurrentFps()}",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (ping) {
                val ms = FastClientModules.pingMs
                Text(
                    text = if (ms == null) "Ping: --" else "Ping: ${ms}ms",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (cps) {
                Text(
                    text = "CPS: ${FastClientModules.currentCps()}",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.background(Color(0x88000000)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun keyLabel(code: Int): String =
    if (code in 32..126) code.toChar().uppercaseChar().toString() else "K$code"
