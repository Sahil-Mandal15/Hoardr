package com.sahilarious.hoardr.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahilarious.hoardr.data.preferences.OnboardingManager
import com.sahilarious.hoardr.presentation.model.HoardrUiItem
import com.sahilarious.hoardr.presentation.ui.components.AddHoardBottomSheet
import com.sahilarious.hoardr.presentation.ui.components.CategoryFilterRow
import com.sahilarious.hoardr.presentation.ui.components.ChangeCategoryBottomSheet
import com.sahilarious.hoardr.presentation.ui.components.EmptyState
import com.sahilarious.hoardr.presentation.ui.components.HoardrBackground
import com.sahilarious.hoardr.presentation.ui.components.HoardrItemCard
import com.sahilarious.hoardr.presentation.ui.components.HomeBottomNavBar
import com.sahilarious.hoardr.presentation.ui.components.InfoPill
import com.sahilarious.hoardr.presentation.ui.components.ScreenHeader
import com.sahilarious.hoardr.presentation.ui.components.openHoardLink
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark
import com.sahilarious.hoardr.presentation.viewmodel.HomeUiState
import com.sahilarious.hoardr.presentation.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onboardingManager: OnboardingManager,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        uiState = uiState,
        onboardingManager = onboardingManager,
        onCategorySelected = viewModel::onCategorySelected,
        onSaveHoard = viewModel::addHoard,
        onDeleteItem = viewModel::deleteItem,
        onMarkAsRead = viewModel::markAsRead,
        onPriorityClick = viewModel::togglePriority,
        onChangeCategory = viewModel::updateCategory,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onboardingManager: OnboardingManager,
    onCategorySelected: (String) -> Unit,
    onSaveHoard: (category: String, title: String, url: String?, description: String?) -> Unit,
    onDeleteItem: (HoardrUiItem) -> Unit,
    modifier: Modifier = Modifier,
    onMarkAsRead: (HoardrUiItem) -> Unit = {},
    onPriorityClick: (HoardrUiItem) -> Unit = {},
    onChangeCategory: (HoardrUiItem, String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val initialTab = remember { if (onboardingManager.shouldAutoOpenExplore()) 1 else 0 }
    var selectedNavIndex by remember { mutableIntStateOf(initialTab) }
    var isAddBottomSheetOpen by remember { mutableStateOf(false) }
    var categoryChangeItem by remember { mutableStateOf<HoardrUiItem?>(null) }

    HoardrBackground {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                HomeBottomNavBar(
                    selectedIndex = selectedNavIndex,
                    onTabSelected = { selectedNavIndex = it },
                )
            },
            floatingActionButton = {
                if (selectedNavIndex == 0) {
                    AddHoardFab(onClick = { isAddBottomSheetOpen = true })
                }
            },
        ) { innerPadding ->
            when (selectedNavIndex) {
                0 -> {
                    HomeInboxScreen(
                        uiState = uiState,
                        onCategorySelected = onCategorySelected,
                        onOpenItem = { openHoardLink(context, it) },
                        onDeleteItem = onDeleteItem,
                        onMarkAsRead = onMarkAsRead,
                        onPriorityClick = onPriorityClick,
                        onChangeCategoryClick = { categoryChangeItem = it },
                        onAddClick = { isAddBottomSheetOpen = true },
                        modifier = Modifier.padding(innerPadding),
                    )
                }

                1 -> {
                    ExploreScreen(modifier = Modifier.padding(innerPadding))
                }

                2 -> {
                    PriorityScreen(modifier = Modifier.padding(innerPadding))
                }

                3 -> {
                    ProfileScreen(
                        onboardingManager = onboardingManager,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }

            if (isAddBottomSheetOpen) {
                AddHoardBottomSheet(
                    onDismissRequest = { isAddBottomSheetOpen = false },
                    onSaveHoard = { category, title, url, description ->
                        onSaveHoard(category, title, url, description)
                        isAddBottomSheetOpen = false
                    },
                )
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
    }
}

@Composable
private fun HomeInboxScreen(
    uiState: HomeUiState,
    onCategorySelected: (String) -> Unit,
    onOpenItem: (HoardrUiItem) -> Unit,
    onDeleteItem: (HoardrUiItem) -> Unit,
    onMarkAsRead: (HoardrUiItem) -> Unit,
    onPriorityClick: (HoardrUiItem) -> Unit,
    onChangeCategoryClick: (HoardrUiItem) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        ScreenHeader(
            trailing = {
                InfoPill(
                    text = "${uiState.items.size} new",
                    icon = Icons.Rounded.AutoAwesome,
                )
            },
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Your Hoard",
            fontFamily = Caveat,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            color = colors.textPrimary,
            letterSpacing = (-0.8).sp,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "Everything you saved, in one calm place.",
            fontFamily = Quicksand,
            fontSize = 14.sp,
            color = colors.textSecondary,
        )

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
                    title = "Nothing here yet",
                    message = "Your hoard is waiting for its first great link, note or idea.",
                    icon = Icons.Rounded.Bookmarks,
                    actionLabel = "Add your first hoard",
                    onAction = onAddClick,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(13.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                items(uiState.items, key = { it.id }) { item ->
                    HoardrItemCard(
                        item = item,
                        onItemClick = { onOpenItem(item) },
                        onMarkAsReadClick = { onMarkAsRead(item) },
                        onDeleteClick = { onDeleteItem(item) },
                        onPriorityClick = { onPriorityClick(item) },
                        onChangeCategoryClick = { onChangeCategoryClick(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AddHoardFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(colors.primary)
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(colors.onPrimary.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add Hoard",
                tint = colors.onPrimary,
                modifier = Modifier.size(21.dp),
            )
        }

        Spacer(modifier = Modifier.width(9.dp))

        Text(
            text = "Add Hoard",
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = colors.onPrimary,
        )
    }
}
