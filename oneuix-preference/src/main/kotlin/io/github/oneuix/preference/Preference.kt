package io.github.oneuix.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixCard
import io.github.oneuix.compose.component.OneuixSwitch
import io.github.oneuix.compose.component.oneuixClickable
import io.github.oneuix.compose.component.oneuixToggleable
import io.github.oneuix.compose.theme.OneuixTheme

@Composable
public fun PreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            PreferenceHeader(title = title)
        }
        OneuixCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(OneuixTheme.dimensions.groupCornerRadius),
            content = content,
        )
    }
}

/**
 * 分组标题。实测 sesl_list_subheader_*：13sp、半粗、#848487 / #99999E，
 * 上内边距 13dp、下内边距 5dp、最小高度 20dp。
 *
 * 该实测色在浅色主题下对页面底色约 3.3:1、深色约 7.4:1；需要 AA 时传
 * `color = OneuixTheme.colors.onSurfaceVariant`（#636368，约 5.0:1）。
 */
@Composable
public fun PreferenceHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = OneuixTheme.extras.sectionHeader,
) {
    val dimensions = OneuixTheme.dimensions
    Text(
        text = title,
        style = OneuixTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.sectionHeaderMinHeight)
            .padding(
                start = dimensions.rowPaddingStart,
                end = dimensions.rowPaddingStart,
                top = dimensions.sectionHeaderPaddingTop,
                bottom = dimensions.sectionHeaderPaddingBottom,
            ),
    )
}

@Composable
public fun Preference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: Color? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    PreferenceRow(
        title = title, summary = summary, summaryColor = summaryColor,
        enabled = enabled, leading = leading, trailing = trailing,
        controlDivider = false,
        modifier = modifier.then(
            if (onClick != null) Modifier.oneuixClickable(enabled = enabled, onClick = onClick) else Modifier,
        ),
    )
}

@Composable
public fun SwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: Color? = null,
    enabled: Boolean = true,
    onDetailClick: (() -> Unit)? = null,
) {
    val haptics = io.github.oneuix.compose.component.rememberOneuixHaptics()
    // 竖线只在行本身能进入二级页时出现（点行进二级页、点开关才切换）；普通开关行整行切换、没有竖线。
    if (onDetailClick == null) {
        PreferenceRow(
            title = title, summary = summary, summaryColor = summaryColor, enabled = enabled,
            modifier = modifier.oneuixToggleable(
                value = checked, enabled = enabled, role = Role.Switch,
                onValueChange = { haptics.perform(io.github.oneuix.compose.component.OneuixHaptic.Switch, it); onCheckedChange(it) },
            ),
            trailing = { OneuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled, tapToToggle = false) },
            controlDivider = false,
        )
    } else {
        PreferenceRow(
            title = title, summary = summary, summaryColor = summaryColor, enabled = enabled,
            modifier = modifier.oneuixClickable(enabled = enabled, onClick = onDetailClick),
            trailing = { OneuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled) },
            controlDivider = true,
        )
    }
}

/**
 * 设置项行结构对齐实测布局 sesl_preference(.xml)（Preference / SwitchPreference / RadioPreference 共用）：
 * 行高 ≥ 56dp、起点 12dp、终点 2dp、图标槽 56dp（图标 36dp、槽尾 9dp）、
 * 文本上下各 14dp、尾部控件左侧 6dp / 右侧 14dp。
 */
@Composable
internal fun PreferenceRow(
    title: String,
    summary: String?,
    enabled: Boolean,
    modifier: Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    summaryColor: Color? = null,
    controlDivider: Boolean = false,
) {
    val dimensions = OneuixTheme.dimensions
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.rowMinHeight)
            .alpha(if (enabled) 1f else 0.38f)
            .padding(start = dimensions.rowPaddingStart, end = dimensions.rowPaddingEnd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Box(
                modifier = Modifier
                    .widthIn(min = dimensions.iconFrameMinWidth)
                    .padding(end = dimensions.iconEndPadding),
                contentAlignment = Alignment.CenterStart,
            ) { leading() }
        }
        Column(modifier = Modifier.weight(1f).padding(vertical = dimensions.rowPaddingVertical)) {
            Text(title, style = OneuixTheme.typography.bodyLarge, color = OneuixTheme.colors.onSurface)
            if (summary != null) {
                Text(
                    summary,
                    style = OneuixTheme.typography.bodyMedium,
                    color = summaryColor ?: OneuixTheme.colors.onSurfaceVariant,
                )
            }
        }
        if (trailing != null && controlDivider) {
            Box(
                modifier = Modifier
                    .padding(horizontal = dimensions.controlDividerPadding)
                    .width(dimensions.controlDividerWidth)
                    .height(dimensions.controlDividerHeight)
                    .background(OneuixTheme.colors.outlineVariant),
            )
        }
        if (trailing != null) {
            Box(
                modifier = Modifier.padding(
                    start = dimensions.widgetPaddingStart,
                    end = dimensions.widgetPaddingEnd,
                ),
                contentAlignment = Alignment.CenterEnd,
            ) { trailing() }
        }
    }
}

/** 实测 sesl_list_divider_height / sesl_list_divider_inset：1dp 高、左右各 10dp 内缩。 */
@Composable
public fun PreferenceDivider(
    modifier: Modifier = Modifier,
    inset: Dp = OneuixTheme.dimensions.dividerInset,
    hasLeadingIcon: Boolean = false,
) {
    HorizontalDivider(
        modifier = modifier.padding(
            start = if (hasLeadingIcon) OneuixTheme.dimensions.rowPaddingStart + OneuixTheme.dimensions.iconFrameMinWidth else inset,
            end = inset,
        ),
        thickness = OneuixTheme.dimensions.dividerThickness,
        color = OneuixTheme.colors.outlineVariant,
    )
}