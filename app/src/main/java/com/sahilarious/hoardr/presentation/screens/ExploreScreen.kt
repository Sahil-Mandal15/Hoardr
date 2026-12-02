package com.sahilarious.hoardr.presentation.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import com.sahilarious.hoardr.presentation.model.HoardrUiItem
import com.sahilarious.hoardr.presentation.model.ItemCategory
import com.sahilarious.hoardr.presentation.ui.components.CategoryBadge
import com.sahilarious.hoardr.presentation.ui.components.CircleActionButton
import com.sahilarious.hoardr.presentation.ui.components.EmptyState
import com.sahilarious.hoardr.presentation.ui.components.GradientPillButton
import com.sahilarious.hoardr.presentation.ui.components.InfoPill
import com.sahilarious.hoardr.presentation.ui.components.ScreenHeader
import com.sahilarious.hoardr.presentation.ui.components.openHoardLink
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark
import com.sahilarious.hoardr.presentation.viewmodel.ExploreViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colors = MaterialTheme.hoardrColors

    val articles = uiState.articles

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        ScreenHeader(
            trailing = {
                InfoPill(
                    text = "${articles.size} left",
                    icon = Icons.Rounded.AutoAwesome,
                )
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Swipe to Read",
            fontFamily = Caveat,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = colors.textPrimary,
            letterSpacing = (-0.7).sp,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "Right keeps it  ·  left clears it",
            fontFamily = Quicksand,
            fontSize = 13.sp,
            color = colors.textSecondary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (articles.isEmpty()) {
                EmptyState(
                    title = "All caught up!",
                    message = "No unread articles left in your hoard. Go save something new.",
                    icon = Icons.Rounded.AutoAwesome,
                )
            } else {
                val visibleArticles = articles.take(3).reversed()
                visibleArticles.forEachIndexed { index, item ->
                    key(item.id) {
                        val isTopCard = index == visibleArticles.lastIndex
                        val depth = visibleArticles.lastIndex - index

                        SwipeableArticleCard(
                            item = item,
                            isTopCard = isTopCard,
                            depth = depth,
                            onSwipeLeft = {
                                viewModel.deleteArticle(item)
                            },
                            onSwipeRight = {
                                viewModel.dismissArticle(item)
                            },
                            onCardClick = {
                                openHoardLink(context, item)
                            },
                        )
                    }
                }
            }
        }

        if (articles.isNotEmpty()) {
            val topItem = articles.first()

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradientPillButton(
                    text = "Mark as Read",
                    icon = Icons.Rounded.Done,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        viewModel.markAsRead(topItem)
                    },
                )

                CircleActionButton(
                    icon = if (topItem.isPriority) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Priority",
                    size = 54.dp,
                    containerColor = if (topItem.isPriority) {
                        colors.accent.copy(alpha = 0.16f)
                    } else {
                        colors.surface
                    },
                    contentColor = if (topItem.isPriority) colors.accent else colors.textSecondary,
                    borderColor = if (topItem.isPriority) {
                        colors.accent.copy(alpha = 0.45f)
                    } else {
                        colors.outlineVariant
                    },
                    onClick = {
                        viewModel.togglePriority(topItem)
                    },
                )
            }
        }
    }
}

