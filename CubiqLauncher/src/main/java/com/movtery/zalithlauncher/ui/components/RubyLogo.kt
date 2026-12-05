package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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

/**
 * Ruby Client wordmark: "RUBY" in red and "CLIENT" in white, in Orbitron Bold,
 * set over a red ruby gem with a red glow and glint.
 */
@Composable
fun RubyClientLogo(
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    textSize: TextUnit = 28.sp
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)

            // Red glow behind the gem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x80E0233C), Color.Transparent),
                    center = center,
                    radius = w * 0.6f
                ),
                radius = w * 0.6f,
                center = center
            )

            // Gem silhouette
            val gem = Path().apply {
                moveTo(w * 0.12f, h * 0.22f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w, h * 0.44f)
                lineTo(w * 0.5f, h * 0.92f)
                lineTo(0f, h * 0.44f)
                close()
            }
            drawPath(
                path = gem,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF6B7A), Color(0xFFE0233C), Color(0xFF8E0F22)),
                    startY = h * 0.22f,
                    endY = h * 0.92f
                ),
                alpha = 0.7f
            )

            // Facet lines
            val facet = Color(0x99FFD0D6)
            val facetWidth = 1.dp.toPx()
            drawLine(facet, Offset(w * 0.12f, h * 0.22f), Offset(w * 0.5f, h * 0.44f), facetWidth)
            drawLine(facet, Offset(w * 0.88f, h * 0.22f), Offset(w * 0.5f, h * 0.44f), facetWidth)
            drawLine(facet, Offset(0f, h * 0.44f), Offset(w, h * 0.44f), facetWidth)
            drawLine(facet, Offset(w * 0.5f, h * 0.44f), Offset(w * 0.5f, h * 0.92f), facetWidth)

            // Red glint across the top facet, plus a white sparkle
            val glintWidth = 2.dp.toPx()
            drawLine(
                Color(0xFFFF8A96),
                Offset(w * 0.18f, h * 0.30f),
                Offset(w * 0.36f, h * 0.25f),
                glintWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                Color.White.copy(alpha = 0.9f),
                Offset(w * 0.62f, h * 0.30f),
                Offset(w * 0.70f, h * 0.27f),
                glintWidth,
                cap = StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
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
}
