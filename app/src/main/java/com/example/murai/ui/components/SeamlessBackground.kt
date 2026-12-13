package com.example.murai.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.example.murai.data.repository.AssetRepository
import com.example.murai.ui.theme.MuraiTheme

/**
 * Animated background layer that smoothly crossfades between hero images.
 * In Light Mode, the background image remains unaffected without any white tint.
 */
@Composable
fun SeamlessBackground(
    activeAssetKey: String,
    assetRepository: AssetRepository,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val isDark = MuraiTheme.colors.isDarkMode
    val bgColor = if (isDark) Color(0xFF0B0C0E) else Color(0xFFF3F4F6)

    // Clean Apple System Grouped Background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        content()
    }
}
