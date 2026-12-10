package io.github.oneuix.compose.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * One UI 子标签栏（SeslTabLayout subtab 样式）：
 * 选中项背后是高 40dp、圆角 20dp 的胶囊（sesl_tablayout_subtab_indicator_* / gray_L6 · D4），
 * 文字 15sp（sesl_tab_text_size），选中 text1、未选 text5（sesl_tablayout_text_color_*），标签两侧留白 12dp。
 * 胶囊在标签间滑动：350ms cubic(0.22,0.25,0,1) 为 [D]（SESL 在代码中实现，沿用 recoil 回弹曲线）。
 */
@Composable
public fun OneuixTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = OneuixTheme.extras
    val density = LocalDensity.current
    var width by remember { mutableStateOf(0) }
    val tabWidth = with(density) { (width / tabs.size.coerceAtLeast(1)).toDp() }
    val offset by animateDpAsState(
        tabWidth * selectedIndex,
        tween(OneuixMotion.RecoilReleaseMillis, easing = OneuixMotion.Elastic50),
        label = "tabIndicator",
    )
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .onSizeChanged { width = it.width },
    ) {
        if (width > 0) {
            Box(
                Modifier
                    .offset(x = offset)
                    .width(tabWidth)
                    .height(40.dp)
                    .align(Alignment.CenterStart)
                    .background(extras.tabIndicator, RoundedCornerShape(20.dp)),
            )
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    if (selected) extras.tabTextSelected else extras.tabTextDefault,
                    tween(OneuixMotion.PopupFadeMillis),
                    label = "tabText",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .oneuixSelectable(selected = selected, role = Role.Tab, recoil = OneuixRecoil.None) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
            }
        }
    }
}
