package com.movtery.zalithlauncher.fastclient

// Tab row, dark panel and card styling adapted from the MIT-licensed "Lunar Client"
// Tampermonkey script by DS Client (GEORGECR), which restyles the bloxd.io web game.

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.ui.components.DefaultSwitch

private val ACCENT = Color(0xFF55C7FF)
private val PANEL = Color(0xFF282828)
private val CARD = Color(0xFF323232)
private val CARD_ON = Color(0xFF3A3F47)

private data class ModuleEntry(
    val name: String,
    val description: String,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

/** Lunar-style mod list: dark panel, search box, one card per module with an on/off switch. */
@Composable
fun ModMenuDialog(onDismiss: () -> Unit, onEditHud: () -> Unit = {}) {
    FastClientModules.ensureHudPositionLoaded()
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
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
    )

    val shown = modules.filter { it.name.contains(query.trim(), ignoreCase = true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(20.dp))
                .background(PANEL)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Mods", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Moon Client", color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CARD)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "X", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CARD)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(text = "Search mods", color = Color(0x88FFFFFF), fontSize = 14.sp)
                        }
                        inner()
                    }
                )
            }

            TabRow(selected = tab, onSelect = { tab = it })

            if (tab == 0) LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(shown) { entry ->
                    ModCard(entry = entry)
                }
                if (shown.isEmpty()) {
                    item {
                        Text(text = "No mods match \"$query\".", color = Color(0x88FFFFFF), fontSize = 13.sp)
                    }
                }
            }

            if (tab != 0) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (tab == 1) "Settings are coming soon." else "Cosmetics are coming soon.",
                        color = Color(0x88FFFFFF),
                        fontSize = 13.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ACCENT)
                    .clickable {
                        FastClientModules.beginHudEdit()
                        onEditHud()
                    }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Edit HUD", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TabRow(selected: Int, onSelect: (Int) -> Unit) {
    val labels = listOf("MODS", "SETTINGS", "COSMETICS")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (index == selected) Color(0xFFA52D2D) else CARD)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ModCard(entry: ModuleEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (entry.enabled) CARD_ON else CARD)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (entry.enabled) ACCENT else Color(0x44FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.name.take(1),
                color = if (entry.enabled) Color.Black else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = entry.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = entry.description, color = Color(0xAAFFFFFF), fontSize = 12.sp)
        }
        DefaultSwitch(checked = entry.enabled, onCheckedChange = { entry.onToggle() })
    }
}
