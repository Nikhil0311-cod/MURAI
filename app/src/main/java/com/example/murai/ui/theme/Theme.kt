package com.example.murai.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.murai.data.model.DynamicPalette

data class AnimatedDynamicColors(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val mutedAccent: Color,
    val surfaceOverlay: Color,
    val onAccentText: Color,
    val onSurfaceText: Color,
    val isDarkMode: Boolean
)

val LocalMuraiColors = staticCompositionLocalOf {
    AnimatedDynamicColors(
        primaryAccent = Color(0xFFFF7A00),
        secondaryAccent = Color(0xFF00A8FF),
        mutedAccent = Color(0xFF334155),
        surfaceOverlay = Color(0xCC0F172A),
        onAccentText = Color.White,
        onSurfaceText = Color.White,
        isDarkMode = true
    )
}

val MuraiTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp
    )
)

val MuraiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
)

@Composable
fun MuraiTheme(
    palette: DynamicPalette,
    isDarkMode: Boolean = true,
    content: @Composable () -> Unit
) {
    val duration = 350

    val primaryAccent = animateColorAsState(
        targetValue = palette.primaryAccent,
        animationSpec = tween(duration),
        label = "PrimaryAccent"
    ).value

    val secondaryAccent = animateColorAsState(
        targetValue = palette.secondaryAccent,
        animationSpec = tween(duration),
        label = "SecondaryAccent"
    ).value

    val mutedAccent = animateColorAsState(
        targetValue = palette.mutedAccent,
        animationSpec = tween(duration),
        label = "MutedAccent"
    ).value

    val surfaceOverlay = animateColorAsState(
        targetValue = palette.surfaceOverlay,
        animationSpec = tween(duration),
        label = "SurfaceOverlay"
    ).value

    val onAccentText = animateColorAsState(
        targetValue = palette.onAccentText,
        animationSpec = tween(duration),
        label = "OnAccentText"
    ).value

    val onSurfaceText = animateColorAsState(
        targetValue = palette.onSurfaceText,
        animationSpec = tween(duration),
        label = "OnSurfaceText"
    ).value

    val animatedColors = AnimatedDynamicColors(
        primaryAccent = primaryAccent,
        secondaryAccent = secondaryAccent,
        mutedAccent = mutedAccent,
        surfaceOverlay = surfaceOverlay,
        onAccentText = onAccentText,
        onSurfaceText = onSurfaceText,
        isDarkMode = isDarkMode
    )

    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = primaryAccent,
            secondary = secondaryAccent,
            surface = surfaceOverlay,
            onSurface = onSurfaceText,
            background = Color(0xFF000000)
        )
    } else {
        lightColorScheme(
            primary = primaryAccent,
            secondary = secondaryAccent,
            surface = surfaceOverlay,
            onSurface = onSurfaceText,
            background = Color(0xFFF2F2F7)
        )
    }

    CompositionLocalProvider(LocalMuraiColors provides animatedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MuraiTypography,
            shapes = MuraiShapes,
            content = content
        )
    }
}

object MuraiTheme {
    val colors: AnimatedDynamicColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMuraiColors.current
}
