package com.sahilarious.hoardr.presentation.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahilarious.hoardr.R
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark

@Composable
fun HoardrBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.hoardrColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        content()
    }
}

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(size * 0.34f)

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = shape)
            .clip(shape)
            .background(colors.primary),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_hoardr_mark),
            contentDescription = null,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
fun ScreenHeader(
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HoardrHeaderLogo()
        Spacer(modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun InfoPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = MaterialTheme.hoardrColors.primary,
    container: Color = tint.copy(alpha = 0.12f),
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = tint,
        )
    }
}

private data class CategoryFilter(
    val label: String,
    val icon: ImageVector,
)

private val categoryFilters = listOf(
    CategoryFilter("All", Icons.Rounded.GridView),
    CategoryFilter("Articles", Icons.AutoMirrored.Rounded.Article),
    CategoryFilter("Notes", Icons.Rounded.Description),
    CategoryFilter("Ideas", Icons.Rounded.Lightbulb),
)

@Composable
fun CategoryFilterRow(
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(50)

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categoryFilters) { filter ->
            val isSelected = filter.label == selected
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colors.onPrimary else colors.textSecondary,
                label = "filterContent",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) Color.Transparent else colors.outlineVariant,
                label = "filterBorder",
            )

            Row(
                modifier = Modifier
                    .then(
                        if (isSelected) {
                            Modifier.shadow(elevation = 4.dp, shape = shape)
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(if (isSelected) colors.primary else colors.surface)
                    .border(1.dp, borderColor, shape)
                    .clickable { onSelected(filter.label) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = filter.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = filter.label,
                    fontFamily = Quicksand,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = contentColor,
                )
            }
        }
    }
}

@Composable
fun GradientPillButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(50)
    val contentColor = if (enabled) colors.onPrimary else colors.textTertiary

    Row(
        modifier = modifier
            .height(height)
            .then(
                if (enabled) {
                    Modifier.shadow(elevation = 6.dp, shape = shape)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(if (enabled) colors.primary else colors.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = contentColor,
        )
    }
}

@Composable
fun CircleActionButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    iconSize: Dp = 24.dp,
    containerColor: Color = MaterialTheme.hoardrColors.surface,
    contentColor: Color = MaterialTheme.hoardrColors.textPrimary,
    borderColor: Color = MaterialTheme.hoardrColors.outlineVariant,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun GradientIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    startColor: Color = MaterialTheme.hoardrColors.primary,
    endColor: Color = MaterialTheme.hoardrColors.accent,
    contentColor: Color = MaterialTheme.hoardrColors.onPrimary,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(startColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.hoardrColors

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.primary),
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = title,
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Bookmarks,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.hoardrColors

    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(colors.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(34.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontFamily = Caveat,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = message,
            fontFamily = Quicksand,
            fontSize = 14.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
        )

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(22.dp))
            GradientPillButton(
                text = actionLabel,
                icon = Icons.Rounded.Add,
                onClick = onAction,
            )
        }
    }
}
