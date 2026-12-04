package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R

/** Orbitron Bold, used for the Ruby Client name. */
val RubyDisplayFont = FontFamily(
    Font(
        resId = R.font.orbitron,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

/** Ruby Client wordmark: "RUBY" in red and "CLIENT" in white, in Orbitron Bold. */
@Composable
fun RubyClientLogo(
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    textSize: TextUnit = 28.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RUBY",
            color = Color(0xFFE0233C),
            fontSize = textSize,
            fontFamily = RubyDisplayFont
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "CLIENT",
            color = Color(0xFFF2F2F2),
            fontSize = textSize,
            fontFamily = RubyDisplayFont
        )
    }
}
