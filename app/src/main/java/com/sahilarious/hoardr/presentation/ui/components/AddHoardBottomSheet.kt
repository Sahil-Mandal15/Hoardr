package com.sahilarious.hoardr.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahilarious.hoardr.presentation.ui.theme.Caveat
import com.sahilarious.hoardr.presentation.ui.theme.Quicksand
import com.sahilarious.hoardr.presentation.ui.theme.hoardrColors
import com.sahilarious.hoardr.presentation.ui.theme.isDark

private data class HoardType(
    val label: String,
    val icon: ImageVector,
)

private val hoardTypes = listOf(
    HoardType("Article", Icons.AutoMirrored.Rounded.Article),
    HoardType("Note", Icons.Rounded.Description),
    HoardType("Idea", Icons.Rounded.Lightbulb),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHoardBottomSheet(
    onDismissRequest: () -> Unit,
    onSaveHoard: (category: String, title: String, url: String?, description: String?) -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    val colors = MaterialTheme.hoardrColors

    var selectedCategory by remember { mutableStateOf("Article") }
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val isSaveEnabled = title.isNotBlank() || url.isNotBlank() || description.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.outline),
            )
        },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradientIconTile(
                    icon = Icons.Rounded.Add,
                    size = 46.dp,
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "New Hoard",
                        fontFamily = Caveat,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = (-0.4).sp,
                    )
                    Text(
                        text = "Save something worth keeping",
                        fontFamily = Quicksand,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "TYPE",
                fontFamily = Quicksand,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = colors.textTertiary,
                letterSpacing = 1.4.sp,
            )

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                hoardTypes.forEach { type ->
                    val isSelected = type.label == selectedCategory
                    val shape = RoundedCornerShape(18.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(76.dp)
                            .clip(shape)
                            .background(
                                if (isSelected) colors.primary else colors.surfaceVariant.copy(alpha = 0.6f),
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) colors.primary else colors.outlineVariant,
                                shape = shape,
                            )
                            .clickable { selectedCategory = type.label },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.onPrimary else colors.textSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = type.label,
                            fontFamily = Quicksand,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (isSelected) colors.onPrimary else colors.textSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            HoardTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title",
                placeholder = if (selectedCategory == "Note") "Note heading" else "e.g. Jetpack Compose Masterclass",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            Spacer(modifier = Modifier.height(11.dp))

            HoardTextField(
                value = url,
                onValueChange = { url = it },
                label = "URL (optional)",
                placeholder = "https://example.com/article",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Next,
                ),
            )

            Spacer(modifier = Modifier.height(11.dp))

            HoardTextField(
                value = description,
                onValueChange = { description = it },
                label = "Description / notes",
                placeholder = "A quick summary, thoughts or notes...",
                minLines = 3,
                maxLines = 5,
            )

            Spacer(modifier = Modifier.height(22.dp))

            GradientPillButton(
                text = "Save to Hoard",
                icon = Icons.Rounded.Check,
                enabled = isSaveEnabled,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (isSaveEnabled) {
                        onSaveHoard(
                            selectedCategory,
                            title,
                            url.ifBlank { null },
                            description.ifBlank { null },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun HoardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = MaterialTheme.hoardrColors
    val shape = RoundedCornerShape(18.dp)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                fontFamily = Quicksand,
                fontSize = 13.sp,
            )
        },
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = Quicksand,
                fontSize = 13.sp,
            )
        },
        singleLine = maxLines == 1,
        minLines = minLines,
        maxLines = maxLines,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceVariant.copy(alpha = 0.4f), shape),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.textSecondary,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            cursorColor = colors.primary,
        ),
        keyboardOptions = keyboardOptions,
    )
}
