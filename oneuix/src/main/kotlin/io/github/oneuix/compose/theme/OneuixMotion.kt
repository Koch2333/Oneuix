package io.github.oneuix.compose.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/**
 * One UI 8 动效曲线与时长，全部取自 Settings 16 解包的 res/anim、res/interpolator、res/animator、values/integers。
 */
public object OneuixMotion {
    /** sesl_recoil_pressed：0,0,1,1 */
    public val RecoilPress: Easing = LinearEasing
    /** sesl_recoil_released / sesl_elastic_50_menu_popup / interpolator_022_025_0_1 */
    public val Elastic50: Easing = CubicBezierEasing(0.22f, 0.25f, 0f, 1f)
    /** interpolator_022_05_0_1（sesl_fragment_open_*） */
    public val PageOpen: Easing = CubicBezierEasing(0.22f, 0.5f, 0f, 1f)
    /** sine_out_80（sesl_dialog_enter/exit 的位移） */
    public val SineOut80: Easing = CubicBezierEasing(0.17f, 0.17f, 0.2f, 1f)
    /** sine_in_out_33（sesl_menu_popup_exit 等收起） */
    public val SineInOut33: Easing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
    /** interpolator_sine_out_70（勾选框勾号） */
    public val SineOut70: Easing = CubicBezierEasing(0.17f, 0.17f, 0.3f, 1f)

    /** sesl_recoil_effect_press_duration / release_duration */
    public const val RecoilPressMillis: Int = 100
    public const val RecoilReleaseMillis: Int = 350
    /** sesl_recoil_list_selector / card_selector：0.98；button_selector / dialog_button_selector：0.96 */
    public const val RecoilScaleList: Float = 0.98f
    public const val RecoilScaleButton: Float = 0.96f

    /** sesl_fragment_open_enter 450ms，open_exit 位移 -33.3% + 150ms 淡出；close 为 400ms。 */
    public const val PageOpenMillis: Int = 450
    public const val PageCloseMillis: Int = 400
    public const val PageFadeMillis: Int = 150
    public const val PageUnderlayFraction: Float = 0.333f

    /** sesl_dialog_enter：位移 100px / 300ms sine_out_80 + 淡入 150ms；exit：位移 300ms + 淡出 100ms。 */
    public const val DialogTranslateMillis: Int = 300
    public const val DialogEnterFadeMillis: Int = 150
    public const val DialogExitFadeMillis: Int = 100
    public const val DialogTranslatePx: Int = 100

    /** sesl_menu_popup_enter：缩放 0.8→1 350ms elastic_50 + 淡入 200ms；exit：缩放 200ms sine_in_out_33 + 淡出 200ms。 */
    public const val PopupEnterScaleMillis: Int = 350
    public const val PopupFadeMillis: Int = 200
    public const val PopupExitScaleMillis: Int = 200
    public const val PopupInitialScale: Float = 0.8f

    /** sesl_config_tooltipAnimTime */
    public const val TooltipFadeMillis: Int = 150

    /** sesl_btn_check_to_on_* 共 26 帧 @60fps ≈ 433ms；列表勾选框 sesl_list_checkbox_* 133ms。 */
    public const val CheckboxMillis: Int = 433

    // ---- 预测性返回 ----
    /** 手势进度的映射曲线（Material 3 预测性返回规范的 cubic(0.1, 0.1, 0, 1)）。 */
    public val PredictiveBack: Easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)
    /** 浮层在手势拉满时缩小到的比例（Material 预测性返回规范：90%）。 */
    public const val PredictiveBackMinScale: Float = 0.9f
}
