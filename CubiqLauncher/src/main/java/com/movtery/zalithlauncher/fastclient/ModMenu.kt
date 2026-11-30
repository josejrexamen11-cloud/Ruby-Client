package com.movtery.zalithlauncher.fastclient

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.ui.components.DefaultSwitch

@Composable
fun ModMenuDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mod Menu") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleRow(
                    name = "Keystrokes",
                    checked = FastClientModules.keystrokesEnabled,
                    onCheckedChange = { FastClientModules.keystrokesEnabled = it }
                )
                ModuleRow(
                    name = "CPS",
                    checked = FastClientModules.cpsEnabled,
                    onCheckedChange = { FastClientModules.cpsEnabled = it }
                )
                ModuleRow(
                    name = "Ping",
                    checked = FastClientModules.pingEnabled,
                    onCheckedChange = { FastClientModules.pingEnabled = it }
                )
                ModuleRow(
                    name = "FPS",
                    checked = FastClientModules.fpsEnabled,
                    onCheckedChange = { FastClientModules.fpsEnabled = it }
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun ModuleRow(name: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, modifier = Modifier.padding(end = 8.dp))
        DefaultSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
