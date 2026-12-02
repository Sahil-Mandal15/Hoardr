package com.sahilarious.hoardr.presentation.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.imageLoader
import com.sahilarious.hoardr.data.preferences.OnboardingManager
import com.sahilarious.hoardr.presentation.ui.components.InfoPill
import com.sahilarious.hoardr.presentation.ui.components.ScreenHeader
import com.sahilarious.hoardr.presentation.ui.components.SectionHeader
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark
import com.sahilarious.hoardr.presentation.viewmodel.ProfileUiState
import com.sahilarious.hoardr.presentation.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    onboardingManager: OnboardingManager,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val colors = MaterialTheme.hoardrColors
    val currentTheme = onboardingManager.themeMode
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val jsonString = inputStream?.bufferedReader().use { reader -> reader?.readText() }
                if (!jsonString.isNullOrBlank()) {
                    viewModel.importFromJson(jsonString)
                    Toast.makeText(context, "Backup imported successfully!", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Failed to import backup", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(bottom = 28.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        ScreenHeader(
            trailing = {
                InfoPill(text = "v1.0")
            },
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Profile & Stats",
            fontFamily = Caveat,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            color = colors.textPrimary,
            letterSpacing = (-0.7).sp,
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "Your reading space at a glance.",
            fontFamily = Quicksand,
            fontSize = 13.sp,
            color = colors.textSecondary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        ProfileHero(uiState = uiState)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile(
                title = "Total",
                value = "${uiState.totalHoards}",
                icon = Icons.Rounded.Inbox,
                tint = colors.primary,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                title = "Unread",
                value = "${uiState.unreadCount}",
                icon = Icons.AutoMirrored.Rounded.Article,
                tint = colors.secondary,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                title = "Priority",
                value = "${uiState.priorityCount}",
                icon = Icons.Rounded.Star,
                tint = colors.accent,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(title = "Library")

        Spacer(modifier = Modifier.height(11.dp))

        CategoryDistributionCard(uiState = uiState)

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(title = "Storage & Data")

        Spacer(modifier = Modifier.height(11.dp))

        GroupedActionsCard(
            actions = listOf(
                ProfileAction(
                    title = "Export backup",
                    subtitle = "Share your hoards as a JSON file",
                    icon = Icons.Rounded.FileDownload,
                    tint = colors.primary,
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val json = viewModel.exportJsonString()
                                val file = File(
                                    context.cacheDir,
                                    "hoardr_backup_${System.currentTimeMillis()}.json",
                                )
                                file.writeText(json)
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file,
                                )
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                val chooser = Intent.createChooser(intent, "Export Hoardr Backup")
                                context.startActivity(chooser)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ),
                ProfileAction(
                    title = "Import backup",
                    subtitle = "Restore hoards from a JSON file",
                    icon = Icons.Rounded.FileUpload,
                    tint = colors.secondary,
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                ),
                ProfileAction(
                    title = "Clear image cache",
                    subtitle = "Free up space used by article images",
                    icon = Icons.Rounded.DeleteSweep,
                    tint = colors.accent,
                    onClick = {
                        try {
                            context.cacheDir.deleteRecursively()
                            context.imageLoader.diskCache?.clear()
                            context.imageLoader.memoryCache?.clear()
                            Toast.makeText(context, "Image cache cleared", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) {
                            Toast.makeText(context, "Failed to clear cache", Toast.LENGTH_SHORT).show()
                        }
                    },
                ),
                ProfileAction(
                    title = "Clear read items",
                    subtitle = "Remove everything you've finished",
                    icon = Icons.Rounded.DeleteSweep,
                    tint = colors.error,
                    onClick = {
                        viewModel.clearReadItems()
                        Toast.makeText(context, "Read items cleared", Toast.LENGTH_SHORT).show()
                    },
                ),
            ),
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(title = "Appearance")

        Spacer(modifier = Modifier.height(11.dp))

        AppearanceSelector(
            currentTheme = currentTheme,
            onThemeSelected = { onboardingManager.themeMode = it },
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Hoardr · for people who save too much",
            fontFamily = Caveat,
            fontSize = 17.sp,
            color = colors.textTertiary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProfileHero(uiState: ProfileUiState) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(30.dp)
    val progress = uiState.readPercentage / 100f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(colors.primary),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(colors.onPrimary.copy(alpha = 0.18f))
                            .border(1.dp, colors.onPrimary.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "H",
                            fontFamily = Caveat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = colors.onPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Anonymous Hoarder",
                            fontFamily = Quicksand,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.onPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Curating your corner of the web",
                            fontFamily = Quicksand,
                            fontSize = 11.sp,
                            color = colors.onPrimary.copy(alpha = 0.78f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroChip(text = "${uiState.totalHoards} saved")
                    HeroChip(text = "${uiState.priorityCount} starred")
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            ProgressRing(
                progress = progress,
                diameter = 92.dp,
                strokeWidth = 8.dp,
                contentColor = colors.onPrimary,
                trackColor = colors.onPrimary.copy(alpha = 0.22f),
            )
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    val colors = MaterialTheme.hoardrColors

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.onPrimary.copy(alpha = 0.16f))
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            fontFamily = Quicksand,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            color = colors.onPrimary,
        )
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    diameter: Dp,
    strokeWidth: Dp,
    contentColor: Color,
    trackColor: Color,
) {
    Box(
        modifier = Modifier.size(diameter),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            val sweep = 360f * progress.coerceIn(0f, 1f)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )

            drawArc(
                color = contentColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).roundToInt()}%",
                fontFamily = Caveat,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = contentColor,
            )
            Text(
                text = "read",
                fontFamily = Quicksand,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                color = contentColor.copy(alpha = 0.7f),
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = value,
            fontFamily = Caveat,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            color = colors.textPrimary,
        )
        Text(
            text = title,
            fontFamily = Quicksand,
            fontSize = 11.sp,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun CategoryDistributionCard(uiState: ProfileUiState) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        CategoryDistributionRow(
            title = "Articles",
            count = uiState.articleCount,
            total = uiState.totalHoards,
            icon = Icons.AutoMirrored.Rounded.Article,
            tint = colors.secondary,
        )
        CategoryDistributionRow(
            title = "Notes",
            count = uiState.noteCount,
            total = uiState.totalHoards,
            icon = Icons.Rounded.Description,
            tint = colors.success,
        )
        CategoryDistributionRow(
            title = "Ideas",
            count = uiState.ideaCount,
            total = uiState.totalHoards,
            icon = Icons.Rounded.Lightbulb,
            tint = colors.accent,
        )
    }
}

@Composable
private fun CategoryDistributionRow(
    title: String,
    count: Int,
    total: Int,
    icon: ImageVector,
    tint: Color,
) {
    val colors = MaterialTheme.hoardrColors
    val targetFraction = if (total > 0) count.toFloat() / total.toFloat() else 0f
    val fraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        label = "categoryFraction",
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = colors.textPrimary,
                )
                Text(
                    text = "$count",
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = tint,
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.surfaceVariant),
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(50))
                            .background(tint),
                    )
                }
            }
        }
    }
}

