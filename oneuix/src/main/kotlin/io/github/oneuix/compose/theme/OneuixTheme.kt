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
import androidx.compose.ui.unit.TextUnit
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

public fun oneuixLightColorScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFF0065CB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF003366),
    background = Color(0xFFF1F1F3),
    onBackground = Color(0xFF010102),
    surface = Color(0xFFFCFCFF),
    onSurface = Color(0xFF010102),
    surfaceVariant = Color(0xFFF1F1F3),
    onSurfaceVariant = Color(0xFF636368),
    outline = Color(0xFF8D8D90),
    outlineVariant = Color(0xFFE4E4E7),
)

public fun oneuixDarkColorScheme(): ColorScheme = darkColorScheme(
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
public data class OneuixExtraColors(
    val sectionHeader: Color,
    val switchTrackOff: Color,
    val switchThumbOffStroke: Color,
    /** sesl_control_normal_color（单选圈） */
    val radioRing: Color,
    /** sesl_progress_control_color_activated（条形进度、三点蓝点） */
    val progressColor: Color,
    /** sesl_loading_progress_color1（四点环里的绿色头点） */
    val progressDotHead: Color,
    /** sesl_progress_control_color_normal */
    val progressTrack: Color,
    val sliderInactiveTrack: Color,
    val sliderActiveTrack: Color,
    val ripple: Color,
    /** sesl_btn_background_color_* + sec_widget_default_round_button_text_color */
    val tonalButtonBackground: Color,
    val tonalButtonContent: Color,
    /** banner_background_attention_* 与 banner_accent_attention_* */
    val bannerBackgroundLow: Color,
    val bannerBackgroundMedium: Color,
    val bannerBackgroundHigh: Color,
    val bannerAccentLow: Color,
    val bannerAccentMedium: Color,
    val bannerAccentHigh: Color,
    /** sesl_menu_popup_background_color(_dark) = gray_L1 / gray_D5 */
    val popupBackground: Color,
    /** sesl_popup_menu_divider_color_* */
    val popupDivider: Color,
    /** sesl_tooltip_background_* / foreground_* */
    val tooltipBackground: Color,
    val tooltipContent: Color,
    /** sesl_badge_background_color */
    val badge: Color,
    /** sesl_tablayout_subtab_indicator_background(_dark) */
    val tabIndicator: Color,
    /** sesl_tablayout_text_color_selected / default */
    val tabTextSelected: Color,
    val tabTextDefault: Color,
    /** sesl_bottom_navigation_background_* / icon_* / text_* */
    val bottomNavBackground: Color,
    val bottomNavContent: Color,
    /**
     * 悬浮导航栏：栏底色与选中项胶囊，半透明（Galaxy Store 真机截图反推：栏约 77% 不透明、胶囊叠在栏上约 76%；
     * 浅色 #F0F0F3 / #D2D2D5，深色 #444246 / #504F52）。
     */
    val floatingNavBackground: Color = Color(0xC4F0F0F3),
    val floatingNavIndicator: Color = Color(0xC2D2D2D5),
    /** 悬浮导航栏磨砂样式：模糊背景上的底色与边缘渐变描边的起始色（basic_token_effect_blur_surface / blur_component_blur_outline_start）。 */
    val floatingNavFrostedBackground: Color = Color(0xCCFCFCFF),
    val floatingNavFrostedOutline: Color = Color(0xB2FFFFFF),
    /** sesl_search_textfield_color(_dark) */
    val searchField: Color,
    /** sesl_edit_text_tint_color_* / hint_color_* */
    val textFieldUnderlineFocused: Color,
    val textFieldUnderline: Color,
    val textFieldHint: Color,
    /** sesl_dialog_body_text_color_*（text2） */
    val dialogBody: Color,
    /** sesl_functional_red_light / sesl_functional_red_text_dark */
    val destructive: Color,
)

public fun oneuixLightExtraColors(primary: Color = Color(0xFF0065CB)): OneuixExtraColors = OneuixExtraColors(
    sectionHeader = Color(0xFF848487),
    switchTrackOff = Color(0xFF99999E),
    switchThumbOffStroke = Color(0xFF8C8C8C),
    radioRing = Color(0xCC99999E),
    progressColor = Color(0xFF387AFF),
    progressDotHead = Color(0xFF23C492),
    progressTrack = Color(0x73C9C9CC),
    sliderInactiveTrack = Color(0x73C9C9CC),
    sliderActiveTrack = primary,
    ripple = Color(0x1A000000),
    tonalButtonBackground = Color(0xFFE4E4E7),
    tonalButtonContent = Color(0xFF010102),
    bannerBackgroundLow = Color(0xFFCFEBC0),
    bannerBackgroundMedium = Color(0xFFF0E3A8),
    bannerBackgroundHigh = Color(0xFFFFDAD5),
    bannerAccentLow = Color(0xFF1D7233),
    bannerAccentMedium = Color(0xFF895900),
    bannerAccentHigh = Color(0xFFBB3322),
    popupBackground = Color(0xFFFCFCFF),
    popupDivider = Color(0xFFA6A6A9),
    tooltipBackground = Color(0xFFFCFCFF),
    tooltipContent = Color(0xFF252528),
    badge = Color(0xFFE65B17),
    tabIndicator = Color(0xFFE4E4E7),
    tabTextSelected = Color(0xFF010102),
    tabTextDefault = Color(0xFF848487),
    bottomNavBackground = Color(0xFFF1F1F3),
    bottomNavContent = Color(0xFF4D4D52),
    searchField = Color(0x0D000000),
    textFieldUnderlineFocused = Color(0xFF252528),
    textFieldUnderline = Color(0xFF8C8C91),
    textFieldHint = Color(0xFF8C8C91),
    dialogBody = Color(0xFF252528),
    destructive = Color(0xFFD93E36),
)

public fun oneuixDarkExtraColors(primary: Color = Color(0xFF81B9FF)): OneuixExtraColors = OneuixExtraColors(
    sectionHeader = Color(0xFF99999E),
    switchTrackOff = Color(0xFF636368),
    switchThumbOffStroke = Color(0xFF8F8F8F),
    radioRing = Color(0xCC8F8F8F),
    progressColor = Color(0xFF387AFF),
    progressDotHead = Color(0xFF23C492),
    progressTrack = Color(0x73C9C9CC),
    sliderInactiveTrack = Color(0x66C9C9CC),
    sliderActiveTrack = primary,
    ripple = Color(0x33FFFFFF),
    tonalButtonBackground = Color(0xFF2D2D30),
    tonalButtonContent = Color(0xFFFAFAFA),
    bannerBackgroundLow = Color(0xFF2B3328),
    bannerBackgroundMedium = Color(0xFF333121),
    bannerBackgroundHigh = Color(0xFF3B2D2C),
    bannerAccentLow = Color(0xFF81C995),
    bannerAccentMedium = Color(0xFFFDD663),
    bannerAccentHigh = Color(0xFFF28B82),
    popupBackground = Color(0xFF3A3A3D),
    popupDivider = Color(0xFF77777A),
    tooltipBackground = Color(0xFF3A3A3D),
    tooltipContent = Color(0xFFFAFAFF),
    badge = Color(0xFFE65B17),
    tabIndicator = Color(0xFF2D2D30),
    tabTextSelected = Color(0xFFEAEAEB),
    tabTextDefault = Color(0xFF99999E),
    bottomNavBackground = Color(0xFF010102),
    bottomNavContent = Color(0xFFCCCCCE),
    floatingNavBackground = Color(0xC4444246),
    floatingNavIndicator = Color(0xC2504F52),
    floatingNavFrostedBackground = Color(0xCC3A3A3D),
    floatingNavFrostedOutline = Color(0x1AFFFFFF),
    searchField = Color(0x2BFAFAFF),
    textFieldUnderlineFocused = Color(0xFFFAFAFF),
    textFieldUnderline = Color(0xFF999999),
    textFieldHint = Color(0xFF999999),
    dialogBody = Color(0xFFEAEAEB),
    destructive = Color(0xFFFC6C65),
)

/**
 * 尺寸基线。括号内为实测资源名；未注明出处的字段是保持既有行为的设计取值。
 */
@Immutable
public data class OneuixDimensions(
    // Screenshot-calibrated outer card margin; not a universal Samsung grid rule.
    val pagePadding: Dp = 10.dp,
    // Samsung One UI Grid system: info and interactive components keep >= 24dp left/right
    // margins against curved edges/corners. For edge-hugging content (full-bleed images,
    // floating controls), not the 10dp card margin above.
    val minSafeSideMargin: Dp = 24.dp,
    val groupSpacing: Dp = 20.dp,
    // sesl_list_preferred_item_height_small
    val rowMinHeight: Dp = 56.dp,
    // sesl_list_item_padding_horizontal
    val rowPaddingStart: Dp = 18.dp,
    // sesl_list_item_padding_end
    val rowPaddingEnd: Dp = 18.dp,
    // sesl_preference_item_padding_vertical
    val rowPaddingVertical: Dp = 14.dp,
    // sesl_preference_item_icon_size
    val iconSize: Dp = 28.dp,
    // sesl_preference 布局里的 icon_frame minWidth 56dip
    val iconFrameMinWidth: Dp = 44.dp,
    // sesl_list_image_end_padding
    val iconEndPadding: Dp = 9.dp,
    // sesl_list_widget_start_padding
    val widgetPaddingStart: Dp = 4.dp,
    // sesl_list_widget_end_padding
    val widgetPaddingEnd: Dp = 4.dp,
    // 行内元素间距复用 sesl_list_item_padding_horizontal
    val contentSpacing: Dp = 12.dp,
    // sesl_list_subheader_padding_top
    val sectionHeaderPaddingTop: Dp = 13.dp,
    // sesl_list_subheader_padding_bottom
    val sectionHeaderPaddingBottom: Dp = 5.dp,
    // sesl_list_subheader_min_height
    val sectionHeaderMinHeight: Dp = 20.dp,
    // sesl_list_divider_inset
    val dividerInset: Dp = 16.dp,
    // sesl_list_divider_height
    val dividerThickness: Dp = 0.5.dp,
    // homepage_preference_corner_radius（设置页分组卡片）
    val groupCornerRadius: Dp = 28.dp,
    // sesl_rounded_corner_radius（面板/对话框）
    val cardCornerRadius: Dp = 26.dp,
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
    // preference_widget_seekbar_settings.xml 的 SeekBar 高度
    val sliderTouchHeight: Dp = 48.dp,
    // One UI 8.0 真机实测（显示页亮度滑杆）：粗轨道 14dp、滑块 18dp
    val thickSliderTrackHeight: Dp = 14.dp,
    val thickSliderThumbSize: Dp = 18.dp,
    // sec_widget_round_button_bg_radius / sec_widget_round_button_min_height
    val roundButtonCornerRadius: Dp = 26.dp,
    val roundButtonMinHeight: Dp = 52.dp,
    // sec_widget_round_button_padding_start_end
    val roundButtonPaddingHorizontal: Dp = 16.dp,
    // sec_two_action_buttons：上 16dp、下 24dp、列间 16dp
    val actionButtonsPaddingTop: Dp = 16.dp,
    val actionButtonsPaddingBottom: Dp = 24.dp,
    val actionButtonsSpacing: Dp = 16.dp,
    // settingslib_card_background 圆角 28dp + Banner.Preference.SettingsLib 内边距
    val bannerCornerRadius: Dp = 28.dp,
    val bannerPaddingHorizontal: Dp = 20.dp,
    val bannerPaddingTop: Dp = 20.dp,
    val bannerPaddingBottom: Dp = 8.dp,
    val bannerIconSize: Dp = 24.dp,
    // preference_footer.xml：行高 58.5dp、文本上 16dp / 下 8dp
    val footerMinHeight: Dp = 58.5.dp,
    val footerTextPaddingTop: Dp = 16.dp,
    val footerTextPaddingBottom: Dp = 8.dp,
    // sec_widget_list_with_checkbox_size
    val radioSize: Dp = 32.dp,
    // sesl_progress_bar_height / sesl_progress_bar_min_height
    val progressBarHeight: Dp = 4.dp,
    val progressBarMinHeight: Dp = 21.dp,
    // sec_widget_preference_vertical_divider_*（行内控件前的竖分隔）
    val controlDividerWidth: Dp = 1.dp,
    val controlDividerHeight: Dp = 22.dp,
    val controlDividerPadding: Dp = 9.dp,
    // sesl_switch_width / sesl_switch_track_off.xml 的 size 与圆角
    val switchWidth: Dp = 35.dp,
    val switchTrackHeight: Dp = 20.dp,
    // sesl_switch_thumb_on.xml：20dip 圆 + 2dip 描边
    val switchThumbSize: Dp = 16.dp,
    val switchThumbStroke: Dp = 2.dp,
    // sesl_action_bar_default_height / settingslib_toolbar_layout_height
    val appBarCollapsedHeight: Dp = 64.dp,
    val appBarExpandedHeight: Dp = 179.dp,
    // sesl_action_bar_top_padding / sesl_action_bar_content_inset
    val appBarTopPadding: Dp = 8.dp,
    val appBarTitleStartInset: Dp = 28.dp,
    // sesl_appbar_extended_title_text_size 34sp / 收起标题 20sp
    val appBarExpandedTitleSize: TextUnit = 34.sp,
    val appBarCollapsedTitleSize: TextUnit = 20.sp,
    // sesl_appbar_extended_subtitle_text_size
    val appBarSubtitleSize: TextUnit = 15.sp,
    // expanded_title_margin_start/end（M3 CollapsingToolbarLayout 覆盖值）
    val appBarTitleMarginHorizontal: Dp = 24.dp,
    // expanded_title_margin_bottom = 32dp；收起态 20sp 标题在 64dp 栏内垂直居中 => (64-24)/2 = 20dp
    val appBarExpandedTitleBottomMargin: Dp = 32.dp,
    val appBarCollapsedTitleBottomMargin: Dp = 20.dp,
    // settingslib_scrim_visible_height_trigger
    val appBarScrimHeightTrigger: Dp = 137.dp,
    // ic_homepage_search 与 avatar_margin_end
    val appBarSearchActionSize: Dp = 24.dp,
    val appBarSearchActionMarginEnd: Dp = 24.dp,
    // search_bar_margin
    val appBarSearchActionBottomMargin: Dp = 16.dp,
)

private val LocalDimensions = staticCompositionLocalOf { OneuixDimensions() }
private val LocalExtraColors = staticCompositionLocalOf { oneuixLightExtraColors() }
internal val LocalSystemIcons = staticCompositionLocalOf { true }
internal val LocalHapticsEnabled = staticCompositionLocalOf { true }

public object OneuixTheme {
    public val colors: ColorScheme @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    public val typography: Typography @Composable @ReadOnlyComposable get() = MaterialTheme.typography
    public val shapes: Shapes @Composable @ReadOnlyComposable get() = MaterialTheme.shapes
    public val dimensions: OneuixDimensions @Composable @ReadOnlyComposable get() = LocalDimensions.current
    public val extras: OneuixExtraColors @Composable @ReadOnlyComposable get() = LocalExtraColors.current
}

/** 字号来自实测：列表主文 17sp、说明/分组标题 13sp、按钮 15sp、大标题 34sp。 */
private val DefaultTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    // sesl_dialog_title_text_size / sesl_list_primary_text_size = 17sp
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
)

