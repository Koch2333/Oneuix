package io.github.oneuix.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneUIXTheme
import kotlin.math.roundToInt

/**
 * 滑杆设置项。几何取自实测：
 * 轨道 3dp 高（按下展开 13dp 暂未实现）、滑块直径 13dp（半径 6.5dp）带 2dp 描边、
 * 左右内边距 16dp、数值区宽 36dp。
 *
 * 实测行布局 preference_widget_seekbar_settings：标题行 + 48dp 高的 SeekBar，
 * 标题左侧内边距 12dp、内容顶部 16dp。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    summary: String? = null,
    enabled: Boolean = true,
    valueLabel: ((Float) -> String)? = null,
    /** 亮度滑杆样式：粗轨道 14dp + 滑块 18dp（真机显示页实测），默认是普通 seekbar 样式。 */
    thick: Boolean = false,
) {
    val trackHeight = if (thick) OneUIXTheme.dimensions.thickSliderTrackHeight else OneUIXTheme.dimensions.sliderTrackHeight
    val thumbSize = if (thick) OneUIXTheme.dimensions.thickSliderThumbSize else OneUIXTheme.dimensions.sliderThumbSize
    val dimensions = OneUIXTheme.dimensions
    val colors = OneUIXTheme.colors
    val extras = OneUIXTheme.extras
    fun fractionOf(raw: Float): Float {
        val span = valueRange.endInclusive - valueRange.start
        return if (span == 0f) 0f else ((raw - valueRange.start) / span).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.38f)
            // preference_widget_seekbar_settings.xml: 内容 paddingTop 16dip
            .padding(start = dimensions.rowPaddingStart, end = dimensions.rowPaddingStart, top = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = OneUIXTheme.typography.bodyLarge,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel?.invoke(value) ?: "${(fractionOf(value) * 100).roundToInt()}%",
                style = OneUIXTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = dimensions.sliderValueWidth),
            )
        }
        if (summary != null) {
            Text(summary, style = OneUIXTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (dimensions.sliderPaddingHorizontal - dimensions.rowPaddingStart).coerceAtLeast(0.dp))
                .height(dimensions.sliderTouchHeight),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(dimensions.sliderThumbStroke, colors.primary, CircleShape),
                )
            },
            track = { state ->
                val active = fractionOf(state.value)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(extras.sliderInactiveTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(active)
                            .fillMaxHeight()
                            .background(extras.sliderActiveTrack),
                    )
                }
            },
        )
    }
}