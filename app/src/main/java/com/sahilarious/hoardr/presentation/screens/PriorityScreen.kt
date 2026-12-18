package com.sahilarious.hoardr.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahilarious.hoardr.presentation.model.HoardrUiItem
import com.sahilarious.hoardr.presentation.ui.components.CategoryFilterRow
import com.sahilarious.hoardr.presentation.ui.components.ChangeCategoryBottomSheet
import com.sahilarious.hoardr.presentation.ui.components.EmptyState
import com.sahilarious.hoardr.presentation.ui.components.GradientIconTile
import com.sahilarious.hoardr.presentation.ui.components.HoardrItemCard
import com.sahilarious.hoardr.presentation.ui.components.InfoPill
import com.sahilarious.hoardr.presentation.ui.components.ScreenHeader
import com.sahilarious.hoardr.presentation.ui.components.openHoardLink
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.viewmodel.PriorityUiState
import com.sahilarious.hoardr.presentation.viewmodel.PriorityViewModel

@Composable
fun PriorityScreen(
    modifier: Modifier = Modifier,
    viewModel: PriorityViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    PriorityScreenContent(
        uiState = uiState,
        onCategorySelected = viewModel::onCategorySelected,
        onDeleteItem = viewModel::deleteItem,
        onMarkAsRead = viewModel::markAsRead,
        onPriorityClick = viewModel::togglePriority,
        onChangeCategory = viewModel::updateCategory,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityScreenContent(
    uiState: PriorityUiState,
    onCategorySelected: (String) -> Unit,
    onDeleteItem: (HoardrUiItem) -> Unit,
    onMarkAsRead: (HoardrUiItem) -> Unit,
    onPriorityClick: (HoardrUiItem) -> Unit,
    onChangeCategory: (HoardrUiItem, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.hoardrColors
    var categoryChangeItem by remember { mutableStateOf<HoardrUiItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        ScreenHeader(
            trailing = {
                InfoPill(
                    text = "${uiState.items.size} starred",
                    icon = Icons.Rounded.Star,
                )
            },
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            GradientIconTile(
                icon = Icons.Rounded.Star,
                size = 50.dp,
            )

            Spacer(modifier = Modifier.width(13.dp))

            Column {
                Text(
                    text = "Priority Hoards",
                    fontFamily = Caveat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = colors.textPrimary,
                    letterSpacing = (-0.6).sp,
                )
                Text(
                    text = "The ones you can't lose.",
                    fontFamily = Quicksand,
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        CategoryFilterRow(
            selected = uiState.selectedCategory,
            onSelected = onCategorySelected,
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = "No stars yet",
                    message = "Star an article, note or idea and it will live here.",
                    icon = Icons.Rounded.Star,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(13.dp),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                items(uiState.items, key = { it.id }) { item ->
                    HoardrItemCard(
                        item = item,
                        onItemClick = { openHoardLink(context, item) },
                        onMarkAsReadClick = { onMarkAsRead(item) },
                        onDeleteClick = { onDeleteItem(item) },
                        onPriorityClick = { onPriorityClick(item) },
                        onChangeCategoryClick = { categoryChangeItem = item },
                    )
                }
            }
        }
    }

    categoryChangeItem?.let { item ->
        ChangeCategoryBottomSheet(
            currentCategory = item.category,
            onDismissRequest = { categoryChangeItem = null },
            onCategorySelected = { category ->
                onChangeCategory(item, category)
                categoryChangeItem = null
            },
        )
    }
}
