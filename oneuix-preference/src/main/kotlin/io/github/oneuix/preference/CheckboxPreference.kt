package io.github.oneuix.preference

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import io.github.oneuix.compose.component.OneuixCheckbox
import io.github.oneuix.compose.component.oneuixToggleable

/**
 * 勾选行（SeslCheckBoxPreference）：整行可点，圆形勾选框在行尾（widget_frame）。
 * 勾选框本身不单独接收点击，语义与交互由整行承担。
 */
@Composable
public fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryColor: Color? = null,
    enabled: Boolean = true,
) {
    PreferenceRow(
        title = title,
        summary = summary,
        summaryColor = summaryColor,
        enabled = enabled,
        modifier = modifier.oneuixToggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange),
        trailing = { OneuixCheckbox(checked = checked, onCheckedChange = null, enabled = enabled) },
    )
}
