package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Ruby Client wordmark used on the landscape Play screen. */
@Composable
fun RubyClientLogo(
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    textSize: TextUnit = 28.sp
) {
    val logoShadow = Shadow(
        color = Color(0xFF080808),
        offset = androidx.compose.ui.geometry.Offset(4f, 5f),
        blurRadius = 3f
    )
    Row(modifier = modifier) {
        Text(
            text = "RUBY",
            color = Color(0xFFE0233C),
            fontSize = textSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = (-1.5).sp,
            style = TextStyle(shadow = logoShadow)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "CLIENT",
            color = Color(0xFFF2F2F2),
            fontSize = textSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = (-1.5).sp,
            style = TextStyle(shadow = logoShadow)
        )
    }
}
