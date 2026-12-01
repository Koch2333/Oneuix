package io.github.oneuix.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Token 出处：One UI 8 / Android 16 系统应用 com.android.settings 16 (versionCode 36)
 * 与 com.android.systemui 16 解包后的 SESL 资源（sesl_*）与 SettingsLib 资源（settingslib_*）。
 * 提取记录见 docs/design-tokens.md 与 docs/data/。
 *
 * 刻意偏离实测值的只有两处，均在 docs/design-tokens.md 记录：
 * 1. 页面底色/分组表面保留浅色 #F2F2F2 + #FFFFFF，因为本库用分组卡片承载设置项，
 *    实测的 #FCFCFF 与 #FAFAFF 之间没有可见层次。
 * 2. 主色保留 #0065CB（实测 SESL 强调色为 #387AFF），以维持白字按钮 4.5:1 对比度。
 */

fun lightColors(): ColorScheme = lightColorScheme(
    primary = Color(0xFF0065CB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF003366),
    background = Color(0xFFF2F2F2),
    onBackground = Color(0xFF010102),
    surface = Color.White,
    onSurface = Color(0xFF010102),
    surfaceVariant = Color(0xFFF1F1F3),
    onSurfaceVariant = Color(0xFF636368),
    outline = Color(0xFF8D8D90),
    outlineVariant = Color(0xFFE4E4E7),
)

fun darkColors(): ColorScheme = darkColorScheme(
    primary = Color(0xFF81B9FF),
    onPrimary = Color(0xFF002F60),
    primaryContainer = Color(0xFF163D69),
    onPrimaryContainer = Color(0xFFDCEBFF),
    background = Color.Black,
    onBackground = Color(0xFFFAFAFF),
    surface = Color(0xFF17171A),
    onSurface = Color(0xFFFAFAFF),
    surfaceVariant = Color(0xFF2D2D30),
    onSurfaceVariant = Color(0xFFB7B7BB),
    outline = Color(0xFF77777A),
    outlineVariant = Color(0xFF3A3A3D),
)

/**
 * Material 3 没有对应槽位的 One UI 语义色，全部来自实测资源：
 * sesl_list_subheader_text_color / sesl_switch_track_off_color / sesl_seekbar_* / sesl_ripple_color_*。
 */
@Immutable
data class OneUIXExtraColors(
    val sectionHeader: Color,
    val switchTrackOff: Color,
    val switchThumbOffStroke: Color,
    val sliderInactiveTrack: Color,
    val sliderActiveTrack: Color,
    val ripple: Color,
)

fun lightExtraColors(primary: Color = Color(0xFF0065CB)): OneUIXExtraColors = OneUIXExtraColors(
    sectionHeader = Color(0xFF848487),
    switchTrackOff = Color(0xFF99999E),
    switchThumbOffStroke = Color(0xFF8C8C8C),
    sliderInactiveTrack = Color(0x73C9C9CC),
    sliderActiveTrack = primary,
    ripple = Color(0x1A000000),
)

fun darkExtraColors(primary: Color = Color(0xFF81B9FF)): OneUIXExtraColors = OneUIXExtraColors(
    sectionHeader = Color(0xFF99999E),
    switchTrackOff = Color(0xFF636368),
    switchThumbOffStroke = Color(0xFF8F8F8F),
    sliderInactiveTrack = Color(0x66C9C9CC),
    sliderActiveTrack = primary,
    ripple = Color(0x33FFFFFF),
)

/**
 * 尺寸基线。括号内为实测资源名；未注明出处的字段是保持既有行为的设计取值。
 */
