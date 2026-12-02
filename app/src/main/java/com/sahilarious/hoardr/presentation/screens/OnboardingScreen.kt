package com.sahilarious.hoardr.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahilarious.hoardr.presentation.ui.components.GradientPillButton
import com.sahilarious.hoardr.presentation.ui.components.HoardrBackground
import com.sahilarious.hoardr.presentation.ui.components.HoardrCardStack
import com.sahilarious.hoardr.presentation.ui.components.HoardrLogo
import com.sahilarious.hoardr.presentation.ui.components.InfoPill
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.HoardrTheme
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors

@Composable
fun HoardrWelcomeScreen(
    onGetStartedClick: () -> Unit = {},
) {
    val colors = MaterialTheme.hoardrColors
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val entranceScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.9f,
        animationSpec = tween(durationMillis = 700),
        label = "entranceScale",
    )
    val entranceAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "entranceAlpha",
    )

    HoardrBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(36.dp))

                HoardrLogo()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    HoardrCardStack(
                        modifier = Modifier.graphicsLayer {
                            scaleX = entranceScale
                            scaleY = entranceScale
                            alpha = entranceAlpha
                        },
                    )
                }

                Text(
                    text = "Save less. Read more.",
                    fontFamily = Caveat,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = (-0.6).sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = "One calm home for every link, note and idea you want to come back to.",
                    fontFamily = Quicksand,
                    fontSize = 14.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 21.sp,
                )

                Spacer(modifier = Modifier.height(24.dp))

                GradientPillButton(
                    text = "Get Started",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    height = 58.dp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onGetStartedClick,
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnboardingScreenPreview() {
    HoardrTheme {
        HoardrWelcomeScreen()
    }
}
