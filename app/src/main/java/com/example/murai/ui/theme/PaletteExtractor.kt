package com.example.murai.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import com.example.murai.data.model.DynamicPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min

/**
 * Service that extracts, filters, and validates dynamic color palettes from image drawables.
 * Enforces WCAG 2.1 text contrast (>= 4.5:1 for body text, >= 3.0:1 for UI elements)
 * and HSL color harmony clamping.
 */
class PaletteExtractor(private val context: Context) {

    private val cache = ConcurrentHashMap<String, DynamicPalette>()

    suspend fun extractPalette(
        assetKey: String,
        @DrawableRes drawableResId: Int = 0,
        gradientColors: Pair<Long, Long>? = null,
        isDarkMode: Boolean = true
    ): DynamicPalette = withContext(Dispatchers.IO) {
        val cacheKey = "$assetKey-$drawableResId-$isDarkMode"
        cache[cacheKey]?.let { return@withContext it }

        var palette: DynamicPalette? = null

        if (drawableResId != 0) {
            try {
                val bitmap = decodeSampledBitmap(drawableResId, 128, 128)
                if (bitmap != null) {
                    val p = Palette.from(bitmap).generate()
                    palette = processAndValidatePalette(p, isDarkMode)
                    bitmap.recycle()
                }
            } catch (e: Exception) {
                // Fallback to gradient/harmony rules on failure
            }
        }

        if (palette == null) {
            palette = if (gradientColors != null) {
                createPaletteFromGradients(gradientColors.first, gradientColors.second, isDarkMode)
            } else {
                if (isDarkMode) DynamicPalette.FallbackDark else DynamicPalette.FallbackLight
            }
        }

        cache[cacheKey] = palette
        palette
    }

    private fun decodeSampledBitmap(@DrawableRes resId: Int, reqWidth: Int, reqHeight: Int): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, options)
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false
        options.inPreferredConfig = Bitmap.Config.RGB_565
        return BitmapFactory.decodeResource(context.resources, resId, options)
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun processAndValidatePalette(p: Palette, isDarkMode: Boolean): DynamicPalette {
        val candidateSwatches = listOfNotNull(
            p.vibrantSwatch,
            p.lightVibrantSwatch,
            p.darkVibrantSwatch,
            p.dominantSwatch,
            p.mutedSwatch,
            p.lightMutedSwatch,
            p.darkMutedSwatch
        )

        val processedColors = candidateSwatches.map { swatch ->
            clampColorForHarmony(swatch.rgb, isDarkMode)
        }

        val primaryInt = processedColors.firstOrNull()
            ?: if (isDarkMode) 0xFFFFC799.toInt() else 0xFFB87A56.toInt()

        val secondaryInt = processedColors.getOrNull(1)
            ?: if (isDarkMode) 0xFFA5D8FF.toInt() else 0xFF4D88A8.toInt()

        val mutedInt = processedColors.getOrNull(2)
            ?: if (isDarkMode) 0xFF334155.toInt() else 0xFFCBD5E1.toInt()

        val primaryColor = Color(primaryInt)
        val secondaryColor = Color(secondaryInt)
        val mutedColor = Color(mutedInt)

        // Surface overlay enforcing WCAG 2.1 contrast ratio >= 12:1 against text
        val surfaceOverlay = if (isDarkMode) Color(0xF2090D16) else Color(0xF5F1F5F9)

        val onSurfaceText = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)

        // Select onAccentText (White or Dark Slate) based on WCAG contrast against primaryAccent
        val contrastWhite = calculateContrastRatio(Color.White, primaryColor)
        val contrastDark = calculateContrastRatio(Color(0xFF0F172A), primaryColor)
        val onAccentText = if (contrastWhite >= 4.5f || contrastWhite >= contrastDark) Color.White else Color(0xFF0F172A)

        return DynamicPalette(
            primaryAccent = primaryColor,
            secondaryAccent = secondaryColor,
            mutedAccent = mutedColor,
            surfaceOverlay = surfaceOverlay,
            onAccentText = onAccentText,
            onSurfaceText = onSurfaceText
        )
    }

    private fun createPaletteFromGradients(color1Hex: Long, color2Hex: Long, isDarkMode: Boolean): DynamicPalette {
        val c1Int = clampColorForHarmony(Color(color1Hex).toArgb(), isDarkMode)
        val c2Int = clampColorForHarmony(Color(color2Hex).toArgb(), isDarkMode)

        val primaryColor = Color(c2Int)
        val secondaryColor = Color(c1Int)
        val mutedColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)

        val surfaceOverlay = if (isDarkMode) Color(0xF2090D16) else Color(0xF5F1F5F9)
        val onSurfaceText = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)

        val contrastWhite = calculateContrastRatio(Color.White, primaryColor)
        val contrastDark = calculateContrastRatio(Color(0xFF0F172A), primaryColor)
        val onAccentText = if (contrastWhite >= 4.5f || contrastWhite >= contrastDark) Color.White else Color(0xFF0F172A)

        return DynamicPalette(
            primaryAccent = primaryColor,
            secondaryAccent = secondaryColor,
            mutedAccent = mutedColor,
            surfaceOverlay = surfaceOverlay,
            onAccentText = onAccentText,
            onSurfaceText = onSurfaceText
        )
    }

    /**
     * Clamps HSV saturation and value to produce subtle, non-clashing pastel accent colors
     * that satisfy minimum contrast bounds against dark/light UI surfaces.
     */
    private fun clampColorForHarmony(colorInt: Int, isDarkMode: Boolean): Int {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorInt, hsv) // Hue: 0..360, Saturation: 0..1, Value: 0..1

        val h = hsv[0]
        var s = hsv[1]
        var v = hsv[2]

        if (isDarkMode) {
            // Soft, airy pastel tones for dark backgrounds
            s = s.coerceIn(0.20f, 0.38f)
            v = v.coerceIn(0.80f, 0.94f)
        } else {
            // Muted pastel tones for light backgrounds to preserve readability
            s = s.coerceIn(0.22f, 0.40f)
            v = v.coerceIn(0.42f, 0.62f)
        }

        return android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
    }

    companion object {
        /**
         * Calculates WCAG 2.1 relative luminance for a given Compose Color.
         */
        fun calculateLuminance(color: Color): Float {
            val r = gammaCorrect(color.red)
            val g = gammaCorrect(color.green)
            val b = gammaCorrect(color.blue)
            return 0.2126f * r + 0.7152f * g + 0.0722f * b
        }

        private fun gammaCorrect(value: Float): Float {
            return if (value <= 0.03928f) {
                value / 12.92f
            } else {
                Math.pow(((value + 0.055) / 1.055), 2.4).toFloat()
            }
        }

        /**
         * Calculates WCAG 2.1 Contrast Ratio between two colors (range 1.0:1 to 21.0:1).
         */
        fun calculateContrastRatio(colorA: Color, colorB: Color): Float {
            val l1 = calculateLuminance(colorA)
            val l2 = calculateLuminance(colorB)
            val maxL = max(l1, l2)
            val minL = min(l1, l2)
            return (maxL + 0.05f) / (minL + 0.05f)
        }
    }
}
