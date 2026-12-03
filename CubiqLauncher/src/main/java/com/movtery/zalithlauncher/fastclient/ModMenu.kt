package com.movtery.zalithlauncher.fastclient

// Layout follows the Ruby Client mod menu mockup: header with logo, red-accented sidebar,
// three-column module cards with an OPTIONS row and an ENABLED/DISABLED bar, and Edit HUD Layout.

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.movtery.zalithlauncher.ui.components.liquidGlass
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val RUBY_RED = Color(0xFFE0233C)
private val RUBY_RED_DARK = Color(0xFF8E0F22)
private val MENU_BG = Color(0xFF0B0B0B)
private val SIDEBAR_BG = Color(0xFF0F0F0F)
private val CARD_BG = Color(0xFF161616)
private val CARD_BORDER = Color(0x22FFFFFF)
private val GREY = Color(0xFF4A4A4A)
private val MUTED = Color(0xAAFFFFFF)

private enum class ModCategory { VISUALS, COMBAT, MISC }

private data class ModuleEntry(
    val name: String,
    val category: ModCategory,
    /** HUD module id when the module can be positioned in the HUD editor, otherwise null. */
    val hudId: String?,
    val enabled: Boolean,
    val onToggle: () -> Unit
)

private enum class MenuTab(val label: String, val category: ModCategory?) {
    MODS("Mods", null),
    SETTINGS("Settings", null),
    VISUALS("Visuals", ModCategory.VISUALS),
    COMBAT("Combat", ModCategory.COMBAT),
    MISC("Misc", ModCategory.MISC)
}

