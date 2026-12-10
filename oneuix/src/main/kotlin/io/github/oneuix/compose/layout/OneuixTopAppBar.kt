package io.github.oneuix.compose.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 折叠顶栏状态。0 = 完全展开（大标题），1 = 完全收起（普通顶栏）。
 *
 * 实测：展开高 179dp（`settingslib_toolbar_layout_height`）、收起高 64dp
 * （`m3_comp_top_app_bar_small_container_height` / `sesl_action_bar_default_height`）。
 */
@Stable
public class OneuixTopAppBarState(
    public val collapsedHeight: Dp,
    public val expandedHeight: Dp,
) {
    internal var fraction by mutableFloatStateOf(0f)

    public val collapseFraction: Float get() = fraction

    public val height: Dp get() = collapsedHeight + (expandedHeight - collapsedHeight) * (1f - fraction)

    public fun expand() {
        fraction = 0f
    }

    public fun collapse() {
        fraction = 1f
    }

    /** 松手后吸附到展开或收起（One UI 折叠栏不会停在半折叠）。[velocityY] 向上为负，快速甩动按方向、否则按过半判断。 */
    public suspend fun settle(velocityY: Float = 0f) {
        val start = fraction
        if (start <= 0f || start >= 1f) return
        val target = when {
            velocityY < -300f -> 1f
            velocityY > 300f -> 0f
            start > 0.5f -> 1f
            else -> 0f
        }
        androidx.compose.animation.core.animate(
            initialValue = start, targetValue = target,
            animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        ) { value, _ -> fraction = value }
    }
}

@Composable
public fun rememberOneuixTopAppBarState(
    collapsedHeight: Dp = OneuixTheme.dimensions.appBarCollapsedHeight,
    expandedHeight: Dp = OneuixTheme.dimensions.appBarExpandedHeight,
    /** 二级页默认收起（小标题），到顶后继续下拉才展开大标题。 */
    collapsedByDefault: Boolean = false,
): OneuixTopAppBarState = rememberSaveable(
    collapsedHeight, expandedHeight,
    saver = Saver(
        save = { it.collapseFraction },
        restore = { fraction -> OneuixTopAppBarState(collapsedHeight, expandedHeight).also { it.fraction = fraction } },
    ),
) {
    OneuixTopAppBarState(collapsedHeight, expandedHeight).also { if (collapsedByDefault) it.fraction = 1f }
}

/** 只消费改变折叠进度所需的位移，其余还给列表。 */
@Composable
public fun rememberOneuixTopAppBarNestedScrollConnection(
    state: OneuixTopAppBarState,
): NestedScrollConnection {
    val density = LocalDensity.current
    return remember(state, density) {
        object : NestedScrollConnection {
            // 向上滑：先折叠大标题，再滚列表。
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y >= 0f) return Offset.Zero
                val rangePx = with(density) { (state.expandedHeight - state.collapsedHeight).toPx() }
                if (rangePx <= 0f) return Offset.Zero
                val old = state.collapseFraction
                val target = (old - available.y / rangePx).coerceIn(0f, 1f)
                if (target == old) return Offset.Zero
                state.fraction = target
                return Offset(0f, -(target - old) * rangePx)
            }

            // 向下拉：列表先滚，滚到顶后手指继续拉才展开大标题；惯性滑动到顶不展开。
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y <= 0f || source != NestedScrollSource.UserInput) return Offset.Zero
                val rangePx = with(density) { (state.expandedHeight - state.collapsedHeight).toPx() }
                if (rangePx <= 0f) return Offset.Zero
                val old = state.collapseFraction
                val target = (old - available.y / rangePx).coerceIn(0f, 1f)
                if (target == old) return Offset.Zero
                state.fraction = target
                return Offset(0f, -(target - old) * rangePx)
            }

            override suspend fun onPostFling(consumed: androidx.compose.ui.unit.Velocity, available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                state.settle(consumed.y + available.y)
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }
}

/**
 * One UI 折叠顶栏。
 *
 * 结构按 SESL 的 sesl_app_bar.xml：
 * - 64dp 工具栏（返回键、标题、操作按钮）pin 在展开区域的**底部**，紧贴内容；
 * - 展开大标题在工具栏上方的剩余空间里**水平垂直居中**（gravity=center），
 *   左右内边距 24dp（sesl_appbar_extended_title_padding），字号 34sp、有副标题时 30sp，副标题 15sp、间距 4dp；
 * - 折起时大标题淡出、工具栏内 20sp 标题淡入。
 * [headerAction]（首页搜索入口）放在工具栏行的末端。
 */
@Composable
public fun OneuixTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    state: OneuixTopAppBarState = rememberOneuixTopAppBarState(),
    titleAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    compact: Boolean = false,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    headerAction: (@Composable () -> Unit)? = null,
) {
    val dimensions = OneuixTheme.dimensions
    val colors = OneuixTheme.colors
    val centered = titleAlignment == Alignment.CenterHorizontally
    val fraction = if (compact) 1f else state.collapseFraction

    val expandedAlpha = if (compact) 0f else (1f - fraction * 1.6f).coerceIn(0f, 1f)
    val collapsedAlpha = if (compact) 1f else ((fraction - 0.4f) * 1.8f).coerceIn(0f, 1f)
    val titleSize = (
        dimensions.appBarCollapsedTitleSize.value +
            (dimensions.appBarExpandedTitleSize.value - dimensions.appBarCollapsedTitleSize.value) * (1f - fraction)
        ).sp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
            .height(if (compact) dimensions.appBarCollapsedHeight else state.height)
            .padding(top = dimensions.appBarTopPadding),
    ) {
        // 工具栏：pin 在展开区域底部
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(dimensions.appBarCollapsedHeight)
                // 48dp 图标按钮 + 12dp 边距 => 图标外缘距屏幕 24dp（avatar_margin_end），与首页搜索入口一致
                .padding(start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon?.invoke()
            Box(
                modifier = Modifier
                    .weight(1f)
                    // sesl_action_bar_content_inset_with_nav = 60dp（12 + 48 按钮），无返回键时 sesl_action_bar_content_inset = 28dp
                    .padding(start = if (navigationIcon != null) 0.dp else (dimensions.appBarTitleStartInset - 12.dp), end = dimensions.appBarTitleMarginHorizontal),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (collapsedAlpha > 0f) {
                    Text(
                        text = title,
                        fontSize = dimensions.appBarCollapsedTitleSize,
                        lineHeight = (dimensions.appBarCollapsedTitleSize.value * 1.2f).sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        color = colors.onBackground,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.alpha(collapsedAlpha),
                    )
                }
            }
            if (headerAction != null) {
                headerAction()
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }

        // 展开大标题：工具栏上方剩余空间内居中
        if (expandedAlpha > 0f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height((state.height - dimensions.appBarTopPadding - dimensions.appBarCollapsedHeight).coerceAtLeast(0.dp))
                    .wrapContentHeight(Alignment.CenterVertically)
                    .padding(horizontal = dimensions.appBarTitleMarginHorizontal)
                    .alpha(expandedAlpha),
                horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                Text(
                    text = title,
                    fontSize = if (subtitle != null) titleSize * (30f / 34f) else titleSize,
                    lineHeight = (titleSize.value * 1.2f).sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = colors.onBackground,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontSize = dimensions.appBarSubtitleSize,
                        lineHeight = 20.sp,
                        color = colors.onSurfaceVariant,
                        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

    }
}