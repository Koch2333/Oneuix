package io.github.oneuix.preference

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixSwitch
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 页面级开关条，对应 SettingsLib 的 MainSwitchBar。
 * 实测 settingslib_main_switch_bar 与配套资源：最小高度 72dp、圆角 28dp、
 * 左右内边距 20dp、上下外边距 16dp、标题与开关间距 24dp、
 * 底色取主题 primaryContainer（settingslib_state_on/off_color = materialColorPrimaryContainer）。
 */
@Composable
public fun SwitchBarPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val dimensions = OneuixTheme.dimensions
    val haptics = io.github.oneuix.compose.component.rememberOneuixHaptics()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = dimensions.switchBarMargin),
        shape = RoundedCornerShape(dimensions.switchBarCornerRadius),
        color = OneuixTheme.colors.primaryContainer,
        contentColor = OneuixTheme.colors.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = { haptics.perform(io.github.oneuix.compose.component.OneuixHaptic.Switch, it); onCheckedChange(it) })
                .alpha(if (enabled) 1f else 0.38f)
                .heightIn(min = dimensions.switchBarMinHeight)
                .padding(horizontal = dimensions.switchBarPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = dimensions.switchBarTitleMargin),
            ) {
                Text(title, style = OneuixTheme.typography.bodyLarge, color = OneuixTheme.colors.onPrimaryContainer)
                if (summary != null) {
                    Text(
                        summary,
                        style = OneuixTheme.typography.bodyMedium,
                        color = OneuixTheme.colors.onPrimaryContainer,
                    )
                }
            }
            OneuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled, tapToToggle = false)
        }
    }
}