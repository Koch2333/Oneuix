package io.github.oneuix.compose.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneUIXTheme

/**
 * 快捷设置磁贴（QS tile）。几何来自 SystemUI：`qs_tile_height` 80dp、
 * `qs_tile_padding` 12dp、`qs_tile_text_size` 14sp。
 * 圆角取 `sesl_rounded_corner_radius`（26dp）是 [D]，开启态用主题强调色。
 */
@Composable
fun OneUIXTile(
    label: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable () -> Unit,
) {
    val colors = OneUIXTheme.colors
    Surface(
        checked = checked,
        onCheckedChange = { onClick() },
        enabled = enabled,
        modifier = modifier.heightIn(min = 80.dp),
        shape = RoundedCornerShape(OneUIXTheme.dimensions.cardCornerRadius),
        color = if (checked) colors.primary else colors.surface,
        contentColor = if (checked) colors.onPrimary else colors.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            icon()
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 底部固定操作条（SecBottomBarButton 的容器）：整宽胶囊按钮，贴底并避开导航栏。
 * 高度沿用 `sec_widget_round_button_min_height` 52dp；外边距取页边距，均为 [D]。
 */
@Composable
fun OneUIXBottomBar(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dimensions = OneUIXTheme.dimensions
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
            shape = RoundedCornerShape(dimensions.roundButtonCornerRadius),
            color = OneUIXTheme.colors.primary,
            contentColor = OneUIXTheme.colors.onPrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, style = OneUIXTheme.typography.bodyLarge, maxLines = 1)
            }
        }
    }
}
