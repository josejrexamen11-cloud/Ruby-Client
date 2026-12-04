package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R

/** Ruby Client logo: the Ruby gem image, then "RUBY" in red and "CLIENT" in white. */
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
        Image(
            painter = painterResource(R.drawable.ruby_logo),
            contentDescription = "Ruby Client",
            modifier = Modifier
                .size(height)
                .clip(RoundedCornerShape(height * 0.2f)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "RUBY",
            color = Color(0xFFE0233C),
            fontSize = textSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "CLIENT",
            color = Color(0xFFF2F2F2),
            fontSize = textSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic
        )
    }
}
