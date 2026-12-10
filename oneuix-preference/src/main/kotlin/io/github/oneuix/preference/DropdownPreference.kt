package io.github.oneuix.preference

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import io.github.oneuix.compose.component.OneuixMenuItem
import io.github.oneuix.compose.component.OneuixPopupMenu
import io.github.oneuix.compose.component.oneuixClickable
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 下拉选择行（SeslDropDownPreference / SettingsSpinnerPreference）：
 * 摘要以主色显示当前选项；点按在行尾弹出 [OneuixPopupMenu]，当前项以主色标出。
 */
@Composable
public fun DropdownPreference(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        PreferenceRow(
            title = title,
            summary = entries.getOrNull(selectedIndex),
            summaryColor = OneuixTheme.colors.primary,
            enabled = enabled,
            modifier = Modifier.oneuixClickable(enabled = enabled, role = Role.DropdownList) { expanded = true },
        )
        OneuixPopupMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            alignment = Alignment.TopEnd,
            items = entries.mapIndexed { index, entry ->
                OneuixMenuItem(entry, checked = index == selectedIndex) { onSelect(index) }
            },
        )
    }
}
