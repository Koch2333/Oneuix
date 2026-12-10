package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * [OneuixFloatingNavigationBar] 的一项，与经典底部导航的 [OneuixNavItem] 相互独立。
 * [selectedIcon]：选中时换用的图标（One UI 9 选中项常用填充版本），为 null 时沿用 [icon]。
 * [badge]：null 无徽标，"" 圆点，其它为文字徽标。
 */
public data class OneuixFloatingNavItem(
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val selectedIcon: (@Composable () -> Unit)? = null,
    val badge: String? = null,
)

/** One UI 9 悬浮导航栏的尺寸。 */
public object OneuixFloatingNavigationDefaults {
    /** 栏高（含选中胶囊四周的内缩）。 */
    public val Height: Dp = 69.dp

    /** 每项最小宽度；文字更长时所有项一起变宽，保持等宽。 */
    public val ItemMinWidth: Dp = 90.dp

    /** 选中胶囊相对单元格四周的内缩。 */
    public val IndicatorInset: Dp = 5.dp

    /** 栏底到系统导航栏（或屏幕底部）的距离。 */
    public val BottomMargin: Dp = 12.dp

    /**
     * 悬浮栏压在内容上方，列表需要在底部留出这段空白才能把最后一项滚出来：
     * 系统导航栏 inset + 栏高 + 下边距 + 与内容的间隔。
     */
    @Composable
    public fun contentBottomPadding(): Dp =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Height + BottomMargin + 12.dp
}

/**
 * One UI 9 的悬浮底部导航栏（电话、相册、Galaxy Store 等系统应用）：
 * 胶囊形的栏浮在内容上方、水平居中、按内容宽度收缩，带柔和阴影；
 * 选中项是栏内一颗灰色胶囊，文字加粗，图标可换成填充版本（[OneuixFloatingNavItem.selectedIcon]）。
 *
 * 用法：放在页面最外层 Box 的底部（`Modifier.align(Alignment.BottomCenter)`），
 * 自己处理系统导航栏 inset；列表底部用 [OneuixFloatingNavigationDefaults.contentBottomPadding] 留白。
 *
 * 尺寸由 One UI 9 截图量得（480dp 宽屏幕）：栏高约 69dp、每项约 90dp、胶囊内缩约 5dp、文字 12sp，均为 [D]。
 * 切换时胶囊滑到新位置：前沿先到、后沿跟上，滑动途中略微拉长。
 */
@Composable
public fun OneuixFloatingNavigationBar(
    items: List<OneuixFloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = OneuixTheme.extras
    val defaults = OneuixFloatingNavigationDefaults

    // 胶囊的左右两端分别动画：朝哪边移动，哪边的端点先到
    val start = remember { Animatable(selectedIndex.toFloat()) }
    val end = remember { Animatable(selectedIndex.toFloat()) }
    LaunchedEffect(selectedIndex) {
        val target = selectedIndex.toFloat()
        val forward = target > start.value
        val fast = tween<Float>(OneuixMotion.PageCloseMillis - 100, easing = OneuixMotion.Elastic50)
        val slow = tween<Float>(OneuixMotion.PageOpenMillis, easing = OneuixMotion.Elastic50)
        launch { start.animateTo(target, if (forward) slow else fast) }
        launch { end.animateTo(target, if (forward) fast else slow) }
    }

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = defaults.BottomMargin),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val indicator = extras.floatingNavIndicator
        Row(
            Modifier
                .width(IntrinsicSize.Max)
                .height(defaults.Height)
                .shadow(16.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.12f))
                .clip(CircleShape)
                .background(extras.floatingNavBackground)
                .drawBehind {
                    if (items.isEmpty()) return@drawBehind
                    val cell = size.width / items.size
                    val inset = defaults.IndicatorInset.toPx()
                    val left = min(start.value, end.value) * cell + inset
                    val right = (max(start.value, end.value) + 1f) * cell - inset
                    val height = size.height - inset * 2
                    drawRoundRect(
                        color = indicator,
                        topLeft = Offset(left, inset),
                        size = Size(right - left, height),
                        cornerRadius = CornerRadius(height / 2f),
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                // 只做回弹缩放、不叠按压高亮：滑动中的胶囊本身就是反馈，叠一层会在交汇处发深
                val source = remember { MutableInteractionSource() }
                val pressed by source.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    if (pressed) OneuixMotion.RecoilScaleButton else 1f,
                    if (pressed) tween(OneuixMotion.RecoilPressMillis, easing = OneuixMotion.RecoilPress)
                    else tween(OneuixMotion.RecoilReleaseMillis, easing = OneuixMotion.Elastic50),
                    label = "navRecoil",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .widthIn(min = defaults.ItemMinWidth)
                        .fillMaxHeight()
                        .padding(defaults.IndicatorInset)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(CircleShape)
                        .selectable(selected = selected, interactionSource = source, indication = null, role = Role.Tab) { onSelect(index) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    FloatingNavItemContent(item, selected)
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItemContent(item: OneuixFloatingNavItem, selected: Boolean) {
    val color = OneuixTheme.colors.onSurface
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val icon = if (selected) item.selectedIcon ?: item.icon else item.icon
        if (icon != null) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                CompositionLocalProvider(LocalContentColor provides color) { icon() }
            }
            Spacer(Modifier.height(3.dp))
        }
        Row(verticalAlignment = Alignment.Top) {
            Text(
                item.label,
                fontSize = 12.sp,
                lineHeight = 16.sp,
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
