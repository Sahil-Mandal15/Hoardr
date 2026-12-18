package com.sahilarious.hoardr.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.sahilarious.hoardr.presentation.model.HoardrUiItem
import com.sahilarious.hoardr.presentation.model.ItemCategory
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark

private data class CategoryStyle(
    val label: String,
    val color: Color,
    val icon: ImageVector,
)

@Composable
private fun categoryStyle(category: ItemCategory): CategoryStyle {
    val colors = MaterialTheme.hoardrColors
    return when (category) {
        ItemCategory.ARTICLE -> CategoryStyle("Article", colors.secondary, Icons.AutoMirrored.Rounded.Article)
        ItemCategory.NOTE -> CategoryStyle("Note", colors.success, Icons.Rounded.Description)
        ItemCategory.IDEA -> CategoryStyle("Idea", colors.accent, Icons.Rounded.Lightbulb)
    }
}

@Composable
fun HoardrItemCard(
    item: HoardrUiItem,
    modifier: Modifier = Modifier,
    onItemClick: (() -> Unit)? = null,
    onMarkAsReadClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onPriorityClick: (() -> Unit)? = null,
    onChangeCategoryClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.hoardrColors
    val style = categoryStyle(item.category)
    var isMenuExpanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = shape)
            .clip(shape)
            .background(colors.surface)
            .border(width = 1.dp, color = colors.outlineVariant, shape = shape)
            .clickable(enabled = onItemClick != null) { onItemClick?.invoke() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                style.color.copy(alpha = 0.28f),
                                style.color.copy(alpha = 0.08f),
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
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
                                    .background(colors.surfaceVariant),
                            )
                        },
                        error = {
                            CategoryArtwork(style = style)
                        },
                    )
                } else {
                    CategoryArtwork(style = style)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryBadge(category = item.category)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.isPriority) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Priority",
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Box {
                            IconButton(
                                onClick = {
                                    onMoreClick?.invoke()
                                    isMenuExpanded = true
                                },
                                modifier = Modifier.size(26.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = "More options",
                                    tint = colors.textTertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            DropdownMenu(
                                expanded = isMenuExpanded,
                                onDismissRequest = { isMenuExpanded = false },
                                modifier = Modifier.background(colors.surface),
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (item.isPriority) "Remove priority" else "Mark priority",
                                            fontFamily = Quicksand,
                                            fontSize = 14.sp,
                                            color = colors.textPrimary,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (item.isPriority) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = null,
                                            tint = if (item.isPriority) colors.accent else colors.textSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        isMenuExpanded = false
                                        onPriorityClick?.invoke()
                                    },
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Change category",
                                            fontFamily = Quicksand,
                                            fontSize = 14.sp,
                                            color = colors.textPrimary,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Category,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        isMenuExpanded = false
                                        onChangeCategoryClick?.invoke()
                                    },
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Mark as read",
                                            fontFamily = Quicksand,
                                            fontSize = 14.sp,
                                            color = colors.textPrimary,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        isMenuExpanded = false
                                        onMarkAsReadClick?.invoke()
                                    },
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Delete",
                                            fontFamily = Quicksand,
                                            fontSize = 14.sp,
                                            color = colors.error,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = null,
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    onClick = {
                                        isMenuExpanded = false
                                        onDeleteClick?.invoke()
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.title,
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp,
                )

                if (!item.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = item.description,
                        fontFamily = Quicksand,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 16.sp,
                    )
                }

                Spacer(modifier = Modifier.height(9.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.color,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${item.sourceOrFolder}  ·  ${item.timeAgo}",
                        fontFamily = Quicksand,
                        fontSize = 11.5.sp,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryArtwork(style: CategoryStyle) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        style.color.copy(alpha = 0.3f),
                        style.color.copy(alpha = 0.1f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.color,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
fun CategoryBadge(
    category: ItemCategory,
    modifier: Modifier = Modifier,
) {
    val style = categoryStyle(category)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(style.color.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.color,
            modifier = Modifier.size(11.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = style.label,
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = style.color,
        )
    }
}