@Immutable
data class OneUIXDimensions(
    val pagePadding: Dp = 24.dp,
    val groupSpacing: Dp = 24.dp,
    // sesl_list_preferred_item_height_small
    val rowMinHeight: Dp = 56.dp,
    // sesl_list_item_padding_horizontal
    val rowPaddingStart: Dp = 12.dp,
    // sesl_list_item_padding_end
    val rowPaddingEnd: Dp = 2.dp,
    // sesl_preference_item_padding_vertical
    val rowPaddingVertical: Dp = 14.dp,
    // sesl_preference_item_icon_size
    val iconSize: Dp = 36.dp,
    // sesl_preference 布局里的 icon_frame minWidth 56dip
    val iconFrameMinWidth: Dp = 56.dp,
    // sesl_list_image_end_padding
    val iconEndPadding: Dp = 9.dp,
    // sesl_list_widget_start_padding
    val widgetPaddingStart: Dp = 6.dp,
    // sesl_list_widget_end_padding
    val widgetPaddingEnd: Dp = 14.dp,
    val contentSpacing: Dp = 12.dp,
    // sesl_list_subheader_padding_top
    val sectionHeaderPaddingTop: Dp = 13.dp,
    // sesl_list_subheader_padding_bottom
    val sectionHeaderPaddingBottom: Dp = 5.dp,
    // sesl_list_subheader_min_height
    val sectionHeaderMinHeight: Dp = 20.dp,
    // sesl_list_divider_inset
    val dividerInset: Dp = 10.dp,
    // sesl_list_divider_height
    val dividerThickness: Dp = 1.dp,
    // sesl_rounded_corner_radius
    val groupCornerRadius: Dp = 26.dp,
    val cardCornerRadius: Dp = 20.dp,
    // sesl_button_corner_radius
    val buttonCornerRadius: Dp = 18.dp,
    val buttonMinHeight: Dp = 48.dp,
    // settingslib_min_switch_bar_height
    val switchBarMinHeight: Dp = 72.dp,
    // settingslib_switchbar_padding_left / right
    val switchBarPadding: Dp = 20.dp,
    // settingslib_switchbar_margin
    val switchBarMargin: Dp = 16.dp,
    // settingslib_switch_title_margin
    val switchBarTitleMargin: Dp = 24.dp,
    // settingslib_switch_bar_radius
    val switchBarCornerRadius: Dp = 28.dp,
    // sesl_seekbar_track_height
    val sliderTrackHeight: Dp = 3.dp,
    // sesl_seekbar_thumb_radius 6.5dip
    val sliderThumbSize: Dp = 13.dp,
    // sesl_seekbar_thumb_stroke
    val sliderThumbStroke: Dp = 2.dp,
    // sesl_seekbar_padding_horizontal
    val sliderPaddingHorizontal: Dp = 16.dp,
    // sesl_preference_seekbar_value_width
    val sliderValueWidth: Dp = 36.dp,
)

private val LocalDimensions = staticCompositionLocalOf { OneUIXDimensions() }
private val LocalExtraColors = staticCompositionLocalOf { lightExtraColors() }

object OneUIXTheme {
    val colors: ColorScheme @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    val typography: Typography @Composable @ReadOnlyComposable get() = MaterialTheme.typography
    val shapes: Shapes @Composable @ReadOnlyComposable get() = MaterialTheme.shapes
    val dimensions: OneUIXDimensions @Composable @ReadOnlyComposable get() = LocalDimensions.current
    val extras: OneUIXExtraColors @Composable @ReadOnlyComposable get() = LocalExtraColors.current
}

/** 字号来自实测：列表主文 17sp、说明/分组标题 13sp、按钮 15sp、大标题 34sp。 */
private val DefaultTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
)

/** Own design tokens, with a Material 3 bridge for interoperability. No dynamic colors by default. */
@Composable
fun OneUIXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: ColorScheme = if (darkTheme) darkColors() else lightColors(),
    typography: Typography = DefaultTypography,
    dimensions: OneUIXDimensions = OneUIXDimensions(),
    extraColors: OneUIXExtraColors = if (darkTheme) darkExtraColors(colors.primary) else lightExtraColors(colors.primary),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDimensions provides dimensions,
        LocalExtraColors provides extraColors,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(dimensions.cardCornerRadius), large = RoundedCornerShape(dimensions.groupCornerRadius),
                extraLarge = RoundedCornerShape(dimensions.buttonCornerRadius),
            ),
            content = content,
        )
    }
}