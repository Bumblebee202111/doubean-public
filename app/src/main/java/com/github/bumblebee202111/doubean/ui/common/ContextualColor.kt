package com.github.bumblebee202111.doubean.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.util.parseHexColorOrNull

private const val ACHROMATIC_SATURATION_THRESHOLD = 0.08f
private const val MIN_AA_CONTRAST = 4.5
private val DARK_INK = Color(0xFF0E120D)

enum class HeaderWashIntensity(val lightAlpha: Float, val darkAlpha: Float) {
    Standard(lightAlpha = 0.22f, darkAlpha = 0.26f),
    Subtle(lightAlpha = 0.12f, darkAlpha = 0.16f),
}

@Immutable
data class ContextualColors(
    val wash: Color,
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val onContainer: Color,
)

@Composable
fun rememberContextualColors(
    rawHex: String?,
    washIntensity: HeaderWashIntensity = HeaderWashIntensity.Standard,
    fallbackWashToPrimary: Boolean = false,
): ContextualColors {
    val isDark = DoubeanTheme.isDark
    val colorScheme = MaterialTheme.colorScheme
    return remember(rawHex, washIntensity, fallbackWashToPrimary, isDark, colorScheme) {
        val parsed = parseHexColorOrNull(rawHex)
        val hsl = FloatArray(3)
        if (parsed != null) {
            ColorUtils.colorToHSL(parsed.toArgb(), hsl)
        }

        if (parsed == null || hsl[1] < ACHROMATIC_SATURATION_THRESHOLD) {
            return@remember ContextualColors(
                wash = if (fallbackWashToPrimary) {
                    computeWashColor(colorScheme.primary, isDark, washIntensity)
                } else {
                    Color.Transparent
                },
                accent = colorScheme.primary,
                onAccent = colorScheme.onPrimary,
                container = colorScheme.secondaryContainer,
                onContainer = colorScheme.onSecondaryContainer,
            )
        }

        val hue = hsl[0]
        val sat = hsl[1]
        val wash = computeWashColor(parsed, isDark, washIntensity)

        val (accent, onAccent) = if (isDark) {
            val accentHsl = floatArrayOf(hue, sat.coerceIn(0.28f, 0.65f), 0.78f)
            while (accentHsl[2] < 0.88f &&
                ColorUtils.calculateContrast(
                    DARK_INK.toArgb(),
                    ColorUtils.HSLToColor(accentHsl)
                ) < MIN_AA_CONTRAST
            ) {
                accentHsl[2] = (accentHsl[2] + 0.02f).coerceAtMost(0.88f)
            }
            Color(ColorUtils.HSLToColor(accentHsl)) to DARK_INK
        } else {
            val accentHsl = floatArrayOf(hue, sat.coerceIn(0.28f, 0.65f), 0.36f)
            while (accentHsl[2] > 0.20f &&
                ColorUtils.calculateContrast(
                    Color.White.toArgb(),
                    ColorUtils.HSLToColor(accentHsl)
                ) < MIN_AA_CONTRAST
            ) {
                accentHsl[2] = (accentHsl[2] - 0.02f).coerceAtLeast(0.20f)
            }
            Color(ColorUtils.HSLToColor(accentHsl)) to Color.White
        }

        val (container, onContainer) = if (isDark) {
            val containerArgb = ColorUtils.HSLToColor(
                floatArrayOf(hue, sat.coerceIn(0.22f, 0.42f), 0.23f)
            )
            val onContainerHsl = floatArrayOf(hue, sat.coerceIn(0.28f, 0.58f), 0.86f)
            while (onContainerHsl[2] < 0.94f &&
                ColorUtils.calculateContrast(
                    ColorUtils.HSLToColor(onContainerHsl),
                    containerArgb
                ) < MIN_AA_CONTRAST
            ) {
                onContainerHsl[2] = (onContainerHsl[2] + 0.02f).coerceAtMost(0.94f)
            }
            Color(containerArgb) to Color(ColorUtils.HSLToColor(onContainerHsl))
        } else {
            val containerArgb = ColorUtils.HSLToColor(
                floatArrayOf(hue, sat.coerceIn(0.22f, 0.45f), 0.90f)
            )
            val onContainerHsl = floatArrayOf(hue, sat.coerceIn(0.32f, 0.65f), 0.24f)
            while (onContainerHsl[2] > 0.15f &&
                ColorUtils.calculateContrast(
                    ColorUtils.HSLToColor(onContainerHsl),
                    containerArgb
                ) < MIN_AA_CONTRAST
            ) {
                onContainerHsl[2] = (onContainerHsl[2] - 0.02f).coerceAtLeast(0.15f)
            }
            Color(containerArgb) to Color(ColorUtils.HSLToColor(onContainerHsl))
        }

        ContextualColors(
            wash = wash,
            accent = accent,
            onAccent = onAccent,
            container = container,
            onContainer = onContainer,
        )
    }
}

private fun computeWashColor(
    base: Color,
    isDark: Boolean,
    intensity: HeaderWashIntensity,
): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(base.toArgb(), hsl)
    hsl[1] = hsl[1].coerceAtMost(0.60f)
    hsl[2] = if (isDark) hsl[2].coerceIn(0.35f, 0.60f) else hsl[2].coerceIn(0.42f, 0.72f)
    val alpha = if (isDark) intensity.darkAlpha else intensity.lightAlpha
    return Color(ColorUtils.HSLToColor(hsl)).copy(alpha = alpha)
}

fun Modifier.headerWashBackground(
    washColor: Color,
    surfaceColor: Color,
    fadeFraction: () -> Float,
): Modifier = drawBehind {
    drawRect(surfaceColor)
    val alpha = washColor.alpha * (1f - fadeFraction().coerceIn(0f, 1f))
    if (alpha > 0f) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    washColor.copy(alpha = alpha),
                    washColor.copy(alpha = 0f),
                )
            )
        )
    }
}