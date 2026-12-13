package com.example.murai.ui.screens.experiments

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.Experiment
import com.example.murai.data.repository.AssetRepository
import com.example.murai.ui.components.PlaceholderDrawable
import com.example.murai.ui.theme.MuraiTheme

/**
 * Adaptive Apple iPadOS Master-Detail Split View with individual elevated cards and lively spring animations.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExperimentsScreen(
    experiments: List<Experiment>,
    selectedExperiment: Experiment?,
    onExperimentSelected: (Experiment) -> Unit,
    onExperimentSettled: (Experiment) -> Unit,
    onPlayVideoClick: (Experiment) -> Unit,
    onLaunchSimulationClick: (Experiment) -> Unit,
    onOpenDetailClick: (Experiment) -> Unit,
    assetRepository: AssetRepository,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredExperiments = if (searchQuery.isBlank()) {
        experiments
    } else {
        experiments.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.shortTitle.orEmpty().contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    val activeExperiment = selectedExperiment?.takeIf { sel -> filteredExperiments.any { it.id == sel.id } }
        ?: filteredExperiments.firstOrNull()
        ?: selectedExperiment
        ?: experiments.firstOrNull()

    val view = LocalView.current
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val surfaceColor = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val secondaryText = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val secondaryBtnBg = if (isDark) Color(0xFF23262E) else Color(0xFFF3F4F6)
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
                    placeholder = "Search experiments…",
                    isDark = isDark,
                    surfaceColor = surfaceColor,
                    onSurfaceText = onSurfaceText,
                    secondaryText = secondaryText
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(filteredExperiments, key = { it.id }) { exp ->
                        val isSelected = exp.id == activeExperiment?.id
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) primaryAccent else surfaceColor)
                                .border(1.dp, if (isSelected) primaryAccent else hairline, CircleShape)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable { onExperimentSettled(exp) }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = exp.shortTitle.orEmpty().ifBlank { exp.title },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else onSurfaceText
                            )
                        }
                    }
                }

                if (activeExperiment != null) {
                    ExperimentPreviewCard(
                        experiment = activeExperiment,
                        isDark = isDark,
                        primaryAccent = primaryAccent,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText,
                        secondaryBtnBg = secondaryBtnBg,
                        hairline = hairline,
                        assetRepository = assetRepository,
                        onLaunchSimulationClick = onLaunchSimulationClick,
                        onPlayVideoClick = onPlayVideoClick,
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
                        placeholder = "Search experiments…",
                        isDark = isDark,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText
                    )

                    if (filteredExperiments.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No matching experiments", fontSize = 14.sp, color = secondaryText)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            items(filteredExperiments, key = { it.id }, contentType = { "experiment_card" }) { exp ->
                                val isSelected = exp.id == activeExperiment?.id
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
                                    label = "CardScale_${exp.id}"
                                )

                                val borderCol by animateColorAsState(
                                    targetValue = if (isSelected) primaryAccent.copy(alpha = 0.65f) else hairline,
                                    animationSpec = tween(220),
                                    label = "CardBorder_${exp.id}"
                                )

                                val thumbBmp by produceState<ImageBitmap?>(
                                    initialValue = assetRepository.getCachedBitmap(exp.imagePlaceholderKey, 512, 340),
                                    key1 = exp.imagePlaceholderKey
                                ) {
                                    value = assetRepository.getCachedBitmap(exp.imagePlaceholderKey, 512, 340)
                                        ?: assetRepository.preloadImageBitmap(exp.imagePlaceholderKey, 512, 340)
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
                                                    onExperimentSettled(exp)
                                                },
                                                onLongClick = {
                                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                    onExperimentSettled(exp)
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
                                                    contentDescription = exp.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                PlaceholderDrawable(
                                                    assetKey = exp.imagePlaceholderKey,
                                                    assetRepository = assetRepository,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = exp.shortTitle.orEmpty().ifBlank { exp.title },
                                                fontSize = 15.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) primaryAccent else onSurfaceText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                letterSpacing = (-0.2).sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = exp.category,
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
                                            text = { Text("Simulation", color = onSurfaceText) },
                                            onClick = { menuExpanded = false; onLaunchSimulationClick(exp) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Watch Video", color = onSurfaceText) },
                                            onClick = { menuExpanded = false; onPlayVideoClick(exp) }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Open Lab Manual", color = onSurfaceText) },
                                            onClick = { menuExpanded = false; onOpenDetailClick(exp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Right Detail Preview Card
                if (activeExperiment != null) {
                    ExperimentPreviewCard(
                        experiment = activeExperiment,
                        isDark = isDark,
                        primaryAccent = primaryAccent,
                        surfaceColor = surfaceColor,
                        onSurfaceText = onSurfaceText,
                        secondaryText = secondaryText,
                        secondaryBtnBg = secondaryBtnBg,
                        hairline = hairline,
                        assetRepository = assetRepository,
                        onLaunchSimulationClick = onLaunchSimulationClick,
                        onPlayVideoClick = onPlayVideoClick,
                        onOpenDetailClick = onOpenDetailClick,
                        modifier = Modifier.weight(0.63f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun ExperimentPreviewCard(
    experiment: Experiment,
    isDark: Boolean,
    primaryAccent: Color,
    surfaceColor: Color,
    onSurfaceText: Color,
    secondaryText: Color,
    secondaryBtnBg: Color,
    hairline: Color,
    assetRepository: AssetRepository,
    onLaunchSimulationClick: (Experiment) -> Unit,
    onPlayVideoClick: (Experiment) -> Unit,
    onOpenDetailClick: (Experiment) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroBmp by produceState<ImageBitmap?>(
        initialValue = assetRepository.getCachedBitmap(experiment.imagePlaceholderKey, 1280, 720),
        key1 = experiment.imagePlaceholderKey
    ) {
        value = assetRepository.getCachedBitmap(experiment.imagePlaceholderKey, 1280, 720)
            ?: assetRepository.preloadImageBitmap(experiment.imagePlaceholderKey, 1280, 720)
    }

    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)

    // Concentric Double-Capsule Preview Card matching reference UI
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
                    targetState = experiment.imagePlaceholderKey to heroBmp,
                    animationSpec = tween(260),
                    label = "HeroCoverCrossfade"
                ) { (key, bmp) ->
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = experiment.title,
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
                text = experiment.category,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = primaryAccent,
                letterSpacing = (-0.1).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = experiment.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = onSurfaceText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 29.sp,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = experiment.shortDescription,
                fontSize = 15.sp,
                color = secondaryText,
                lineHeight = 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Reference-Style Action Row: Subtle Ghost Pills + Crisp Blue Primary Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(secondaryBtnBg)
                        .border(0.5.dp, hairline, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onPlayVideoClick(experiment) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Watch Video",
                            tint = secondaryText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Watch Video",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceText
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(secondaryBtnBg)
                        .border(0.5.dp, hairline, CircleShape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onOpenDetailClick(experiment) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Lab Manual",
                            tint = secondaryText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lab Manual",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceText
                        )
                    }
                }
            }

            Button(
                onClick = { onLaunchSimulationClick(experiment) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryAccent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 0.dp
                ),
                contentPadding = PaddingValues(horizontal = 22.dp),
                modifier = Modifier
                    .height(44.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(
                    imageVector = Icons.Default.PrecisionManufacturing,
                    contentDescription = "Simulation",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Simulation",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.1).sp
                )
            }
        }
    }
    }
}

@Composable
internal fun AppleSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    isDark: Boolean,
    surfaceColor: Color,
    onSurfaceText: Color,
    secondaryText: Color,
    modifier: Modifier = Modifier
) {
    val outerShellBg = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
    val outerBorder = if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.06f)
    val fieldBg = if (isDark) Color(0xFF1B1D22) else surfaceColor
    val hairline = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(outerShellBg)
            .border(1.dp, outerBorder, RoundedCornerShape(18.dp))
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(fieldBg)
                .border(1.dp, hairline, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = secondaryText,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(text = placeholder, fontSize = 14.sp, color = secondaryText)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, color = onSurfaceText),
                cursorBrush = SolidColor(onSurfaceText),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Clear search",
                tint = secondaryText,
                modifier = Modifier
                    .size(18.dp)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable { onQueryChange("") }
                )
            }
        }
    }
}
