package com.example.murai.ui.screens.resources

import android.view.HapticFeedbackConstants
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.ResourceItem
import com.example.murai.data.repository.AssetRepository
import com.example.murai.ui.components.PlaceholderDrawable
import com.example.murai.ui.screens.experiments.AppleSearchField
import com.example.murai.ui.theme.MuraiTheme

/**
 * Adaptive Apple iPadOS Master-Detail Split View with individual elevated cards and lively spring animations.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ResourcesScreen(
    resources: List<ResourceItem>,
    selectedResource: ResourceItem?,
    onResourceSelected: (ResourceItem) -> Unit,
    onResourceSettled: (ResourceItem) -> Unit,
    onOpenDetailClick: (ResourceItem) -> Unit,
    assetRepository: AssetRepository,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredResources = if (searchQuery.isBlank()) {
        resources
    } else {
        resources.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.summaryText.contains(searchQuery, ignoreCase = true)
        }
    }

    val activeResource = selectedResource?.takeIf { sel -> filteredResources.any { it.id == sel.id } }
        ?: filteredResources.firstOrNull()
        ?: selectedResource
        ?: resources.firstOrNull()

    val view = LocalView.current
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val secondaryText = if (isDark) Color(0xFF98989D) else Color(0xFF6E6E73)
    val hairline = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        val isCompactWidth = maxWidth < 620.dp

        if (isCompactWidth) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppleSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search references…",
                    isDark = isDark,
                    surfaceColor = surfaceColor,
                    onSurfaceText = onSurfaceText,
                    secondaryText = secondaryText
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(filteredResources, key = { it.id }) { res ->
                        val isSelected = res.id == activeResource?.id
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) primaryAccent else surfaceColor)
                                .border(1.dp, if (isSelected) primaryAccent else hairline, CircleShape)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { onResourceSettled(res) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = res.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else onSurfaceText
                            )
                        }
                    }
                }

                if (activeResource != null) {
                    ResourcePreviewCard(
                        resource = activeResource,
                        isDark = isDark,
                        primaryAccent = primaryAccent,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText,
                        hairline = hairline,
                        assetRepository = assetRepository,
                        onOpenDetailClick = onOpenDetailClick,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Left Sidebar: Individual Elevated Small Cards
                Column(
                    modifier = Modifier
                        .weight(0.37f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search references…",
                        isDark = isDark,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText
                    )

                    if (filteredResources.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No matching references", fontSize = 14.sp, color = secondaryText)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            items(filteredResources, key = { it.id }, contentType = { "resource_card" }) { res ->
                                val isSelected = res.id == activeResource?.id
                                var menuExpanded by remember { mutableStateOf(false) }
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()

                                val scale by animateFloatAsState(
                                    targetValue = when {
                                        isPressed -> 0.97f
                                        isSelected -> 1.012f
                                        else -> 1.0f
                                    },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "ResScale_${res.id}"
                                )

                                val borderCol by animateColorAsState(
                                    targetValue = if (isSelected) primaryAccent.copy(alpha = 0.65f) else hairline,
                                    animationSpec = tween(220),
                                    label = "ResBorder_${res.id}"
                                )

                                val thumbBmp by produceState<ImageBitmap?>(
                                    initialValue = assetRepository.getCachedBitmap(res.imagePlaceholderKey, 512, 340),
                                    key1 = res.imagePlaceholderKey
                                ) {
                                    value = assetRepository.getCachedBitmap(res.imagePlaceholderKey, 512, 340)
                                        ?: assetRepository.preloadImageBitmap(res.imagePlaceholderKey, 512, 340)
                                }

                                Box {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            }
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(surfaceColor)
                                            .border(if (isSelected) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(16.dp))
                                            .semantics { selected = isSelected }
                                            .pointerHoverIcon(PointerIcon.Hand)
                                            .combinedClickable(
                                                interactionSource = interactionSource,
                                                indication = null,
                                                onClick = {
                                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                    onResourceSettled(res)
                                                },
                                                onLongClick = {
                                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                    onResourceSettled(res)
                                                    menuExpanded = true
                                                }
                                            )
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(76.dp)
                                                .height(52.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            val bmp = thumbBmp
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = res.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                PlaceholderDrawable(
                                                    assetKey = res.imagePlaceholderKey,
                                                    assetRepository = assetRepository,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = res.title,
                                                fontSize = 15.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) primaryAccent else onSurfaceText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                letterSpacing = (-0.2).sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = res.category,
                                                fontSize = 12.sp,
                                                color = secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = if (isSelected) primaryAccent else secondaryText.copy(alpha = 0.45f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false },
                                        modifier = Modifier.background(surfaceColor)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Open Reference", color = onSurfaceText) },
                                            onClick = { menuExpanded = false; onOpenDetailClick(res) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Preview Card
                if (activeResource != null) {
                    ResourcePreviewCard(
                        resource = activeResource,
                        isDark = isDark,
                        primaryAccent = primaryAccent,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText,
                        hairline = hairline,
                        assetRepository = assetRepository,
                        onOpenDetailClick = onOpenDetailClick,
                        modifier = Modifier.weight(0.63f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourcePreviewCard(
    resource: ResourceItem,
    isDark: Boolean,
    primaryAccent: Color,
    surfaceColor: Color,
    onSurfaceText: Color,
    secondaryText: Color,
    hairline: Color,
    assetRepository: AssetRepository,
    onOpenDetailClick: (ResourceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroBmp by produceState<ImageBitmap?>(
        initialValue = assetRepository.getCachedBitmap(resource.imagePlaceholderKey, 1280, 720),
        key1 = resource.imagePlaceholderKey
    ) {
        value = assetRepository.getCachedBitmap(resource.imagePlaceholderKey, 1280, 720)
            ?: assetRepository.preloadImageBitmap(resource.imagePlaceholderKey, 1280, 720)
    }

    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(outerShellBg)
            .border(1.dp, hairline, RoundedCornerShape(28.dp))
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(surfaceColor)
                .border(1.dp, hairline, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Crossfade(
                    targetState = resource.imagePlaceholderKey to heroBmp,
                    animationSpec = tween(260),
                    label = "ResCoverCrossfade"
                ) { (key, bmp) ->
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = resource.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        PlaceholderDrawable(
                            assetKey = key,
                            assetRepository = assetRepository,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = resource.category,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryAccent
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = resource.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = onSurfaceText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = resource.summaryText,
                fontSize = 15.sp,
                color = secondaryText,
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onOpenDetailClick(resource) },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryAccent,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 5.dp,
                pressedElevation = 1.dp,
                hoveredElevation = 7.dp
            ),
            contentPadding = PaddingValues(horizontal = 24.dp),
            modifier = Modifier
                .height(46.dp)
                .pointerHoverIcon(PointerIcon.Hand)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Open Reference",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Open Reference",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp
            )
        }
    }
    }
}
