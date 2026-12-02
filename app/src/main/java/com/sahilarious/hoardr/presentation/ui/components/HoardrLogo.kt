package com.sahilarious.hoardr.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark

@Composable
fun HoardrLogo(
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandMark(size = 68.dp)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Hoardr",
            fontFamily = Caveat,
            fontSize = 58.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            letterSpacing = (-1.6).sp,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Box(
            modifier = Modifier
                .width(62.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.primary),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "S A V E   L E S S   ·   R E A D   M O R E",
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            color = colors.textTertiary,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun HoardrHeaderLogo(
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(size = 38.dp)

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = "Hoardr",
                fontFamily = Caveat,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = (-0.6).sp,
            )
            Text(
                text = "READ IT LATER",
                fontFamily = Quicksand,
                fontWeight = FontWeight.SemiBold,
                fontSize = 7.5.sp,
                color = colors.textTertiary,
                letterSpacing = 1.6.sp,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HoardrLogoPreview() {
    HoardrLogo()
}
