package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val ACCENT = Color(0xFF55C7FF)
private val PANEL = Color(0xF0161A22)

private data class ModuleEntry(
    val name: String,
    val description: String,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

/** Lunar-style module panel: dark card, tiles per module, tap a tile to switch it on or off. */
@Composable
fun ModMenuDialog(onDismiss: () -> Unit, onEditHud: () -> Unit = {}) {
    FastClientModules.ensureHudPositionLoaded()
    val modules = listOf(
        ModuleEntry(
            name = "Keystrokes",
            description = "WASD and mouse button display",
            enabled = FastClientModules.keystrokesEnabled,
            onToggle = { FastClientModules.keystrokesEnabled = !FastClientModules.keystrokesEnabled }
        ),
        ModuleEntry(
            name = "CPS",
            description = "Clicks per second",
            enabled = FastClientModules.cpsEnabled,
            onToggle = { FastClientModules.cpsEnabled = !FastClientModules.cpsEnabled }
        ),
        ModuleEntry(
            name = "Ping",
            description = "Latency to the server you joined",
            enabled = FastClientModules.pingEnabled,
            onToggle = { FastClientModules.pingEnabled = !FastClientModules.pingEnabled }
        ),
        ModuleEntry(
            name = "FPS Boost",
            description = "Uncapped FPS, no vsync, fast graphics at launch",
            enabled = FastClientModules.fpsBoostEnabled,
            onToggle = { FastClientModules.setFpsBoost(!FastClientModules.fpsBoostEnabled) }
        ),
        ModuleEntry(
            name = "FPS",
            description = "Frames per second",
            enabled = FastClientModules.fpsEnabled,
            onToggle = { FastClientModules.fpsEnabled = !FastClientModules.fpsEnabled }
        ),
        ModuleEntry(
            name = "Clock",
            description = "Current time, HH:mm",
            enabled = FastClientModules.clockEnabled,
            onToggle = {
                FastClientModules.clockEnabled = !FastClientModules.clockEnabled
                FastClientModules.setFlag("clock", FastClientModules.clockEnabled)
            }
        ),
        ModuleEntry(
            name = "Battery",
            description = "Device battery level",
            enabled = FastClientModules.batteryEnabled,
            onToggle = {
                FastClientModules.batteryEnabled = !FastClientModules.batteryEnabled
                FastClientModules.setFlag("battery", FastClientModules.batteryEnabled)
            }
        ),
        ModuleEntry(
            name = "RAM",
            description = "Memory used by the game process",
            enabled = FastClientModules.ramEnabled,
            onToggle = {
                FastClientModules.ramEnabled = !FastClientModules.ramEnabled
                FastClientModules.setFlag("ram", FastClientModules.ramEnabled)
            }
        ),
        ModuleEntry(
            name = "OPTIMIZE",
            description = "FPS boost: lower-cost graphics on next launch",
            enabled = FastClientModules.fpsBoostEnabled,
            onToggle = {
                FastClientModules.fpsBoostEnabled = !FastClientModules.fpsBoostEnabled
                FastClientModules.setFlag("fps_boost", FastClientModules.fpsBoostEnabled)
            }
        ),
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 520.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(PANEL)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MOON CLIENT",
                        color = ACCENT,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Modules",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "X", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            modules.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { entry ->
                        ModuleTile(entry = entry, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x3355C7FF))
                    .clickable {
                        FastClientModules.beginHudEdit()
                        onEditHud()
                    }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Edit HUD", color = ACCENT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "Changes apply immediately.",
                color = Color(0x88FFFFFF),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ModuleTile(entry: ModuleEntry, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (entry.enabled) Color(0x3355C7FF) else Color(0x22FFFFFF))
            .clickable(onClick = entry.onToggle)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (entry.enabled) ACCENT else Color(0x66FFFFFF))
            )
        }
        Text(
            text = entry.description,
            color = Color(0xAAFFFFFF),
            fontSize = 12.sp
        )
        Text(
            text = if (entry.enabled) "ON" else "OFF",
            color = if (entry.enabled) ACCENT else Color(0x88FFFFFF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
