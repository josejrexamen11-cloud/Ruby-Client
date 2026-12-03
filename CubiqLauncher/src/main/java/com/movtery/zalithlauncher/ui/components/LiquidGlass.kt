package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Liquid glass surface: a translucent tint that fades toward the bottom,
 * a soft sheen across the top, and a bright rim that catches light.
 */
fun Modifier.liquidGlass(
    shape: Shape,
    tint: Color = Color(0x33FFFFFF)
): Modifier = this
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
