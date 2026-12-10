package io.github.oneuix.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * One UI 滑杆（SeslSeekBar）。普通样式：轨道 3dp（sesl_seekbar_track_height）、滑块 13dp 带 2dp 主色描边；
 * [thick] 为亮度/音量样式：轨道 14dp、滑块 18dp（One UI 8 真机显示页实测）。触控高度 48dp。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun OneuixSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    thick: Boolean = false,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val dimensions = OneuixTheme.dimensions
    val colors = OneuixTheme.colors
    val extras = OneuixTheme.extras
    val trackHeight = if (thick) dimensions.thickSliderTrackHeight else dimensions.sliderTrackHeight
    val thumbSize = if (thick) dimensions.thickSliderThumbSize else dimensions.sliderThumbSize
    fun fractionOf(raw: Float): Float {
        val span = valueRange.endInclusive - valueRange.start
        return if (span == 0f) 0f else ((raw - valueRange.start) / span).coerceIn(0f, 1f)
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensions.sliderTouchHeight)
            .alpha(if (enabled) 1f else 0.38f),
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        thumb = {
            Box(
                Modifier
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(dimensions.sliderThumbStroke, colors.primary, CircleShape),
            )
        },
        track = { state ->
            val active = fractionOf(state.value)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(extras.sliderInactiveTrack),
            ) {
                Box(Modifier.fillMaxWidth(active).fillMaxHeight().background(extras.sliderActiveTrack))
            }
        },
    )
}