/**
 * Own design tokens, with a Material 3 bridge for interoperability. No dynamic colors by default.
 *
 * [fontFamily]：默认在三星设备上用系统的 SamsungOne / One UI Sans 并跟随"字体样式"（见 [rememberOneuixFontFamily]），其它设备为 null 即系统默认字体；
 * 只填给 [typography] 中没有显式指定字体的样式。
 * [systemIcons]：为 true 时 [io.github.oneuix.compose.component.OneuixIcon] 在三星设备上优先使用系统自带的图标。
 * [haptics]：控件的触感反馈（见 [io.github.oneuix.compose.component.OneuixHaptics]），三星设备上使用系统的 SEP 振动。
 */
@Composable
public fun OneuixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: ColorScheme = if (darkTheme) oneuixDarkColorScheme() else oneuixLightColorScheme(),
    typography: Typography = DefaultTypography,
    dimensions: OneuixDimensions = OneuixDimensions(),
    extraColors: OneuixExtraColors = if (darkTheme) oneuixDarkExtraColors(colors.primary) else oneuixLightExtraColors(colors.primary),
    fontFamily: FontFamily? = rememberOneuixFontFamily(),
    systemIcons: Boolean = true,
    haptics: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalDimensions provides dimensions,
        LocalExtraColors provides extraColors,
        LocalSystemIcons provides systemIcons,
        LocalHapticsEnabled provides haptics,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography.withDefaultFontFamily(fontFamily),
            shapes = Shapes(
                extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(dimensions.cardCornerRadius), large = RoundedCornerShape(dimensions.groupCornerRadius),
                extraLarge = RoundedCornerShape(dimensions.buttonCornerRadius),
            ),
            content = content,
        )
    }
}