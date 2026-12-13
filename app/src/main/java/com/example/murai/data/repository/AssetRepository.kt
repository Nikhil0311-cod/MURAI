package com.example.murai.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Repository for managing logical image/asset keys and mapping them to drawable resources or placeholders.
 */
class AssetRepository(private val context: Context) {

    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val resIdCache = ConcurrentHashMap<String, Int>()

    /**
     * Resolves a logical asset key (e.g. "voltmeter_calibration_hero", "dielectric_constant_card")
     * to a local drawable resource ID. Returns 0 if no explicit resource is found,
     * signaling the UI to render the procedural scientific placeholder.
     */
    @DrawableRes
    fun getDrawableResId(assetKey: String): Int {
        if (assetKey.isBlank()) return 0
        val resName = assetKey.lowercase().replace("-", "_")
        return resIdCache.getOrPut(resName) {
            context.resources.getIdentifier(resName, "drawable", context.packageName)
        }
    }

    fun getCachedBitmap(assetKey: String, reqWidth: Int, reqHeight: Int): ImageBitmap? {
        return bitmapCache["$assetKey-$reqWidth-$reqHeight"]
    }

    suspend fun preloadImageBitmap(
        assetKey: String,
        reqWidth: Int,
        reqHeight: Int
    ): ImageBitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "$assetKey-$reqWidth-$reqHeight"
        bitmapCache[cacheKey]?.let { return@withContext it }

        val resId = getDrawableResId(assetKey)
        if (resId == 0) return@withContext null

        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, options)
            var inSampleSize = 1
            val (height, width) = options.outHeight to options.outWidth
            if (height > reqHeight || width > reqWidth) {
                val halfH = height / 2
                val halfW = width / 2
                while (halfH / inSampleSize >= reqHeight && halfW / inSampleSize >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            options.inSampleSize = inSampleSize
            options.inJustDecodeBounds = false
            options.inPreferredConfig = Bitmap.Config.RGB_565

            val bmp = BitmapFactory.decodeResource(context.resources, resId, options)
            bmp?.prepareToDraw()
            val imageBmp = bmp?.asImageBitmap()
            if (imageBmp != null) {
                bitmapCache[cacheKey] = imageBmp
            }
            imageBmp
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns predefined gradient color pairs for procedural placeholders based on asset key.
     */
    fun getPlaceholderGradientColors(assetKey: String): Pair<Long, Long> {
        return when (assetKey.lowercase()) {
            "voltmeter_calibration_hero", "voltmeter_calibration_card" -> Pair(0xFF7C2D12, 0xFFD97706) // Deep Amber to Gold
            "dielectric_constant_hero", "dielectric_constant_card" -> Pair(0xFF1E3A8A, 0xFF0284C7)     // Deep Blue to Electric Cyan
            "magnetic_susceptibility_hero", "magnetic_susceptibility_card" -> Pair(0xFF4C1D95, 0xFF8B5CF6) // Deep Violet to Purple
            "particle_size_hero", "particle_size_card" -> Pair(0xFF831843, 0xFFDB2777)                 // Rose Red to Crimson
            "distance_plot_ldr_hero", "distance_plot_ldr_card" -> Pair(0xFF065F46, 0xFF10B981)         // Forest Green to Emerald
            "plancks_constant_hero", "plancks_constant_card" -> Pair(0xFF312E81, 0xFF6366F1)             // Indigo to Violet
            "formulas_card" -> Pair(0xFF1E293B, 0xFF0EA5E9)                                             // Slate to Sky Blue
            "constants_card" -> Pair(0xFF1C1917, 0xFFF59E0B)                                            // Warm Charcoal to Amber
            "units_card" -> Pair(0xFF14532D, 0xFF10B981)                                               // Forest to Emerald
            "error_analysis_card" -> Pair(0xFF701A75, 0xFFEC4899)                                      // Fuchsia to Pink
            "graphs_card" -> Pair(0xFF0F172A, 0xFF38BDF8)                                               // Dark Slate to Ice Blue
            "concepts_card" -> Pair(0xFF365314, 0xFF84CC16)                                             // Lime Forest to Lime
            else -> Pair(0xFF0F172A, 0xFF3B82F6)                                                       // Default Dark Slate to Royal Blue
        }
    }
}
