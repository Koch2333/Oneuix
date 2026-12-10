package io.github.oneuix.compose.component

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * [OneuixFloatingNavigationBar] 的一项，与经典底部导航的 [OneuixNavItem] 相互独立。
 * [selectedIcon]：选中时换用的图标（选中项常用填充版本），为 null 时沿用 [icon]。
 * [badge]：null 无徽标，"" 圆点，其它为文字徽标。
 */
public data class OneuixFloatingNavItem(
    val label: String,
    val icon: (@Composable () -> Unit)? = null,
    val selectedIcon: (@Composable () -> Unit)? = null,
    val badge: String? = null,
)

/**
 * 悬浮导航栏的尺寸，在 Galaxy Z Flip4（One UI 8.0，480dpi）的 Galaxy Store 上用 uiautomator 量得：
 * 栏 304×56dp（4 项）、左右内边距 8dp、每项 72dp、选中胶囊 64×48dp（四周各内缩 4dp，相邻胶囊间隔 8dp）、
 * 图标 24dp、文字 10sp（sesl_bottom_navigation_floating_icon_text_mode_text_size）、栏底距手势条 inset 10dp；
 * 阴影取 sesl_bottom_navigation_floating_elevation 4dp + sesl_bottom_navigation_shadow_color #14000000。
 */
public object OneuixFloatingNavigationDefaults {
    /** 栏高。 */
    public val Height: Dp = 56.dp

    /** 每项宽度（下限）；文字更长时所有项一起变宽，保持等宽。 */
    public val ItemMinWidth: Dp = 72.dp

    /** 栏左右内边距。 */
    public val HorizontalPadding: Dp = 8.dp

    /** 选中胶囊相对单元格四周的内缩。 */
    public val IndicatorInset: Dp = 4.dp

    /** 栏底到系统导航栏（或屏幕底部）的距离。 */
    public val BottomMargin: Dp = 10.dp

    /** 磨砂样式的模糊半径。 */
    public val FrostedBlurRadius: Dp = 40.dp

    /**
     * 悬浮栏压在内容上方，列表需要在底部留出这段空白才能把最后一项滚出来：
     * 系统导航栏 inset + 栏高 + 下边距 + 与内容的间隔。
     */
    @Composable
    public fun contentBottomPadding(): Dp =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Height + BottomMargin + 12.dp
}

/**
 * One UI 的悬浮底部导航栏（Galaxy Store、电话、相册等）：
 * 胶囊形的栏浮在内容上方、水平居中、按内容宽度收缩，带柔和阴影；
 * 选中项是栏内一颗灰色胶囊，文字加粗，图标可换成填充版本（[OneuixFloatingNavItem.selectedIcon]）。
 *
 * 用法：放在页面最外层 Box 的底部（`Modifier.align(Alignment.BottomCenter)`），
 * 自己处理系统导航栏 inset；列表底部用 [OneuixFloatingNavigationDefaults.contentBottomPadding] 留白。
 *
 * 动效按真机录屏：切换时**胶囊不滑动也不渐变**，旧项胶囊直接消失、新项胶囊直接出现；
 * 被点的那一项照常做 One UI 按压反馈（缩到 0.96 并叠一层高亮，松手后约 350ms 回弹、高亮淡出）。
 * 外观有两种：
 * - 默认半透明（同 Galaxy Store）：栏约 77% 不透明，能隐约看到下方内容，不做模糊。
 * - 磨砂（同 Galaxy Wearable 插件）：传入 [backdrop]，把栏身后的内容模糊后作为背景，
 *   需要给下方内容加 [oneuixBackdropSource]；Android 12 以下不支持模糊，自动退回半透明。
 */
@Composable
public fun OneuixFloatingNavigationBar(
    items: List<OneuixFloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: OneuixBackdrop? = null,
) {
    val extras = OneuixTheme.extras
    val defaults = OneuixFloatingNavigationDefaults
    val frosted = backdrop != null && OneuixBackdrop.isSupported
    val blurLayer = rememberGraphicsLayer()
    var barOrigin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = defaults.BottomMargin),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            Modifier
                .width(IntrinsicSize.Max)
                .height(defaults.Height)
                .shadow(4.dp, CircleShape, ambientColor = ShadowColor, spotColor = ShadowColor)
                .clip(CircleShape)
                .then(
                    if (frosted) {
                        Modifier
                            .onGloballyPositioned { barOrigin = it.positionInRoot() }
                            .drawBehind {
                                drawFrostedBackdrop(backdrop!!, blurLayer, barOrigin, defaults.FrostedBlurRadius.toPx(), extras.floatingNavFrostedBackground)
                                drawFrostedOutline(extras.floatingNavFrostedOutline)
                            }
                    } else {
                        Modifier.background(extras.floatingNavBackground)
                    },
                )
                .padding(horizontal = defaults.HorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Box(
                    Modifier
                        .weight(1f)
                        .widthIn(min = defaults.ItemMinWidth)
                        .fillMaxHeight()
                        .padding(defaults.IndicatorInset)
                        .clip(CircleShape)
                        .background(if (selected) extras.floatingNavIndicator else Color.Transparent)
                        .oneuixSelectable(selected = selected, role = Role.Tab, recoil = OneuixRecoil.Button) { onSelect(index) }
                        .padding(horizontal = 4.dp),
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
        }
        Row(verticalAlignment = Alignment.Top) {
            Text(
                item.label,
                fontSize = 10.sp,
                lineHeight = 13.sp,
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

private val ShadowColor = Color(0x14000000)

/** 磨砂栏边缘的渐变描边（basic_token_effect_blur_component_blur_outline_start → end）：上沿最亮，往下淡到透明。 */
private fun DrawScope.drawFrostedOutline(start: Color) {
    val stroke = 1.dp.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(start, start.copy(alpha = 0f))),
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(size.height / 2),
        style = Stroke(stroke),
    )
}
