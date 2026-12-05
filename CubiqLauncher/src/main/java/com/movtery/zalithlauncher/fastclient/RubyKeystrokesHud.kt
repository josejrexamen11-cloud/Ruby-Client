package com.movtery.zalithlauncher.fastclient

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RubyHudAccent = Color(0xFFE32645)
private val RubyHudIdle = Color(0xD9101014)
private val RubyHudActive = Color(0xFFE32645)
private val RubyHudBorder = Color(0xFF5A2632)

/**
 * Ruby Client keystrokes HUD.
 *
 * Layout:
 *       W
 *     A S D
 *    LMB RMB
 *
 * SPACE is intentionally not part of this HUD.
 */
@Composable
internal fun RubyKeystrokesHud() {
    val keySize = 38.dp
    val gap = 4.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Spacer(Modifier.size(keySize))
            RubyKeyCap("W", 87, keySize)
            Spacer(Modifier.size(keySize))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            RubyKeyCap("A", 65, keySize)
            RubyKeyCap("S", 83, keySize)
            RubyKeyCap("D", 68, keySize)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            RubyMouseCap("LMB", 0, 61.dp)
            RubyMouseCap("RMB", 1, 61.dp)
        }
    }
}

@Composable
private fun RubyKeyCap(label: String, keyCode: Int, size: Dp) {
    RubyKeySurface(
        label = label,
        active = FastClientModules.isHeld(keyCode),
        width = size
    )
}

@Composable
private fun RubyMouseCap(label: String, button: Int, width: Dp) {
    RubyKeySurface(
        label = label,
        active = FastClientModules.isHeld(FastClientModules.mouseCode(button)),
        width = width
    )
}

@Composable
private fun RubyKeySurface(label: String, active: Boolean, width: Dp) {
    val fill by animateColorAsState(
        targetValue = if (active) RubyHudActive else RubyHudIdle,
        animationSpec = spring(stiffness = 700f),
        label = "ruby-key-fill"
    )
    val border by animateColorAsState(
        targetValue = if (active) Color(0xFFFF8295) else RubyHudBorder,
        animationSpec = spring(stiffness = 700f),
        label = "ruby-key-border"
    )
    val elevation by animateDpAsState(
        targetValue = if (active) 2.dp else 0.dp,
        animationSpec = spring(stiffness = 700f),
        label = "ruby-key-depth"
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(fill)
            .border(1.dp, border, RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = if (label.length > 1) 11.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