@Composable
fun SwipeableArticleCard(
    item: HoardrUiItem,
    isTopCard: Boolean,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onCardClick: () -> Unit,
    depth: Int = 0,
) {
    val colors = MaterialTheme.hoardrColors
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val swipeThreshold = 140f
    val shape = RoundedCornerShape(30.dp)

    val depthScale = 1f - depth * 0.045f
    val depthOffset = (depth * 16).dp

    val categoryColor = when (item.category) {
        ItemCategory.ARTICLE -> colors.secondary
        ItemCategory.NOTE -> colors.success
        ItemCategory.IDEA -> colors.accent
    }
    val categoryIcon: ImageVector = when (item.category) {
        ItemCategory.ARTICLE -> Icons.AutoMirrored.Rounded.Article
        ItemCategory.NOTE -> Icons.Rounded.Description
        ItemCategory.IDEA -> Icons.Rounded.Lightbulb
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 2.dp)
            .graphicsLayer {
                translationX = offsetX.value
                translationY = depthOffset.toPx() + offsetY.value
                rotationZ = rotation.value
                scaleX = depthScale
                scaleY = depthScale
            }
            .shadow(
                elevation = if (isTopCard) 10.dp else 6.dp,
                shape = shape,
            )
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .then(
                if (isTopCard) {
                    Modifier.pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (offsetX.value > swipeThreshold) {
                                        offsetX.animateTo(
                                            targetValue = 1000f,
                                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 250f),
                                        )
                                        onSwipeRight()
                                    } else if (offsetX.value < -swipeThreshold) {
                                        offsetX.animateTo(
                                            targetValue = -1000f,
                                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 250f),
                                        )
                                        onSwipeLeft()
                                    } else {
                                        launch {
                                            offsetX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                                            )
                                        }
                                        launch {
                                            offsetY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                                            )
                                        }
                                        launch {
                                            rotation.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                                            )
                                        }
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                coroutineScope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo(offsetY.value + dragAmount.y)
                                    rotation.snapTo((offsetX.value / 16).coerceIn(-25f, 25f))
                                }
                            },
                        )
                    }
                } else {
                    Modifier
                },
            )
            .clickable(enabled = isTopCard, onClick = onCardClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!item.imageUrl.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            categoryColor.copy(alpha = 0.3f),
                                            colors.surfaceVariant,
                                        ),
                                    ),
                                ),
                        )
                    },
                    error = {
                        ExploreArtwork(color = categoryColor, icon = categoryIcon)
                    },
                )
            } else {
                ExploreArtwork(color = categoryColor, icon = categoryIcon)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.4f to Color.Transparent,
                            0.64f to colors.surface.copy(alpha = 0.92f),
                            1f to colors.surface,
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface.copy(alpha = 0.88f))
                        .padding(3.dp),
                ) {
                    CategoryBadge(category = item.category)
                }

                if (item.isPriority) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surface.copy(alpha = 0.86f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Priority",
                            tint = colors.accent,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(22.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = item.sourceOrFolder,
                        fontFamily = Quicksand,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = item.timeAgo,
                        fontFamily = Quicksand,
                        fontSize = 12.sp,
                        color = colors.textTertiary,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = item.title,
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 29.sp,
                )

                if (!item.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.description,
                        fontFamily = Quicksand,
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                InfoPill(
                    text = item.category.name.lowercase().replaceFirstChar { it.uppercase() },
                    icon = categoryIcon,
                    tint = categoryColor,
                )
            }

            val keepAlpha = (offsetX.value / swipeThreshold).coerceIn(0f, 1f)
            val dropAlpha = (-offsetX.value / swipeThreshold).coerceIn(0f, 1f)

            if (abs(offsetX.value) > 20f) {
                SwipeStamp(
                    text = "KEEP",
                    color = colors.success,
                    alpha = keepAlpha,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 26.dp, top = 82.dp)
                        .graphicsLayer { rotationZ = -12f },
                )

                SwipeStamp(
                    text = "CLEAR",
                    color = colors.error,
                    alpha = dropAlpha,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 26.dp, top = 82.dp)
                        .graphicsLayer { rotationZ = 12f },
                )
            }
        }
    }
}

@Composable
private fun ExploreArtwork(color: Color, icon: ImageVector) {
    val colors = MaterialTheme.hoardrColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        color.copy(alpha = 0.34f),
                        color.copy(alpha = 0.12f),
                        colors.surfaceVariant,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color.copy(alpha = 0.45f),
            modifier = Modifier.size(92.dp),
        )
    }
}

@Composable
private fun SwipeStamp(
    text: String,
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .alpha(alpha)
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(2.dp, color, shape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            fontFamily = Quicksand,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = color,
            letterSpacing = 2.sp,
        )
    }
}
