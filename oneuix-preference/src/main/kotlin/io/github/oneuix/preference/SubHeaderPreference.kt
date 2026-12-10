package io.github.oneuix.preference

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 分组内小标题，对应 SecSubHeaderPreference。放在卡片内部、行与行之间，
 * 与卡片外的 [PreferenceHeader] 区分：这里用强调色、14sp（`TextAppearance.Footer.Title.SettingsLib`）。
 * 内边距沿用行的水平内边距，上下 12/4dp 为 [D] 取值。
 */
@Composable
public fun SubHeaderPreference(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = OneuixTheme.typography.bodyMedium.copy(fontSize = 14.sp),
        color = OneuixTheme.colors.primary,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = OneuixTheme.dimensions.rowPaddingStart, end = OneuixTheme.dimensions.rowPaddingEnd, top = 12.dp, bottom = 4.dp),
    )
}
