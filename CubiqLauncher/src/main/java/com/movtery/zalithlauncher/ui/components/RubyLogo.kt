package com.movtery.zalithlauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R

/** Ruby Client graphic logo used on the landscape Play screen. */
@Composable
fun RubyClientLogo(
    modifier: Modifier = Modifier,
    height: Dp = 88.dp,
    textSize: TextUnit = 28.sp
) {
    Image(
        painter = painterResource(R.drawable.ruby_logo),
        contentDescription = "Ruby Client",
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentScale = ContentScale.Fit
    )
}
