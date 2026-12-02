package com.sahilarious.hoardr.presentation.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sahilarious.hoardr.R
import com.sahilarious.hoardr.presentation.ui.theme.HoardrTheme
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark

@Composable
fun HoardrCardStack(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val imageRes = if (isDark) {
        R.drawable.card_stack_dark_mode
    } else {
        R.drawable.card_stack_light_mode
    }

    val floatTransition = rememberInfiniteTransition(label = "cardStackFloat")
    val floatOffset by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cardStackOffset",
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Card Stack Illustration",
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = floatOffset.dp.toPx()
                },
            contentScale = ContentScale.FillWidth,
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HoardrCardStackPreview(modifier: Modifier = Modifier) {
    HoardrTheme {
        HoardrCardStack(modifier)
    }
}
