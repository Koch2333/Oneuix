package io.github.oneuix.compose.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 底部固定操作条（SecBottomBarButton 的容器）：整宽胶囊按钮，贴底并避开导航栏。
 * 高度沿用 `sec_widget_round_button_min_height` 52dp；外边距取 24dp 安全边距，均为 [D]。
 */
@Composable
public fun OneuixBottomBar(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dimensions = OneuixTheme.dimensions
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = dimensions.minSafeSideMargin, vertical = 12.dp),
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.roundButtonMinHeight),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(dimensions.roundButtonCornerRadius),
            color = OneuixTheme.colors.primary,
            contentColor = OneuixTheme.colors.onPrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, style = OneuixTheme.typography.bodyLarge, maxLines = 1)
            }
        }
    }
}
