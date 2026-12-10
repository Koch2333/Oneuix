package io.github.oneuix.preference

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 分段按钮 / 横向单选，对应 `settingslib_preference_segmentedbutton` 与 SecHorizontalRadioPreference。
 *
 * 几何沿用 [ActionButtonsPreference] 的圆角胶囊体系（高 52dp、圆角 26dp、列间 8dp）；
 * 选中项用主题强调色填充，其余用 tonal 底色。分段间距为 [D] 取值，待真机复核。
 */
@Composable
public fun SegmentedButtonPreference(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dimensions = OneuixTheme.dimensions
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimensions.rowPaddingStart, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = dimensions.roundButtonMinHeight)
                    .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) { onSelect(index) },
                shape = RoundedCornerShape(dimensions.roundButtonCornerRadius),
                color = if (selected) OneuixTheme.colors.primary else OneuixTheme.extras.tonalButtonBackground,
                contentColor = if (selected) OneuixTheme.colors.onPrimary else OneuixTheme.extras.tonalButtonContent,
            ) {
                Box(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = OneuixTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