/** Ruby Client mod menu: header, sidebar, search, three-column module cards, Edit HUD Layout. */
@Composable
fun ModMenuDialog(onDismiss: () -> Unit, onEditHud: () -> Unit = {}) {
    FastClientModules.ensureHudPositionLoaded()
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(MenuTab.MODS) }
    val all = buildModules()
    val inTab = when (tab) {
        MenuTab.MODS -> all
        MenuTab.SETTINGS -> emptyList()
        else -> all.filter { it.category == tab.category }
    }
    val shown = inTab.filter { it.name.contains(query.trim(), ignoreCase = true) }
    val openHudEditor = {
        FastClientModules.beginHudEdit()
        onEditHud()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(16.dp))
                .liquidGlass(RoundedCornerShape(16.dp), tint = Color(0xD90B0B0B))
                .border(2.dp, RUBY_RED, RoundedCornerShape(16.dp))
        ) {
            Header(onClose = onDismiss)

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Sidebar(
                    selected = tab,
                    onSelect = { tab = it },
                    onEditHud = openHudEditor
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = tab.label, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        SearchBox(query = query, onQueryChange = { query = it })
                    }

                    if (tab == MenuTab.SETTINGS) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Settings are coming soon.", color = MUTED, fontSize = 14.sp)
                        }
                    } else {
                        ModsGrid(
                            modules = shown,
                            emptyText = if (query.isBlank()) "No mods here yet." else "No mods match \"$query\".",
                            onOptions = openHudEditor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun buildModules(): List<ModuleEntry> = listOf(
    ModuleEntry(
        name = "Keystrokes",
        category = ModCategory.VISUALS,
        hudId = "keystrokes",
        enabled = FastClientModules.keystrokesEnabled,
        onToggle = { FastClientModules.keystrokesEnabled = !FastClientModules.keystrokesEnabled }
    ),
    ModuleEntry(
        name = "Crosshair",
        category = ModCategory.VISUALS,
        hudId = null,
        enabled = FastClientModules.crosshairEnabled,
        onToggle = {
            FastClientModules.crosshairEnabled = !FastClientModules.crosshairEnabled
            FastClientModules.setFlag("crosshair", FastClientModules.crosshairEnabled)
        }
    ),
    ModuleEntry(
        name = "Block Overlay",
        category = ModCategory.VISUALS,
        hudId = null,
        enabled = FastClientModules.blockOverlayEnabled,
        onToggle = {
            FastClientModules.blockOverlayEnabled = !FastClientModules.blockOverlayEnabled
            FastClientModules.setFlag("block_overlay", FastClientModules.blockOverlayEnabled)
        }
    ),
    ModuleEntry(
        name = "FPS Counter",
        category = ModCategory.VISUALS,
        hudId = "fps",
        enabled = FastClientModules.fpsEnabled,
        onToggle = { FastClientModules.fpsEnabled = !FastClientModules.fpsEnabled }
    ),
    ModuleEntry(
        name = "CPS",
        category = ModCategory.COMBAT,
        hudId = "cps",
        enabled = FastClientModules.cpsEnabled,
        onToggle = { FastClientModules.cpsEnabled = !FastClientModules.cpsEnabled }
    ),
    ModuleEntry(
        name = "Ping",
        category = ModCategory.MISC,
        hudId = "ping",
        enabled = FastClientModules.pingEnabled,
        onToggle = { FastClientModules.pingEnabled = !FastClientModules.pingEnabled }
    ),
    ModuleEntry(
        name = "FPS Boost",
        category = ModCategory.MISC,
        hudId = null,
        enabled = FastClientModules.fpsBoostEnabled,
        onToggle = { FastClientModules.setFpsBoost(!FastClientModules.fpsBoostEnabled) }
    ),
    ModuleEntry(
        name = "Clock",
        category = ModCategory.MISC,
        hudId = "clock",
        enabled = FastClientModules.clockEnabled,
        onToggle = {
            FastClientModules.clockEnabled = !FastClientModules.clockEnabled
            FastClientModules.setFlag("clock", FastClientModules.clockEnabled)
        }
    ),
    ModuleEntry(
        name = "Battery",
        category = ModCategory.MISC,
        hudId = "battery",
        enabled = FastClientModules.batteryEnabled,
        onToggle = {
            FastClientModules.batteryEnabled = !FastClientModules.batteryEnabled
            FastClientModules.setFlag("battery", FastClientModules.batteryEnabled)
        }
    ),
    ModuleEntry(
        name = "RAM",
        category = ModCategory.MISC,
        hudId = "ram",
        enabled = FastClientModules.ramEnabled,
        onToggle = {
            FastClientModules.ramEnabled = !FastClientModules.ramEnabled
            FastClientModules.setFlag("ram", FastClientModules.ramEnabled)
        }
    ),
)

@Composable
private fun Header(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(SIDEBAR_BG)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = 45f }
                .background(RUBY_RED)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = "RUBY", color = RUBY_RED, fontSize = 20.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "CLIENT", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, RUBY_RED_DARK, RoundedCornerShape(8.dp))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "X", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Sidebar(selected: MenuTab, onSelect: (MenuTab) -> Unit, onEditHud: () -> Unit) {
    Column(
        modifier = Modifier
            .width(190.dp)
            .fillMaxHeight()
            .liquidGlass(RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp), tint = Color(0x990F0F0F))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MenuTab.values().forEach { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) RUBY_RED else Color(0x14FFFFFF))
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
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
                .clip(RoundedCornerShape(10.dp))
                .background(RUBY_RED)
                .clickable(onClick = onEditHud)
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Edit HUD Layout", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    Box(
        modifier = Modifier
            .width(200.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(CARD_BG)
            .border(1.dp, RUBY_RED_DARK, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(text = "Search mods...", color = MUTED, fontSize = 13.sp)
                }
                inner()
            }
        )
    }
}

@Composable
private fun ModsGrid(
    modules: List<ModuleEntry>,
    emptyText: String,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (modules.isEmpty()) {
            Text(text = emptyText, color = MUTED, fontSize = 13.sp)
        }
        modules.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { entry ->
                    ModCard(entry = entry, onOptions = onOptions, modifier = Modifier.weight(1f))
                }
                repeat(3 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ModCard(entry: ModuleEntry, onOptions: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(170.dp)
            .clip(RoundedCornerShape(12.dp))
            .liquidGlass(RoundedCornerShape(12.dp), tint = Color(0x99161616))
            .border(1.dp, if (entry.enabled) RUBY_RED_DARK else CARD_BORDER, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (entry.enabled) RUBY_RED else Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = entry.name.take(1), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.name,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        if (entry.hudId != null) {
            ActionBar(text = "OPTIONS", background = Color(0x22FFFFFF), onClick = onOptions)
        }
        ActionBar(
            text = if (entry.enabled) "ENABLED" else "DISABLED",
            background = if (entry.enabled) RUBY_RED else GREY,
            onClick = entry.onToggle
        )
    }
}

@Composable
private fun ActionBar(text: String, background: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
