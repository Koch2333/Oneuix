package io.github.oneuix.compose.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/**
 * One UI 8 动效曲线与时长，全部取自 Settings 16 解包的 res/anim、res/interpolator、res/animator、values/integers。
 */
object OneuixMotion {
    /** sesl_recoil_pressed：0,0,1,1 */
    val RecoilPress: Easing = LinearEasing
    /** sesl_recoil_released / sesl_elastic_50_menu_popup / interpolator_022_025_0_1 */
    val Elastic50: Easing = CubicBezierEasing(0.22f, 0.25f, 0f, 1f)
    /** interpolator_022_05_0_1（sesl_fragment_open_*） */
    val PageOpen: Easing = CubicBezierEasing(0.22f, 0.5f, 0f, 1f)
    /** sine_out_80（sesl_dialog_enter/exit 的位移） */
    val SineOut80: Easing = CubicBezierEasing(0.17f, 0.17f, 0.2f, 1f)
    /** sine_in_out_33（sesl_menu_popup_exit 等收起） */
    val SineInOut33: Easing = CubicBezierEasing(0.33f, 0f, 0.67f, 1f)
    /** interpolator_sine_out_70（勾选框勾号） */
    val SineOut70: Easing = CubicBezierEasing(0.17f, 0.17f, 0.3f, 1f)

    /** sesl_recoil_effect_press_duration / release_duration */
    const val RecoilPressMillis = 100
    const val RecoilReleaseMillis = 350
    /** sesl_recoil_list_selector / card_selector：0.98；button_selector / dialog_button_selector：0.96 */
    const val RecoilScaleList = 0.98f
    const val RecoilScaleButton = 0.96f

    /** sesl_fragment_open_enter 450ms，open_exit 位移 -33.3% + 150ms 淡出；close 为 400ms。 */
    const val PageOpenMillis = 450
    const val PageCloseMillis = 400
    const val PageFadeMillis = 150
    const val PageUnderlayFraction = 0.333f

    /** sesl_dialog_enter：位移 100px / 300ms sine_out_80 + 淡入 150ms；exit：位移 300ms + 淡出 100ms。 */
    const val DialogTranslateMillis = 300
    const val DialogEnterFadeMillis = 150
    const val DialogExitFadeMillis = 100
    const val DialogTranslatePx = 100

    /** sesl_menu_popup_enter：缩放 0.8→1 350ms elastic_50 + 淡入 200ms；exit：缩放 200ms sine_in_out_33 + 淡出 200ms。 */
    const val PopupEnterScaleMillis = 350
    const val PopupFadeMillis = 200
    const val PopupExitScaleMillis = 200
    const val PopupInitialScale = 0.8f

    /** sesl_config_tooltipAnimTime */
    const val TooltipFadeMillis = 150

    /** sesl_btn_check_to_on_* 共 26 帧 @60fps ≈ 433ms；列表勾选框 sesl_list_checkbox_* 133ms。 */
    const val CheckboxMillis = 433
}
