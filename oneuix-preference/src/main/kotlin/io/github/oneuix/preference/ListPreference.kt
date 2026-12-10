package io.github.oneuix.preference

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.LocalOneuixDialogDismiss
import io.github.oneuix.compose.component.OneuixDialog
import io.github.oneuix.compose.component.OneuixDialogButton
import io.github.oneuix.compose.component.OneuixMenuItem
import io.github.oneuix.compose.component.OneuixPopupMenu
import io.github.oneuix.compose.component.oneuixClickable
import io.github.oneuix.compose.theme.OneuixTheme

/** [SpinnerPreference] 的一个选项：标题 + 可选说明 + 可选图标。 */
public data class SpinnerEntry(
    val title: String,
    val summary: String? = null,
    val icon: (@Composable () -> Unit)? = null,
)

/**
 * 带图标 / 说明的下拉选择行（SettingsSpinnerPreference 的富内容版本，对应 miuix 的 SpinnerPreference）。
 * 行本身显示当前项标题（主色摘要）；弹出的 [OneuixPopupMenu] 每项可带 24dp 图标与 13sp 说明。
 */
@Composable
public fun SpinnerPreference(
    title: String,
    entries: List<SpinnerEntry>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        PreferenceRow(
            title = title,
            summary = entries.getOrNull(selectedIndex)?.title,
            summaryColor = OneuixTheme.colors.primary,
            enabled = enabled,
            leading = leading,
            modifier = Modifier.oneuixClickable(enabled = enabled, role = Role.DropdownList) { expanded = true },
        )
        OneuixPopupMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            alignment = Alignment.TopEnd,
            items = entries.mapIndexed { index, entry ->
                OneuixMenuItem(
                    entry.title,
                    checked = index == selectedIndex,
                    summary = entry.summary,
                    icon = entry.icon,
                ) { onSelect(index) }
            },
        )
    }
}

/**
 * 对话框单选（androidx ListPreference 在 One UI 上的样子，对应 miuix 的 Window 版 Dropdown/Spinner）：
 * 行的摘要以主色显示当前项；点按弹出 [OneuixDialog]，里面是单选列表，点某项即选中并带动画关闭，只有一个「取消」按钮。
 */
@Composable
public fun ListPreference(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dialogTitle: String = title,
    summaries: List<String?>? = null,
    enabled: Boolean = true,
    dismissText: String = stringResource(io.github.oneuix.compose.R.string.oneuix_cancel),
) {
    var open by remember { mutableStateOf(false) }
    PreferenceRow(
        title = title,
        summary = entries.getOrNull(selectedIndex),
        summaryColor = OneuixTheme.colors.primary,
        enabled = enabled,
        modifier = modifier.oneuixClickable(enabled = enabled, role = Role.DropdownList) { open = true },
    )
    if (open) {
        OneuixDialog(
            onDismissRequest = { open = false },
            title = dialogTitle,
            buttons = listOf(OneuixDialogButton(dismissText) {}),
        ) {
            val dismiss = LocalOneuixDialogDismiss.current
            entries.forEachIndexed { index, entry ->
                RadioPreference(
                    entry,
                    selected = index == selectedIndex,
                    onSelect = { onSelect(index); dismiss {} },
                    summary = summaries?.getOrNull(index),
                    // 让选项文字与对话框标题的 24dp 起点对齐
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
