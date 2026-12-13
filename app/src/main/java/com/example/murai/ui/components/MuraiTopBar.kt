package com.example.murai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.R
import com.example.murai.data.model.MuraiTab
import com.example.murai.ui.theme.MuraiTheme
import kotlin.math.roundToInt

/**
 * Clean Apple iPadOS-style Top Bar with a seamless liquid-bubble sliding pill segmented control.
 */
@Composable
fun MuraiTopBar(
    selectedTab: MuraiTab,
    onTabSelected: (MuraiTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val onSurfaceText = MuraiTheme.colors.onSurfaceText

    val trackColor = if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB)
    val selectedPillBg = if (isDark) Color(0xFF23262E) else Color(0xFFFFFFFF)
    val secondaryText = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val shellBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val density = LocalDensity.current

    // Track pixel bounds of each tab inside the segmented control for fluid sliding
    val tabBounds = remember { mutableStateMapOf<MuraiTab, Pair<Float, Float>>() }
    val activeBounds = tabBounds[selectedTab]

    val indicatorOffsetPx by animateDpAsState(
        targetValue = with(density) { (activeBounds?.first ?: 0f).toDp() },
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "LiquidPillOffset"
    )

    val indicatorWidthDp by animateDpAsState(
        targetValue = with(density) { (activeBounds?.second ?: 0f).toDp() },
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "LiquidPillWidth"
    )

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompact = maxWidth < 560.dp
        val hPad = if (isCompact) 14.dp else 24.dp
        val tabPad = if (isCompact) 12.dp else 20.dp
        val tabFont = if (isCompact) 12.5.sp else 14.sp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = hPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Sleek Geometric "M" Wave App Icon + Clean "Murai" Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(if (isCompact) 34.dp else 38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF131418) else Color(0xFFE5E7EB))
                        .border(1.dp, shellBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isCompact) 26.dp else 30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF1F2430), Color(0xFF111318))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Murai",
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                if (!isCompact) {
                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Murai",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceText,
                        letterSpacing = (-0.6).sp
                    )
                }
            }

        // Right: Concentric Capsule Segmented Control with Seamless Sliding Pill
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(trackColor)
                .border(1.dp, shellBorder, CircleShape)
                .padding(4.dp)
        ) {
            // Sliding liquid bubble behind the tab labels
            if (activeBounds != null && indicatorWidthDp > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(with(density) { indicatorOffsetPx.roundToPx() }, 0) }
                        .width(indicatorWidthDp)
                        .height(38.dp)
                        .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f))
                        .clip(CircleShape)
                        .background(selectedPillBg)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MuraiTab.values().forEach { tab ->
                    val isSelected = tab == selectedTab

                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) onSurfaceText else secondaryText,
                        animationSpec = tween(220),
                        label = "SegText_${tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x
                                val w = coords.size.width.toFloat()
                                val prev = tabBounds[tab]
                                if (prev == null || kotlin.math.abs(prev.first - x) > 0.5f || kotlin.math.abs(prev.second - w) > 0.5f) {
                                    tabBounds[tab] = x to w
                                }
                            }
                            .clip(CircleShape)
                            .semantics { selected = isSelected }
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(tab) }
                            .padding(horizontal = tabPad),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.title,
                            fontSize = tabFont,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = labelColor,
                            letterSpacing = (-0.2).sp
                        )
                    }
                }
            }
        }
        }
    }
}
