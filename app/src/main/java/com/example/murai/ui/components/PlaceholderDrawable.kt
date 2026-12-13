package com.example.murai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.murai.data.repository.AssetRepository
import kotlin.math.sin

/**
 * Procedural Canvas Placeholder Component that renders science-themed graphics
 * based on the active experiment or reference assetKey.
 */
@Composable
fun PlaceholderDrawable(
    assetKey: String,
    assetRepository: AssetRepository,
    modifier: Modifier = Modifier
) {
    val (color1Hex, color2Hex) = assetRepository.getPlaceholderGradientColors(assetKey)
    val color1 = Color(color1Hex)
    val color2 = Color(color2Hex)

    Box(
        modifier = modifier.background(
            brush = Brush.radialGradient(
                colors = listOf(color2, color1, Color(0xFF070A12)),
                center = Offset.Unspecified,
                radius = 1200f
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            when (assetKey.lowercase()) {
                "voltmeter_calibration_hero", "voltmeter_calibration_card" -> {
                    // Potentiometer multi-wire parallel lines & calibration error curve
                    for (i in 1..5) {
                        val y = i * (height / 6f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.15f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 2f
                        )
                    }
                    val curve = Path().apply {
                        moveTo(0f, height * 0.7f)
                        cubicTo(width * 0.3f, height * 0.4f, width * 0.7f, height * 0.8f, width, height * 0.3f)
                    }
                    drawPath(curve, color = Color(0xFFFFB74D).copy(alpha = 0.5f), style = Stroke(width = 4f))
                }

                "dielectric_constant_hero", "dielectric_constant_card" -> {
                    // Parallel capacitor plates & electric field vectors
                    val topPlateY = height * 0.25f
                    val bottomPlateY = height * 0.75f
                    drawLine(color = Color.Cyan, start = Offset(width * 0.15f, topPlateY), end = Offset(width * 0.85f, topPlateY), strokeWidth = 8f)
                    drawLine(color = Color.Cyan, start = Offset(width * 0.15f, bottomPlateY), end = Offset(width * 0.85f, bottomPlateY), strokeWidth = 8f)

                    for (x in (width * 0.2f).toInt()..(width * 0.8f).toInt() step (width * 0.1f).toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.25f),
                            start = Offset(x.toFloat(), topPlateY + 10f),
                            end = Offset(x.toFloat(), bottomPlateY - 10f),
                            strokeWidth = 2f
                        )
                    }
                }

                "magnetic_susceptibility_hero", "magnetic_susceptibility_card" -> {
                    // Electromagnet pole curvature & liquid column rise
                    val center = Offset(width * 0.5f, height * 0.5f)
                    for (i in 1..6) {
                        drawCircle(
                            color = Color(0xFFB388FF).copy(alpha = 0.2f * (7 - i)),
                            center = center,
                            radius = i * 35f,
                            style = Stroke(width = 3f)
                        )
                    }
                }

                "particle_size_hero", "particle_size_card" -> {
                    // Airy disk laser diffraction rings
                    val center = Offset(width * 0.5f, height * 0.5f)
                    for (i in 1..7) {
                        val alpha = if (i % 2 == 1) 0.35f else 0.12f
                        drawCircle(
                            color = Color(0xFFFF5252).copy(alpha = alpha),
                            center = center,
                            radius = i * (height.coerceAtMost(width) / 16f),
                            style = Stroke(width = 3f)
                        )
                    }
                    drawCircle(color = Color.White, center = center, radius = 8f)
                }

                "distance_plot_ldr_hero", "distance_plot_ldr_card" -> {
                    // Inverse-square decay curve
                    val decayPath = Path().apply {
                        moveTo(width * 0.1f, height * 0.2f)
                        quadraticTo(width * 0.25f, height * 0.7f, width * 0.9f, height * 0.85f)
                    }
                    drawPath(decayPath, color = Color(0xFF69F0AE).copy(alpha = 0.6f), style = Stroke(width = 4f))
                }

                "plancks_constant_hero", "plancks_constant_card" -> {
                    // Photoelectric stopping potential V0 vs frequency ν straight line
                    drawLine(
                        color = Color(0xFF8C9EFF).copy(alpha = 0.6f),
                        start = Offset(width * 0.15f, height * 0.8f),
                        end = Offset(width * 0.85f, height * 0.2f),
                        strokeWidth = 4f
                    )
                    // Sample data points along the line
                    for (i in 1..4) {
                        val px = width * 0.15f + i * (width * 0.7f / 5f)
                        val py = height * 0.8f - i * (height * 0.6f / 5f)
                        drawCircle(color = Color.Cyan, center = Offset(px, py), radius = 6f)
                    }
                }

                else -> {
                    // Subtle geometric grid background
                    val step = 60f
                    var x = 0f
                    while (x < width) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.04f),
                            start = Offset(x, 0f),
                            end = Offset(x, height),
                            strokeWidth = 1f
                        )
                        x += step
                    }
                    val center = Offset(width * 0.8f, height * 0.3f)
                    drawCircle(
                        color = color2.copy(alpha = 0.25f),
                        center = center,
                        radius = 120f,
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
    }
}
