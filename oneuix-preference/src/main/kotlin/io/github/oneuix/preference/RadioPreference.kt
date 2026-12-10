package io.github.oneuix.preference

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixRadioButton
import io.github.oneuix.compose.component.oneuixSelectable
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 单选设置项，对应 Samsung 的 SecRadioButtonPreference 与 AOSP 的 SelectorWithWidgetPreference。
 *
 * 实测：尾部单选控件为 `preference_widget_radiobutton.xml`，尺寸
 * `sec_widget_list_with_checkbox_size` = 32dp；整行负责选中语义，控件本身不可点击。
 * 传入 [onDetailClick] 时在单选左侧追加详情入口（对应 SecRadioButtonGearPreference 的齿轮）。
 */
@Composable
public fun RadioPreference(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: Color? = null,
    enabled: Boolean = true,
    onDetailClick: (() -> Unit)? = null,
) {
    PreferenceRow(
        title = title,
        summary = summary,
        summaryColor = summaryColor,
        enabled = enabled,
        modifier = modifier.oneuixSelectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onSelect,
        ),
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OneuixRadioButton(selected = selected, enabled = enabled)
                if (onDetailClick != null) {
                    IconButton(
                        onClick = onDetailClick,
                        enabled = enabled,
                        modifier = Modifier.size(40.dp),
                    ) { MoreGlyph(color = OneuixTheme.colors.onSurfaceVariant) }
                }
            }
        },
        controlDivider = onDetailClick != null,
    )
}

/** 详情入口的默认占位图形（Samsung 用齿轮图标，这里不引入图标库，画三个点表示"更多"）。 */
@Composable
private fun MoreGlyph(color: Color, size: Dp = 20.dp) {
    Canvas(Modifier.size(size)) {
        val radius = 1.5.dp.toPx()
        val centerY = this.size.height / 2f
        val gap = this.size.width / 4f
        listOf(-gap, 0f, gap).forEach { offsetX ->
            drawCircle(color = color, radius = radius, center = Offset(this.size.width / 2f + offsetX, centerY))
        }
    }
}