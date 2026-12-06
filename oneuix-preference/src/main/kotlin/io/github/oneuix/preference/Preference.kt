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
import io.github.oneuix.compose.component.OneUIXCard
import io.github.oneuix.compose.component.OneUIXSwitch
import io.github.oneuix.compose.component.oneUIXClickable
import io.github.oneuix.compose.component.oneUIXToggleable
import io.github.oneuix.compose.theme.OneUIXTheme

@Composable
fun PreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            PreferenceHeader(title = title)
        }
        OneUIXCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(OneUIXTheme.dimensions.groupCornerRadius),
            content = content,
        )
    }
}

/**
 * 分组标题。实测 sesl_list_subheader_*：13sp、半粗、#848487 / #99999E，
 * 上内边距 13dp、下内边距 5dp、最小高度 20dp。
 *
 * 该实测色在浅色主题下对页面底色约 3.3:1、深色约 7.4:1；需要 AA 时传
 * `color = OneUIXTheme.colors.onSurfaceVariant`（#636368，约 5.0:1）。
 */
@Composable
fun PreferenceHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = OneUIXTheme.extras.sectionHeader,
) {
    val dimensions = OneUIXTheme.dimensions
    Text(
        text = title,
        style = OneUIXTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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
fun Preference(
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
            if (onClick != null) Modifier.oneUIXClickable(enabled = enabled, onClick = onClick) else Modifier,
        ),
    )
}

@Composable
fun SwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: Color? = null,
    enabled: Boolean = true,
    onDetailClick: (() -> Unit)? = null,
) {
    // 竖线只在行本身能进入二级页时出现（点行进二级页、点开关才切换）；普通开关行整行切换、没有竖线。
    if (onDetailClick == null) {
        PreferenceRow(
            title = title, summary = summary, summaryColor = summaryColor, enabled = enabled,
            modifier = modifier.oneUIXToggleable(
                value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange,
            ),
            trailing = { OneUIXSwitch(checked = checked, onCheckedChange = null, enabled = enabled) },
            controlDivider = false,
        )
    } else {
        PreferenceRow(
            title = title, summary = summary, summaryColor = summaryColor, enabled = enabled,
            modifier = modifier.oneUIXClickable(enabled = enabled, onClick = onDetailClick),
            trailing = {
                Box(Modifier.padding(horizontal = 6.dp, vertical = 12.dp)) {
                    OneUIXSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
                }
            },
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
    val dimensions = OneUIXTheme.dimensions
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
            Text(title, style = OneUIXTheme.typography.bodyLarge, color = OneUIXTheme.colors.onSurface)
            if (summary != null) {
                Text(
                    summary,
                    style = OneUIXTheme.typography.bodyMedium,
                    color = summaryColor ?: OneUIXTheme.colors.onSurfaceVariant,
                )
            }
        }
        if (trailing != null && controlDivider) {
            Box(
                modifier = Modifier
                    .padding(horizontal = dimensions.controlDividerPadding)
                    .width(dimensions.controlDividerWidth)
                    .height(dimensions.controlDividerHeight)
                    .background(OneUIXTheme.colors.outlineVariant),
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
fun PreferenceDivider(
    modifier: Modifier = Modifier,
    inset: Dp = OneUIXTheme.dimensions.dividerInset,
    hasLeadingIcon: Boolean = false,
) {
    HorizontalDivider(
        modifier = modifier.padding(
            start = if (hasLeadingIcon) OneUIXTheme.dimensions.rowPaddingStart + OneUIXTheme.dimensions.iconFrameMinWidth else inset,
            end = inset,
        ),
        thickness = OneUIXTheme.dimensions.dividerThickness,
        color = OneUIXTheme.colors.outlineVariant,
    )
}