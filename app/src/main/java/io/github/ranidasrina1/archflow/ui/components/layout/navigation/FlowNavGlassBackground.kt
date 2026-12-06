package io.github.ranidasrina1.archflow.ui.components.layout.navigation

import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import io.github.ranidasrina1.archflow.data.local.NavBarBackgroundStyle

/** Whether the real glass shader is available on this device. */
val isFlowNavGlassSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

private val isShaderGlassSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * The backdrop for the navigation bar. [NavBarBackgroundStyle.THEME] returns [this] untouched; the
 * blur styles paint a Haze blur and the glass style paints a specular glass layer, both clipped to
 * [shape]. The caller makes the bar's own container transparent so this shows through.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun Modifier.flowNavGlass(
    hazeState: HazeState,
    style: NavBarBackgroundStyle,
    shape: RoundedCornerShape,
): Modifier {
    if (style == NavBarBackgroundStyle.THEME) return this

    val colorScheme = MaterialTheme.colorScheme
    val surfaceColor = colorScheme.surfaceContainerHigh
    val isDarkSurface = colorScheme.surface.luminance() < colorScheme.onSurface.luminance()
    val hazeInput = remember(hazeState) { HazeInput.Sources(hazeState) }

    if (style == NavBarBackgroundStyle.BLUR || style == NavBarBackgroundStyle.ACRYLIC) {
        val acrylic = style == NavBarBackgroundStyle.ACRYLIC
        val blurStyle =
            remember(acrylic, surfaceColor) {
                HazeBlurStyle {
                    backgroundColor(surfaceColor)
                    blurRadius(if (acrylic) 32.dp else 8.dp)
                    noiseFactor(if (acrylic) 0.12f else 0f)
                    colorEffects(
                        listOf(
                            HazeColorEffect.tint(surfaceColor.copy(alpha = if (acrylic) 0.72f else 0.62f)),
                        ),
                    )
                    fallbackColorEffect(HazeColorEffect.tint(surfaceColor))
                }
            }
        return clip(shape).hazeBlur(input = hazeInput, style = blurStyle, expandLayerBounds = true)
    }

    if (!isFlowNavGlassSupported) {
        return frostedGlass(hazeInput, shape, surfaceColor, isDarkSurface)
    }
    if (!isShaderGlassSupported) {
        return frostedGlass(hazeInput, shape, surfaceColor, isDarkSurface)
    }

    val glassStyle =
        remember(shape, surfaceColor, isDarkSurface) {
            GlassStyle.clear.then {
                shape(shape)
                backgroundColor(surfaceColor)
                tint(surfaceColor.copy(alpha = if (isDarkSurface) 0.2f else 0.16f))
                whitePoint(if (isDarkSurface) -0.08f else 0.08f)
                contrast(0f)
                chromaMultiplier(1f)
                specularIntensity(0.32f)
                edgeShadow(Color.Black.copy(alpha = 0.06f))
                ambientResponse(0.12f)
            }
        }
    return clip(shape).hazeGlass(
        input = hazeInput,
        style = glassStyle,
        performanceMode = HazePerformanceMode.Default,
        expandLayerBounds = true,
    )
}

@Composable
private fun frostedGlass(
    hazeInput: HazeInput,
    shape: RoundedCornerShape,
    surfaceColor: Color,
    isDarkSurface: Boolean,
): Modifier {
    val blurStyle =
        remember(surfaceColor, isDarkSurface) {
            HazeBlurStyle {
                backgroundColor(surfaceColor)
                blurRadius(20.dp)
                noiseFactor(0f)
                colorEffects(
                    listOf(
                        HazeColorEffect.tint(surfaceColor.copy(alpha = if (isDarkSurface) 0.42f else 0.36f)),
                    ),
                )
                fallbackColorEffect(HazeColorEffect.tint(surfaceColor))
            }
        }
    val rimBrush =
        remember(isDarkSurface) {
            Brush.linearGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = if (isDarkSurface) 0.22f else 0.5f),
                        Color.White.copy(alpha = 0.04f),
                        Color.White.copy(alpha = if (isDarkSurface) 0.1f else 0.24f),
                    ),
            )
        }
    return Modifier.clip(shape)
        .hazeBlur(input = hazeInput, style = blurStyle, expandLayerBounds = true)
        .border(width = 1.dp, brush = rimBrush, shape = shape)
}

/** Draws the glass backdrop behind [content] and clips it to [shape]. */
@Composable
fun FlowNavGlassSurface(
    hazeState: HazeState,
    style: NavBarBackgroundStyle,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.then(Modifier.flowNavGlass(hazeState, style, shape))) { content() }
}
