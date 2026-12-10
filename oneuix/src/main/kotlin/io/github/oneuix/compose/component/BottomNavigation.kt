package io.github.oneuix.compose.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme

/** 底部导航的一项。[icon] 为 null 时走纯文字模式。[badge]：null 无徽标，"" 圆点，其它为文字徽标。 */
public data class OneuixNavItem(
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val badge: String? = null,
)

/**
 * One UI 底部导航（SeslBottomNavigationView），尺寸取自 sesl_bottom_navigation_*：
 * - 文字模式：高 56dp、文字 18sp（选中 text1 加粗，未选 text4）
 * - 图标模式：高 60dp、图标 24dp、文字 12sp
 * - 背景 gray_L3 / D1，按下为圆角高亮（sesl_bottom_navigation_recoil_background_*）+ 0.96 回弹
 * - 每项最小宽 56dp、最大宽 96dp（图标模式）；圆点徽标 6dp
 */
@Composable
public fun OneuixBottomNavigation(
    items: List<OneuixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = OneuixTheme.extras
    val iconMode = items.any { it.icon != null }
    Row(
        modifier
            .fillMaxWidth()
            .background(extras.bottomNavBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(if (iconMode) 60.dp else 56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val color by animateColorAsState(
                if (selected) OneuixTheme.colors.onSurface else extras.bottomNavContent,
                tween(OneuixMotion.PopupFadeMillis),
                label = "navColor",
            )
            Box(
                Modifier
                    .weight(1f)
                    .widthIn(min = 56.dp)
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .oneuixSelectable(selected = selected, role = Role.Tab, recoil = OneuixRecoil.Button) { onSelect(index) }
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (item.icon != null) {
                        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                            CompositionLocalProvider(LocalContentColor provides color) { item.icon.invoke() }
                        }
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            item.label,
                            fontSize = if (iconMode) 12.sp else 18.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = color,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.badge != null) {
                            Spacer(Modifier.width(3.dp))
                            OneuixBadge(
                                modifier = Modifier.padding(top = if (item.badge.isEmpty()) 2.dp else 0.dp),
                                text = item.badge.ifEmpty { null },
                            )
                        }
                    }
                }
            }
        }
    }
}
