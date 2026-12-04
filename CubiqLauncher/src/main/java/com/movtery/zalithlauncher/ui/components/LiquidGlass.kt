package com.movtery.zalithlauncher.ui.components

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.context.GlobalContext

/** Whether the liquid glass look is on. Saved per device; on by default. */
object LiquidGlassSettings {
    private const val PREFS = "fastclient_ui"
    private const val KEY = "liquid_glass"

    var enabled by mutableStateOf(read())
        private set

    private fun read(): Boolean = try {
        GlobalContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, true)
    } catch (_: Exception) {
        true
    }

    fun set(value: Boolean) {
        enabled = value
        try {
            GlobalContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY, value).apply()
        } catch (_: Exception) {
            // Keep the choice for this session only.
        }
    }
}

/** Tint used for glass cards and panels (dark ruby, translucent). */
val LiquidGlassCardTint = Color(0x8C1A0508)

/**
 * Liquid glass surface: a translucent tint that fades toward the bottom,
 * a soft sheen across the top, and a bright rim that catches light.
 * With the look turned off it is a flat tint.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color(0x33FFFFFF)
): Modifier {
    if (!LiquidGlassSettings.enabled) {
        return this.clip(shape).background(tint)
    }
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(tint, tint.copy(alpha = tint.alpha * 0.6f))
            )
        )
        .drawBehind {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.45f
                )
            )
        }
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(Color(0x99FFFFFF), Color(0x14FFFFFF), Color(0x44FFFFFF))
            ),
            shape = shape
        )
}

/** Glass pill with a text label. */
@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color(0x66300812),
    fontSize: TextUnit = 12.sp
) {
    Box(
        modifier = modifier
            .liquidGlass(RoundedCornerShape(percent = 50), tint = tint)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}

/** Round glass button holding one icon. */
@Composable
fun LiquidGlassIconButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color(0x66300812)
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .liquidGlass(RoundedCornerShape(percent = 50), tint = tint)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

/** "Liquid Glass" on/off pill with a red switch. */
@Composable
fun LiquidGlassSwitchPill(modifier: Modifier = Modifier) {
    val on = LiquidGlassSettings.enabled
    Row(
        modifier = modifier
            .liquidGlass(RoundedCornerShape(percent = 50), tint = Color(0x66300812))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Liquid Glass", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (on) Color(0xFFE0233C) else Color(0xFF4A4A4A))
                .clickable { LiquidGlassSettings.set(!on) }
                .padding(3.dp),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}
