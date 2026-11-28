/*
 * Kanade for Android
 * Engineering Foundation: Velune (Nikhil Vishwakarma) - GPL-3.0
 */

package com.nikhil.yt.ui.theme

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.LinkedHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Kanade Ambient Color Extraction Engine.
 * 
 * Adapts the Kanade Windows `artcolor.ts` reference algorithm for Android:
 * - Samples artwork to 32x32 pixel grid
 * - Uses 3-bit per channel histogram scoring: score = sat * (1 - |max - 0.65|)
 * - Discards near-black, near-white, and muddy low-saturation (< 0.15) tones
 * - Fallbacks cleanly to Kanade warm orange (#EA580C) on monochrome artwork
 * - Normalizes perceived brightness to 0.65 for dark-mode readability and high contrast
 * - In-memory LRU caching to eliminate redundant bitmap decodes during track navigation
 */
object PlayerColorExtractor {

    private const val CACHE_SIZE = 128
    private const val ART_SAMPLE_SIZE = 32
    private const val TARGET_DARK_BRIGHTNESS = 0.65f
    private const val TARGET_LIGHT_BRIGHTNESS = 0.39f
    private const val S_MIN = 0.45f
    private const val S_MAX = 0.85f

    private val colorCache = object : LinkedHashMap<String, List<Color>>(CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Color>>?): Boolean {
            return size > CACHE_SIZE
        }
    }

    @Synchronized
    fun getCachedColors(key: String): List<Color>? = colorCache[key]

    @Synchronized
    fun putCachedColors(key: String, colors: List<Color>) {
        colorCache[key] = colors
    }

    /**
     * Extracts Kanade's signature dominant artwork accent using the artcolor.ts algorithm.
     * Returns null if artwork has no distinct hue (monochrome/grayscale cover), prompting fallback.
     */
    fun extractKanadeAccent(bitmap: Bitmap, isDark: Boolean = true): Color? {
        val scaled = if (bitmap.width != ART_SAMPLE_SIZE || bitmap.height != ART_SAMPLE_SIZE) {
            Bitmap.createScaledBitmap(bitmap, ART_SAMPLE_SIZE, ART_SAMPLE_SIZE, true)
        } else {
            bitmap
        }

        val pixels = IntArray(ART_SAMPLE_SIZE * ART_SAMPLE_SIZE)
        scaled.getPixels(pixels, 0, ART_SAMPLE_SIZE, 0, 0, ART_SAMPLE_SIZE, ART_SAMPLE_SIZE)
        if (scaled != bitmap && !scaled.isRecycled) {
            scaled.recycle()
        }

        class Bucket(var n: Int = 0, var r: Long = 0, var g: Long = 0, var b: Long = 0, var score: Float = 0f)

        val buckets = HashMap<Int, Bucket>()

        for (pixel in pixels) {
            val a = (pixel ushr 24) and 0xFF
            if (a < 128) continue

            val r = (pixel ushr 16) and 0xFF
            val g = (pixel ushr 8) and 0xFF
            val b = pixel and 0xFF

            val rNorm = r / 255f
            val gNorm = g / 255f
            val bNorm = b / 255f

            val maxVal = max(rNorm, max(gNorm, bNorm))
            val minVal = min(rNorm, min(gNorm, bNorm))
            val sat = if (maxVal > 0f) (maxVal - minVal) / maxVal else 0f

            // Kanade artcolor scoring: favors saturated, mid-value tones
            val score = sat * (1f - abs(maxVal - 0.65f))

            // 3-bit per channel quantization key (9-bit integer: 0..511)
            val key = ((r ushr 5) shl 6) or ((g ushr 5) shl 3) or (b ushr 5)
            val bucket = buckets.getOrPut(key) { Bucket() }
            bucket.n++
            bucket.r += r
            bucket.g += g
            bucket.b += b
            bucket.score += score
        }

        var best: Bucket? = null
        for (bucket in buckets.values) {
            if (best == null || bucket.score > best.score) {
                best = bucket
            }
        }

        if (best == null || best.n == 0) return null

        val avgR = (best.r / best.n).toInt().coerceIn(0, 255)
        val avgG = (best.g / best.n).toInt().coerceIn(0, 255)
        val avgB = (best.b / best.n).toInt().coerceIn(0, 255)

        val hsv = FloatArray(3)
        android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)

        // Greyscale cover: leave fallback color intact
        if (hsv[1] < 0.15f) return null

        // Pull to target perceived brightness for high contrast
        return normalizeAccent(hsv, isDark)
    }

    /**
     * Normalizes an HSV color to the target perceived brightness for optimal UI contrast.
     */
    private fun normalizeAccent(hsv: FloatArray, isDark: Boolean): Color {
        val target = if (isDark) TARGET_DARK_BRIGHTNESS else TARGET_LIGHT_BRIGHTNESS
        var s = hsv[1].coerceIn(S_MIN, S_MAX)

        fun at(testS: Float, testV: Float): Float {
            val colorInt = android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], testS, testV))
            val r = (colorInt ushr 16) and 0xFF
            val g = (colorInt ushr 8) and 0xFF
            val b = colorInt and 0xFF
            // Perceived luminance
            return sqrt(0.299f * r * r + 0.587f * g * g + 0.114f * b * b) / 255f
        }

        if (at(s, 1f) < target) {
            var lo = 0f
            var hi = s
            for (i in 0 until 12) {
                val mid = (lo + hi) / 2f
                if (at(mid, 1f) < target) hi = mid else lo = mid
            }
            s = lo
        }

        val full = at(s, 1f)
        val v = if (full > 0f) (target / full).coerceIn(0.35f, 1f) else 1f

        return Color(android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], s, v)))
    }

    /**
     * Extracts full palette of ambient colors directly from a Bitmap.
     */
    suspend fun extractColorsFromBitmap(
        bitmap: Bitmap,
        cacheKey: String? = null,
        fallbackColor: Int = DefaultThemeColor.toArgb()
    ): List<Color> = withContext(Dispatchers.Default) {
        if (cacheKey != null) {
            getCachedColors(cacheKey)?.let { return@withContext it }
        }

        val accent = extractKanadeAccent(bitmap, isDark = true)
        val fallback = Color(fallbackColor).takeUnless { isNearGray(it) } ?: DefaultThemeColor
        val primary = accent ?: fallback

        val colors = mutableListOf<Color>()
        colors.add(primary)

        // Generate complementary and ambient tones
        val comp1 = tuneColorForMesh(
            hueShift(primary, 32f),
            saturationMin = 0.55f,
            saturationBoost = 1.05f,
            valueTarget = 0.72f,
            valueMin = 0.40f,
            valueMax = 0.85f
        )
        colors.add(comp1)

        val comp2 = tuneColorForMesh(
            hueShift(primary, -28f),
            saturationMin = 0.50f,
            saturationBoost = 1.02f,
            valueTarget = 0.60f,
            valueMin = 0.35f,
            valueMax = 0.78f
        )
        colors.add(comp2)

        // Deep shadow tone for smooth vignette into dark background (#0A0A0C)
        val deepAmbient = primary.copy(
            red = (primary.red * 0.22f).coerceAtLeast(0.04f),
            green = (primary.green * 0.22f).coerceAtLeast(0.04f),
            blue = (primary.blue * 0.22f).coerceAtLeast(0.05f)
        )
        colors.add(deepAmbient)

        // Subtle highlight tone
        val highlight = tuneColorForMesh(
            hueShift(primary, 15f),
            saturationMin = 0.45f,
            saturationBoost = 1.0f,
            valueTarget = 0.82f,
            valueMin = 0.50f,
            valueMax = 0.90f
        )
        colors.add(highlight)

        val result = colors.toList()
        if (cacheKey != null) {
            putCachedColors(cacheKey, result)
        }
        return@withContext result
    }

    /**
     * Extracts colors from a palette and creates a gradient (backward compatible).
     */
    suspend fun extractGradientColors(
        palette: Palette,
        fallbackColor: Int
    ): List<Color> = withContext(Dispatchers.Default) {
        // Score swatches using Kanade artcolor weighting: sat * (1 - |val - 0.65|) * population
        val scoredSwatches = palette.swatches
            .filter { it.population > 0 }
            .map { swatch ->
                val hsv = FloatArray(3)
                android.graphics.Color.colorToHSV(swatch.rgb, hsv)
                val sat = hsv[1]
                val v = hsv[2]
                val score = if (sat >= 0.15f) {
                    sat * (1f - abs(v - 0.65f)) * swatch.population
                } else {
                    0f
                }
                swatch to score
            }
            .sortedByDescending { it.second }

        val availableColors = mutableListOf<Color>()

        for ((swatch, score) in scoredSwatches) {
            if (score <= 0f) continue
            val color = Color(swatch.rgb)
            if (!isSimilarToAny(color, availableColors)) {
                availableColors.add(enhanceColorVividness(color, 1.25f))
            }
            if (availableColors.size >= 4) break
        }

        val fallbackSeed = Color(fallbackColor).takeUnless { isNearGray(it) } ?: DefaultThemeColor
        val seed = availableColors.firstOrNull() ?: fallbackSeed

        val targets = listOf(30f, -30f, 60f, -60f, 120f)
        val valueTargets = floatArrayOf(0.80f, 0.68f, 0.60f, 0.85f, 0.72f)

        var targetIndex = 0
        while (availableColors.size < 6) {
            val baseColor = availableColors.getOrElse(targetIndex % availableColors.size) { seed }
            val hueShiftDegrees = targets[targetIndex % targets.size]
            val valueTarget = valueTargets[availableColors.size % valueTargets.size]
            val derived = tuneColorForMesh(
                hueShift(baseColor, hueShiftDegrees),
                saturationMin = 0.58f,
                saturationBoost = 1.05f,
                valueTarget = valueTarget,
                valueMin = 0.38f,
                valueMax = 0.88f
            )
            if (!isSimilarToAny(derived, availableColors)) {
                availableColors.add(derived)
            }
            targetIndex++
            if (targetIndex > 30) break
        }

        if (availableColors.isEmpty()) {
            availableColors.add(tuneColorForMesh(fallbackSeed, 0.60f, 1.05f, 0.75f, 0.38f, 0.88f))
        }

        return@withContext availableColors
    }

    private fun enhanceColorVividness(color: Color, saturationFactor: Float = 1.3f): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        hsv[1] = (hsv[1] * saturationFactor).coerceIn(0.50f, 1.0f)
        hsv[2] = (hsv[2] * 0.95f + 0.65f * 0.05f).coerceIn(0.40f, 0.85f)
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    private fun isSimilarColor(color1: Color?, color2: Color?): Boolean {
        if (color1 == null || color2 == null) return false
        val hsv1 = FloatArray(3)
        val hsv2 = FloatArray(3)
        android.graphics.Color.colorToHSV(color1.toArgb(), hsv1)
        android.graphics.Color.colorToHSV(color2.toArgb(), hsv2)

        val hueDiffRaw = abs(hsv1[0] - hsv2[0])
        val hueDiff = min(hueDiffRaw, 360f - hueDiffRaw)
        val satDiff = abs(hsv1[1] - hsv2[1])
        val valueDiff = abs(hsv1[2] - hsv2[2])
        return hueDiff < 14f && satDiff < 0.14f && valueDiff < 0.14f
    }

    private fun isSimilarToAny(color: Color, colors: List<Color>): Boolean {
        return colors.any { isSimilarColor(color, it) }
    }

    private fun hueShift(color: Color, degrees: Float): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        hsv[0] = ((hsv[0] + degrees) % 360f + 360f) % 360f
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    private fun tuneColorForMesh(
        color: Color,
        saturationMin: Float,
        saturationBoost: Float,
        valueTarget: Float,
        valueMin: Float,
        valueMax: Float,
    ): Color {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        hsv[1] = (max(hsv[1], saturationMin) * saturationBoost).coerceIn(0f, 1f)
        hsv[2] = (hsv[2] * 0.85f + valueTarget * 0.15f).coerceIn(valueMin, valueMax)
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

    private fun isNearGray(color: Color): Boolean {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        return hsv[1] < 0.12f || hsv[2] < 0.10f
    }

    object Config {
        const val MAX_COLOR_COUNT = 32
        const val BITMAP_AREA = 8000
        const val IMAGE_SIZE = 200
    }
}
