package io.github.oneuix.compose.theme

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 尺寸规格锁定测试。每个断言对应一条实测资源（One UI 8 / Android 16 系统应用解包），
 * 出处见 docs/design-tokens.md；改动这些值等于改变对外承诺的视觉基线。
 */
class MetricTest {
    private val dimensions = OneUIXDimensions()

    @Test fun preferenceRowMetrics() {
        assertEquals(56.dp, dimensions.rowMinHeight)          // sesl_list_preferred_item_height_small
        assertEquals(12.dp, dimensions.rowPaddingStart)        // sesl_list_item_padding_horizontal
        assertEquals(2.dp, dimensions.rowPaddingEnd)           // sesl_list_item_padding_end
        assertEquals(14.dp, dimensions.rowPaddingVertical)     // sesl_preference_item_padding_vertical
        assertEquals(36.dp, dimensions.iconSize)               // sesl_preference_item_icon_size
        assertEquals(56.dp, dimensions.iconFrameMinWidth)      // sesl_preference.xml icon_frame minWidth
        assertEquals(9.dp, dimensions.iconEndPadding)          // sesl_list_image_end_padding
        assertEquals(6.dp, dimensions.widgetPaddingStart)      // sesl_list_widget_start_padding
        assertEquals(14.dp, dimensions.widgetPaddingEnd)       // sesl_list_widget_end_padding
    }

    @Test fun sectionHeaderAndDividerMetrics() {
        assertEquals(13.dp, dimensions.sectionHeaderPaddingTop)     // sesl_list_subheader_padding_top
        assertEquals(5.dp, dimensions.sectionHeaderPaddingBottom)   // sesl_list_subheader_padding_bottom
        assertEquals(20.dp, dimensions.sectionHeaderMinHeight)      // sesl_list_subheader_min_height
        assertEquals(10.dp, dimensions.dividerInset)                // sesl_list_divider_inset
        assertEquals(1.dp, dimensions.dividerThickness)             // sesl_list_divider_height
    }

    @Test fun shapeAndControlMetrics() {
        assertEquals(26.dp, dimensions.groupCornerRadius)      // sesl_rounded_corner_radius
        assertEquals(18.dp, dimensions.buttonCornerRadius)     // sesl_button_corner_radius
        assertEquals(72.dp, dimensions.switchBarMinHeight)     // settingslib_min_switch_bar_height
        assertEquals(20.dp, dimensions.switchBarPadding)       // settingslib_switchbar_padding_left
        assertEquals(16.dp, dimensions.switchBarMargin)        // settingslib_switchbar_margin
        assertEquals(24.dp, dimensions.switchBarTitleMargin)   // settingslib_switch_title_margin
        assertEquals(28.dp, dimensions.switchBarCornerRadius)  // settingslib_switch_bar_radius
    }

    @Test fun sliderMetrics() {
        assertEquals(3.dp, dimensions.sliderTrackHeight)       // sesl_seekbar_track_height
        assertEquals(13.dp, dimensions.sliderThumbSize)        // sesl_seekbar_thumb_radius * 2
        assertEquals(2.dp, dimensions.sliderThumbStroke)       // sesl_seekbar_thumb_stroke
        assertEquals(16.dp, dimensions.sliderPaddingHorizontal)// sesl_seekbar_padding_horizontal
        assertEquals(36.dp, dimensions.sliderValueWidth)       // sesl_preference_seekbar_value_width
    }
}