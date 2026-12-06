package io.github.oneuix.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneUIXTheme

/**
 * 快捷设置宽磁贴（Wi-Fi / 蓝牙 / Smart View 那一类），药丸形。
 *
 * 几何来自 One UI 8.0 真机布局边界测量（docs/device-measurements.md，按 3.0 密度换算）：
 * 高 67dp、全圆角、左侧 48dp 圆形图标（距左 12dp）、图标与文字间约 6dp。
 * 字号 16sp/12sp 与配色为 [D] 估值。开启态图标圆为白底，关闭态为深灰。
 */
@Composable
fun OneUIXTile(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    icon: @Composable () -> Unit,
) {
    val colors = OneUIXTheme.colors
    Surface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier.heightIn(min = 67.dp),
        shape = CircleShape,
        color = colors.surface,
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OneUIXTileIcon(checked = checked, icon = icon)
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(label, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (summary != null) {
                    Text(
                        summary,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** 磁贴的 48dp 圆形图标底：开启态白底，关闭态深灰（[D] 配色）。 */
@Composable
fun OneUIXTileIcon(
    checked: Boolean,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    val colors = OneUIXTheme.colors
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (checked) colors.background else colors.onSurfaceVariant.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) { icon() }
}

/**
 * 底部固定操作条（SecBottomBarButton 的容器）：整宽胶囊按钮，贴底并避开导航栏。
 * 高度沿用 `sec_widget_round_button_min_height` 52dp；外边距取 24dp 安全边距，均为 [D]。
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
            shape = androidx.compose.foundation.shape.RoundedCornerShape(dimensions.roundButtonCornerRadius),
            color = OneUIXTheme.colors.primary,
            contentColor = OneUIXTheme.colors.onPrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(label, style = OneUIXTheme.typography.bodyLarge, maxLines = 1)
            }
        }
    }
}
