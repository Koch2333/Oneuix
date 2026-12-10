package io.github.oneuix.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneuixRadioButton
import io.github.oneuix.compose.component.OneuixRecoil
import io.github.oneuix.compose.component.oneuixSelectable
import io.github.oneuix.compose.theme.OneuixTheme

/** [ThemeSelectPreference] 的一个选项。 */
public data class ThemeOption(
    val label: String,
    val selected: Boolean,
    val onSelect: () -> Unit,
    val preview: @Composable () -> Unit,
)

/**
 * 浅色 / 黑暗 模式选择卡，对应设置 → 显示 顶部的主题选择。
 *
 * 真机实测（docs/device-measurements.md）：选项等宽分列，每列自上而下是
 * 预览图（约 119×84dp）、标签（17sp）、单选控件（32dp）。预览圆角 16dp 为粗估 [D]。
 */
@Composable
public fun ThemeSelectPreference(
    options: List<ThemeOption>,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        options.forEach { option ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    // 同设置 sec_radio_preference_item：整格是一个按压区域（SeslRecoilDrawable，平的高亮 + 轻微缩小，无涟漪）
                    .oneuixSelectable(selected = option.selected, role = Role.RadioButton, recoil = OneuixRecoil.List, onClick = option.onSelect)
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                option.preview()
                Spacer(Modifier.height(8.dp))
                Text(option.label, style = OneuixTheme.typography.bodyLarge, color = OneuixTheme.colors.onSurface)
                Spacer(Modifier.height(8.dp))
                OneuixRadioButton(selected = option.selected)
            }
        }
    }
}

/** 默认的主题预览图：一块带两行圆点列表的小屏幕示意。纯绘制，不含任何 Samsung 素材。 */
@Composable
public fun ThemePreviewMock(dark: Boolean, modifier: Modifier = Modifier) {
    val frame = if (dark) Color(0xFF34373B) else Color(0xFFDCE0E3)
    val card = if (dark) Color(0xFF5A5E64) else Color.White
    val line = if (dark) Color(0xFF8A8E95) else Color(0xFFD0D0D0)
    Box(
        modifier = modifier
            .size(width = 119.dp, height = 84.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(frame)
            .padding(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(card).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(2) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(OneuixTheme.colors.primary))
                    Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(line))
                }
            }
        }
    }
}
