package io.github.oneuix.compose.component

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import io.github.oneuix.compose.theme.LocalHapticsEnabled
import java.lang.reflect.Method

/**
 * One UI 的触感反馈种类。[samsungIndex] 是三星 `HapticFeedbackConstants.semGetVibrationIndex(int)` 的参数，
 * 取自 SESL 各控件的实际调用（Galaxy Wearable 插件中的 SESL AppCompat / SESL Compose）：
 * 开关 SwitchCompat.setChecked → 27；滑杆到两端或分档 SeslAbsSeekBar → 41；
 * 数字选择器滚动 SeslNumberPicker → 32；下拉刷新越过阈值 SwipeRefreshLayout → 108；点按 SESL Compose effectClick → 1。
 */
public enum class OneuixHaptic(internal val samsungIndex: Int) {
    /** 开关切换。 */
    Switch(27),

    /** 滑杆拖到两端、分档滑杆每一档、拖动排序越过一项。 */
    Tick(41),

    /** 数字 / 日期选择器滚过一个值。 */
    Picker(32),

    /** 下拉刷新拉过触发阈值。 */
    Refresh(108),

    /** 普通点按确认。 */
    Click(1),
}

/**
 * 触感反馈。三星设备上走系统的 SEP 振动（与三星自家应用同一套波形），其它设备退回 Android 标准的 [HapticFeedbackConstants]。
 * 都经由 [View.performHapticFeedback]，因此遵循系统"触摸振动"开关；窗口无焦点或视图已分离时不振动（同 SESL）。
 * 用 `OneuixTheme(haptics = false)` 可整体关闭。
 */
@Stable
public class OneuixHaptics internal constructor(private val view: View, private val enabled: Boolean) {
    public fun perform(effect: OneuixHaptic, on: Boolean = true) {
        if (!enabled || !view.hasWindowFocus() || !view.isAttachedToWindow) return
        val constant = SamsungVibration.index(effect.samsungIndex) ?: fallback(effect, on) ?: return
        view.performHapticFeedback(constant)
    }

    private fun fallback(effect: OneuixHaptic, on: Boolean): Int? = when (effect) {
        OneuixHaptic.Switch ->
            if (Build.VERSION.SDK_INT >= 34) {
                if (on) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        OneuixHaptic.Tick, OneuixHaptic.Picker -> HapticFeedbackConstants.CLOCK_TICK
        OneuixHaptic.Refresh ->
            if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE else HapticFeedbackConstants.CONTEXT_CLICK
        OneuixHaptic.Click -> HapticFeedbackConstants.VIRTUAL_KEY
    }

    public companion object {
        /** 当前设备是否提供三星的 SEP 振动（semGetVibrationIndex）。 */
        public val isSamsungVibrationAvailable: Boolean get() = SamsungVibration.isAvailable
    }
}

@Composable
public fun rememberOneuixHaptics(): OneuixHaptics {
    val view = LocalView.current
    val enabled = LocalHapticsEnabled.current
    return remember(view, enabled) { OneuixHaptics(view, enabled) }
}

/** 三星的 semGetVibrationIndex：SESL 以 `hidden_semGetVibrationIndex` 的名字反射调用，非三星设备上不存在。 */
private object SamsungVibration {
    private val method: Method? by lazy {
        val cls = HapticFeedbackConstants::class.java
        listOf("hidden_semGetVibrationIndex", "semGetVibrationIndex").firstNotNullOfOrNull { name ->
            runCatching { cls.getDeclaredMethod(name, Int::class.javaPrimitiveType).apply { isAccessible = true } }.getOrNull()
        }
    }

    val isAvailable: Boolean get() = method != null

    fun index(type: Int): Int? = method?.let { m -> runCatching { m.invoke(null, type) as Int }.getOrNull()?.takeIf { it >= 0 } }
}

