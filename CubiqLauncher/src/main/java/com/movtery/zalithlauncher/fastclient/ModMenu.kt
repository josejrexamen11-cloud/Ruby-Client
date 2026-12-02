package com.movtery.zalithlauncher.fastclient

// Layout follows the Ruby Client mod menu mockup: red-and-black sidebar with nav tabs,
// header with search, two-column module cards with red toggles, and a bottom action bar.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val RUBY_RED = Color(0xFFE0233C)
private val RUBY_RED_DARK = Color(0xFF8E0F22)
private val MENU_BG = Color(0xFF0A0A0A)
private val SIDEBAR_BG = Color(0xFF000000)
private val CARD_BG = Color(0xFF141414)
private val MUTED = Color(0xAAFFFFFF)

private data class ModuleEntry(
    val name: String,
    val description: String,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

private enum class MenuTab(val label: String) {
    MODS("Mod Menu"),
    SETTINGS("Settings"),
    PROFILES("Profiles"),
    COSMETICS("Cosmetics")
}

/** Ruby Client mod menu: sidebar, search, two-column module grid, Edit HUD bar. */
@Composable
fun ModMenuDialog(onDismiss: () -> Unit, onEditHud: () -> Unit = {}) {
    FastClientModules.ensureHudPositionLoaded()
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(MenuTab.MODS) }
    val shown = buildModules().filter { it.name.contains(query.trim(), ignoreCase = true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(12.dp))
                .background(MENU_BG)
                .border(2.dp, RUBY_RED, RoundedCornerShape(12.dp))
        ) {
            Sidebar(selected = tab, onSelect = { tab = it }, onClose = onDismiss)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Header(tab = tab, query = query, onQueryChange = { query = it })

                if (tab == MenuTab.MODS) {
                    ModsGrid(
                        modules = shown,
                        emptyText = "No mods match \"$query\".",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(text = "Coming soon.", color = MUTED, fontSize = 14.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CARD_BG)
                        .border(1.dp, RUBY_RED, RoundedCornerShape(8.dp))
                        .clickable {
                            FastClientModules.beginHudEdit()
                            onEditHud()
                        }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Edit HUD", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = ">", color = RUBY_RED, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun buildModules(): List<ModuleEntry> = listOf(
    ModuleEntry(
        name = "Keystrokes",
        description = "Shows your WASD and mouse keys on screen.",
        enabled = FastClientModules.keystrokesEnabled,
        onToggle = { FastClientModules.keystrokesEnabled = !FastClientModules.keystrokesEnabled }
    ),
    ModuleEntry(
        name = "CPS",
        description = "Shows your clicks per second.",
        enabled = FastClientModules.cpsEnabled,
        onToggle = { FastClientModules.cpsEnabled = !FastClientModules.cpsEnabled }
    ),
    ModuleEntry(
        name = "Ping",
        description = "Latency to the server you joined.",
        enabled = FastClientModules.pingEnabled,
        onToggle = { FastClientModules.pingEnabled = !FastClientModules.pingEnabled }
    ),
    ModuleEntry(
        name = "FPS Boost",
        description = "Uncapped FPS, no vsync, fast graphics at launch.",
        enabled = FastClientModules.fpsBoostEnabled,
        onToggle = { FastClientModules.setFpsBoost(!FastClientModules.fpsBoostEnabled) }
    ),
    ModuleEntry(
        name = "FPS Counter",
        description = "Shows your FPS in-game.",
        enabled = FastClientModules.fpsEnabled,
        onToggle = { FastClientModules.fpsEnabled = !FastClientModules.fpsEnabled }
    ),
    ModuleEntry(
        name = "Clock",
        description = "Shows the current time, HH:mm.",
        enabled = FastClientModules.clockEnabled,
        onToggle = {
            FastClientModules.clockEnabled = !FastClientModules.clockEnabled
            FastClientModules.setFlag("clock", FastClientModules.clockEnabled)
        }
    ),
    ModuleEntry(
        name = "Battery",
        description = "Shows your device battery level.",
        enabled = FastClientModules.batteryEnabled,
        onToggle = {
            FastClientModules.batteryEnabled = !FastClientModules.batteryEnabled
            FastClientModules.setFlag("battery", FastClientModules.batteryEnabled)
        }
    ),
    ModuleEntry(
        name = "Crosshair",
        description = "Shows a crosshair at the centre of the screen.",
        enabled = FastClientModules.crosshairEnabled,
        onToggle = {
            FastClientModules.crosshairEnabled = !FastClientModules.crosshairEnabled
            FastClientModules.setFlag("crosshair", FastClientModules.crosshairEnabled)
        }
    ),
    ModuleEntry(
        name = "Block Overlay",
        description = "Outlines the block you look at. Minecraft 1.20.1 only.",
        enabled = FastClientModules.blockOverlayEnabled,
        onToggle = {
            FastClientModules.blockOverlayEnabled = !FastClientModules.blockOverlayEnabled
            FastClientModules.setFlag("block_overlay", FastClientModules.blockOverlayEnabled)
        }
    ),
    ModuleEntry(
        name = "RAM",
        description = "Memory used by the game process.",
        enabled = FastClientModules.ramEnabled,
        onToggle = {
            FastClientModules.ramEnabled = !FastClientModules.ramEnabled
            FastClientModules.setFlag("ram", FastClientModules.ramEnabled)
        }
    ),
)

@Composable
private fun Sidebar(selected: MenuTab, onSelect: (MenuTab) -> Unit, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .width(190.dp)
            .fillMaxHeight()
            .background(SIDEBAR_BG)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(text = "RUBY", color = RUBY_RED, fontSize = 30.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
            Text(text = "CLIENT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
            Text(text = "v3.6.3", color = MUTED, fontSize = 12.sp)
        }

        MenuTab.values().forEach { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) RUBY_RED else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = item.label,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, RUBY_RED, RoundedCornerShape(8.dp))
                .clickable(onClick = onClose)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "X  Close", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Header(tab: MenuTab, query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (tab == MenuTab.MODS) {
                Row {
                    Text(text = "Mod ", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                    Text(text = "Menu", color = RUBY_RED, fontSize = 28.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                }
                Text(text = "Customize your game with powerful mods.", color = MUTED, fontSize = 13.sp)
            } else {
                Text(text = tab.label, color = RUBY_RED, fontSize = 28.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .width(240.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CARD_BG)
                .border(1.dp, RUBY_RED_DARK, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(text = "Search mods...", color = MUTED, fontSize = 14.sp)
                    }
                    inner()
                }
            )
        }
    }
}

@Composable
private fun ModsGrid(modules: List<ModuleEntry>, emptyText: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (modules.isEmpty()) {
            Text(text = emptyText, color = MUTED, fontSize = 13.sp)
        }
        modules.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { entry -> ModCard(entry = entry, modifier = Modifier.weight(1f)) }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ModCard(entry: ModuleEntry, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CARD_BG)
            .border(1.dp, if (entry.enabled) RUBY_RED else RUBY_RED_DARK, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (entry.enabled) RUBY_RED else Color(0x33FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = entry.name.take(1), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = entry.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = entry.description, color = MUTED, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Toggle(checked = entry.enabled, onClick = entry.onToggle)
    }
}

@Composable
private fun Toggle(checked: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) RUBY_RED else Color(0xFF3A3A3A))
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
