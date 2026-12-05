package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R

/** Orbitron, heavy weight, used for the Ruby Client name. */
val RubyDisplayFont = FontFamily(
    Font(
        resId = R.font.orbitron,
        weight = FontWeight.Black,
        variationSettings = FontVariation.Settings(FontVariation.weight(900))
    )
)

/**
 * Ruby Client wordmark: "RUBY" in red and "CLIENT" in white, in heavy Orbitron,
 * with a red glint: a bright top edge fading to red, and a red glow.
 */
@Composable
fun RubyClientLogo(
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    textSize: TextUnit = 28.sp
) {
    val glow = Shadow(color = Color(0xCCE0233C), blurRadius = 18f)
    val rubyStyle = TextStyle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFF8A96), Color(0xFFE0233C), Color(0xFF8E0F22))
        ),
        shadow = glow
    )
    val clientStyle = TextStyle(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, Color(0xFFFF6B7A), Color(0xFFE0233C))
        ),
        shadow = glow
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RUBY",
            style = rubyStyle,
            fontSize = textSize,
            fontFamily = RubyDisplayFont
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "CLIENT",
            style = clientStyle,
            fontSize = textSize,
            fontFamily = RubyDisplayFont
        )
    }
}
