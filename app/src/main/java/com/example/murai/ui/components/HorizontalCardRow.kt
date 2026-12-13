package com.example.murai.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.repository.AssetRepository
import com.example.murai.ui.theme.MuraiTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Common Card item structure for Experiments and Resources.
 */
data class CardItemData(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val assetKey: String
)

/**
 * Horizontally scrollable carousel optimized for Intel Atom Z8350 (2 GB RAM) hardware performance.
 */
@Composable
fun HorizontalCardRow(
    cards: List<CardItemData>,
    selectedCardId: String,
    onCardSelected: (CardItemData) -> Unit,
    onCardSettled: (CardItemData) -> Unit,
    assetRepository: AssetRepository,
    modifier: Modifier = Modifier
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp
    val density = LocalDensity.current

    val cardWidthDp = 320.dp
    val cardSpacingDp = 24.dp
    val horizontalPaddingDp = (screenWidthDp / 2f - cardWidthDp / 2f).coerceAtLeast(24.dp)

    val cardWidthPx = remember(screenWidthDp) { with(density) { cardWidthDp.toPx() } }
    val cardSpacingPx = remember(screenWidthDp) { with(density) { cardSpacingDp.toPx() } }
    val itemTotalWidthPx = remember(screenWidthDp) { cardWidthPx + cardSpacingPx }
    val horizontalPaddingPx = remember(screenWidthDp) { with(density) { horizontalPaddingDp.toPx() } }

    val cardShape = remember { RoundedCornerShape(20.dp) }
    val cardTextGradient = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xC0090D16),
                Color(0xF2090D16)
            )
        )
    }

    // Scroll to initial selected card position only once when cards first load
    var hasDoneInitialScroll by remember { mutableStateOf(false) }
    LaunchedEffect(cards) {
        if (!hasDoneInitialScroll && cards.isNotEmpty()) {
            val initialIndex = cards.indexOfFirst { it.id == selectedCardId }.coerceAtLeast(0)
            listState.scrollToItem(initialIndex)
            hasDoneInitialScroll = true
        }
    }

    // Instant Settled Scroll Listener: Triggers background update immediately when scroll stops
    LaunchedEffect(listState, cards) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { isScrolling ->
                if (!isScrolling && cards.isNotEmpty()) {
                    val layoutInfo = listState.layoutInfo
                    val viewportCenter = layoutInfo.viewportSize.width / 2f
                    val centeredItem = layoutInfo.visibleItemsInfo.minByOrNull { item ->
                        val itemCenter = item.offset.toFloat() + item.size.toFloat() / 2f
                        abs(viewportCenter - itemCenter)
                    }
                    if (centeredItem != null && centeredItem.index in cards.indices) {
                        val settledCard = cards[centeredItem.index]
                        onCardSettled(settledCard)
                    }
                }
            }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .padding(vertical = 12.dp)
    ) {
        LazyRow(
            state = listState,
            flingBehavior = snapFlingBehavior,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = horizontalPaddingDp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(cardSpacingDp)
        ) {
            itemsIndexed(cards, key = { _, item -> item.id }) { index, item ->
                val isSelected = item.id == selectedCardId
                val primaryAccent = MuraiTheme.colors.primaryAccent
                val secondaryAccent = MuraiTheme.colors.secondaryAccent
                val onSurfaceText = MuraiTheme.colors.onSurfaceText

                val cardBaseColor = if (isDark) {
                    if (isSelected) Color(0xFF151E33) else Color(0xFF0F1626)
                } else {
                    if (isSelected) Color(0xFFFFFFFF) else Color(0xFFF8FAFC)
                }

                val borderColor = if (isSelected) {
                    primaryAccent.copy(alpha = 0.85f)
                } else {
                    onSurfaceText.copy(alpha = 0.14f)
                }
                val itemAccent = if (isSelected) primaryAccent else secondaryAccent

                Box(
                    modifier = Modifier
                        .width(320.dp)
                        .height(210.dp)
                        .graphicsLayer {
                            // Read state properties to register snapshot read dependency
                            val firstIndex = listState.firstVisibleItemIndex
                            val scrollOffset = listState.firstVisibleItemScrollOffset.toFloat()

                            val viewportWidth = listState.layoutInfo.viewportSize.width.toFloat()
                            val viewportCenter = if (viewportWidth > 0f) viewportWidth / 2f else 960f

                            // O(1) direct X calculation without list searching allocations
                            val cardLeftOnScreen = (index - firstIndex) * itemTotalWidthPx - scrollOffset + horizontalPaddingPx
                            val cardCenterOnScreen = cardLeftOnScreen + cardWidthPx / 2f

                            val distanceToCenter = abs(viewportCenter - cardCenterOnScreen)
                            val maxEffectRadius = viewportCenter * 0.85f
                            val normDist = (distanceToCenter / maxEffectRadius).coerceIn(0f, 1f)

                            // Fast polynomial curve approximation (1 - x^2 * (1.5 - 0.5 * x^2)) avoids Math.cos JNI calls
                            val profileCurve = (1.0f - normDist * normDist * (1.5f - 0.5f * normDist * normDist)).coerceIn(0f, 1f)

                            val calculatedScale = 0.90f + (0.28f * profileCurve)

                            scaleX = calculatedScale
                            scaleY = calculatedScale
                            translationY = -((calculatedScale - 0.90f) * 16.dp.toPx()) // Subtle vertical lift
                            alpha = 0.70f + (0.30f * profileCurve)
                        }
                        .clip(cardShape)
                        .background(cardBaseColor)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = cardShape
                        )
                        .clickable {
                            onCardSelected(item)
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        }
                ) {
                    // Background image (pre-decoded downsampled bitmap) or procedural placeholder
                    val cachedBitmap by produceState(
                        initialValue = assetRepository.getCachedBitmap(item.assetKey, 512, 340),
                        key1 = item.assetKey
                    ) {
                        if (value == null) {
                            value = assetRepository.preloadImageBitmap(item.assetKey, 512, 340)
                        }
                    }

                    val bmp = cachedBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        PlaceholderDrawable(
                            assetKey = item.assetKey,
                            assetRepository = assetRepository,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Dark gradient overlay to keep card text readable
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(cardTextGradient)
                    )

                    // Card Content Overlay
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Category Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xCC000000))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = itemAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.category.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(itemAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Title & Description
                        Column {
                            Text(
                                text = item.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.description,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
