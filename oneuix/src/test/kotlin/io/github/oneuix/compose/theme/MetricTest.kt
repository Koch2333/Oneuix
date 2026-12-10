package io.github.oneuix.compose.theme

import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixProgressSize
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 尺寸规格锁定测试。每个断言对应一条实测资源（One UI 8 / Android 16 系统应用解包），
 * 截图校准覆盖项见 docs/screenshot-alignment.md；资源默认值不等于最终运行布局。
 */
class MetricTest {
    private val dimensions = OneuixDimensions()

    @Test fun preferenceRowMetrics() {
        assertEquals(56.dp, dimensions.rowMinHeight)          // sesl_list_preferred_item_height_small
        assertEquals(18.dp, dimensions.rowPaddingStart)
        assertEquals(18.dp, dimensions.rowPaddingEnd)
        assertEquals(14.dp, dimensions.rowPaddingVertical)     // sesl_preference_item_padding_vertical
        assertEquals(28.dp, dimensions.iconSize)
        assertEquals(44.dp, dimensions.iconFrameMinWidth)
        assertEquals(9.dp, dimensions.iconEndPadding)          // sesl_list_image_end_padding
        assertEquals(4.dp, dimensions.widgetPaddingStart)
        assertEquals(4.dp, dimensions.widgetPaddingEnd)
        assertEquals(32.dp, dimensions.radioSize)              // sec_widget_list_with_checkbox_size
    }

    @Test fun sectionHeaderAndDividerMetrics() {
        assertEquals(13.dp, dimensions.sectionHeaderPaddingTop)     // sesl_list_subheader_padding_top
        assertEquals(5.dp, dimensions.sectionHeaderPaddingBottom)   // sesl_list_subheader_padding_bottom
        assertEquals(20.dp, dimensions.sectionHeaderMinHeight)      // sesl_list_subheader_min_height
        assertEquals(16.dp, dimensions.dividerInset)
        assertEquals(0.5.dp, dimensions.dividerThickness)
    }

    @Test fun shapeAndControlMetrics() {
        assertEquals(28.dp, dimensions.groupCornerRadius)      // homepage_preference_corner_radius
        assertEquals(26.dp, dimensions.cardCornerRadius)       // sesl_rounded_corner_radius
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
        assertEquals(48.dp, dimensions.sliderTouchHeight)      // preference_widget_seekbar_settings SeekBar 高度
    }

    @Test fun roundButtonMetrics() {
        assertEquals(26.dp, dimensions.roundButtonCornerRadius)  // sec_widget_round_button_bg_radius
        assertEquals(52.dp, dimensions.roundButtonMinHeight)     // sec_widget_round_button_min_height
        assertEquals(16.dp, dimensions.roundButtonPaddingHorizontal) // sec_widget_round_button_padding_start_end
        assertEquals(16.dp, dimensions.actionButtonsPaddingTop)  // sec_widget_two_button_padding_top
        assertEquals(24.dp, dimensions.actionButtonsPaddingBottom)// sec_widget_two_button_padding_bottom
        assertEquals(16.dp, dimensions.actionButtonsSpacing)     // sec_two_action_buttons 中间 Space 16dip
    }

    @Test fun bannerAndFooterMetrics() {
        assertEquals(28.dp, dimensions.bannerCornerRadius)       // settingslib_card_background corners
        assertEquals(20.dp, dimensions.bannerPaddingHorizontal)  // Banner.Preference.SettingsLib paddingStart/End
        assertEquals(20.dp, dimensions.bannerPaddingTop)         // Banner.Preference.SettingsLib paddingTop
        assertEquals(8.dp, dimensions.bannerPaddingBottom)       // Banner.Preference.SettingsLib paddingBottom
        assertEquals(24.dp, dimensions.bannerIconSize)           // settingslib_banner_message banner_icon
        assertEquals(58.5.dp, dimensions.footerMinHeight)        // sesl_list_preferred_item_height
        assertEquals(16.dp, dimensions.footerTextPaddingTop)    // preference_footer.xml 标题 paddingTop
        assertEquals(8.dp, dimensions.footerTextPaddingBottom)  // preference_footer.xml 标题 paddingBottom
    }

    @Test fun switchMetrics() {
        assertEquals(35.dp, dimensions.switchWidth)        // sesl_switch_width / sesl_switch_track_off.xml size
        assertEquals(20.dp, dimensions.switchTrackHeight)  // sesl_switch_track_off.xml size height
        assertEquals(16.dp, dimensions.switchThumbSize)
        assertEquals(2.dp, dimensions.switchThumbStroke)   // sesl_switch_thumb_on.xml stroke
    }

    @Test fun appBarMetrics() {
        assertEquals(64.dp, dimensions.appBarCollapsedHeight)  // sesl_action_bar_default_height
        assertEquals(179.dp, dimensions.appBarExpandedHeight)  // settingslib_toolbar_layout_height
        assertEquals(8.dp, dimensions.appBarTopPadding)       // sesl_action_bar_top_padding
        assertEquals(28.dp, dimensions.appBarTitleStartInset)  // sesl_action_bar_content_inset
        assertEquals(34f, dimensions.appBarExpandedTitleSize.value, 0.01f)  // sesl_appbar_extended_title_text_size
        assertEquals(20f, dimensions.appBarCollapsedTitleSize.value, 0.01f) // CollapsingToolbarTitle.Collapsed
        assertEquals(24.dp, dimensions.appBarTitleMarginHorizontal)          // expanded_title_margin_start/end
        assertEquals(24.dp, dimensions.appBarSearchActionMarginEnd)          // avatar_margin_end
        assertEquals(16.dp, dimensions.appBarSearchActionBottomMargin)       // search_bar_margin
        assertEquals(32.dp, dimensions.appBarExpandedTitleBottomMargin)      // expanded_title_margin_bottom
        assertEquals(20.dp, dimensions.appBarCollapsedTitleBottomMargin)     // (64-24)/2，收起标题垂直居中
        assertEquals(137.dp, dimensions.appBarScrimHeightTrigger)            // settingslib_scrim_visible_height_trigger
    }

    @Test fun progressMetrics() {
        assertEquals(4.dp, dimensions.progressBarHeight)     // sesl_progress_bar_height
        assertEquals(21.dp, dimensions.progressBarMinHeight) // sesl_progress_bar_min_height
        assertEquals(24.dp, OneuixProgressSize.Small.diameter)      // sesl_progress_circle_size
        assertEquals(3.5.dp, OneuixProgressSize.Small.strokeWidth)  // sesl_progress_circle_thickness
        assertEquals(16.dp, OneuixProgressSize.SmallTitle.diameter) // sesl_progress_bar_size_small_title
        assertEquals(60.dp, OneuixProgressSize.Large.diameter)      // sesl_progress_bar_size_large
        assertEquals(75.dp, OneuixProgressSize.XLarge.diameter)     // sesl_progress_bar_size_xlarge
    }
}