private data class ProfileAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit,
)

@Composable
private fun GroupedActionsCard(actions: List<ProfileAction>) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape),
    ) {
        actions.forEachIndexed { index, action ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = action.onClick)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(action.tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = action.tint,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = action.title,
                        fontFamily = Quicksand,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = action.subtitle,
                        fontFamily = Quicksand,
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (index != actions.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 66.dp, end = 14.dp)
                        .height(1.dp)
                        .background(colors.outlineVariant),
                )
            }
        }
    }
}

@Composable
private fun AppearanceSelector(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
) {
    val colors = MaterialTheme.hoardrColors

    val options = listOf(
        Triple("System", OnboardingManager.THEME_SYSTEM, Icons.Rounded.SettingsBrightness),
        Triple("Light", OnboardingManager.THEME_LIGHT, Icons.Rounded.LightMode),
        Triple("Dark", OnboardingManager.THEME_DARK, Icons.Rounded.DarkMode),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        options.forEach { (label, value, icon) ->
            val isSelected = currentTheme == value
            val shape = RoundedCornerShape(20.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .clip(shape)
                    .background(
                        if (isSelected) colors.primary.copy(alpha = 0.1f) else colors.surface,
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colors.primary else colors.outlineVariant,
                        shape = shape,
                    )
                    .clickable { onThemeSelected(value) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.primary else colors.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) colors.onPrimary else colors.textSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = label,
                    fontFamily = Quicksand,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 11.5.sp,
                    color = if (isSelected) colors.primary else colors.textSecondary,
                )

                if (isSelected) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Selected",
                        fontFamily = Quicksand,
                        fontSize = 8.5.sp,
                        color = colors.primary.copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}
