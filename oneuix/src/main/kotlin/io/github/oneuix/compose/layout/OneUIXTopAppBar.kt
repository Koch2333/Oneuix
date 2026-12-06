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
import io.github.oneuix.compose.theme.OneUIXTheme

/**
 * 折叠顶栏状态。0 = 完全展开（大标题），1 = 完全收起（普通顶栏）。
 *
 * 实测：展开高 179dp（`settingslib_toolbar_layout_height`）、收起高 64dp
 * （`m3_comp_top_app_bar_small_container_height` / `sesl_action_bar_default_height`）。
 */
@Stable
class OneUIXTopAppBarState(
    val collapsedHeight: Dp,
    val expandedHeight: Dp,
) {
    internal var fraction by mutableFloatStateOf(0f)

    val collapseFraction: Float get() = fraction

    val height: Dp get() = collapsedHeight + (expandedHeight - collapsedHeight) * (1f - fraction)

    fun expand() {
        fraction = 0f
    }

    fun collapse() {
        fraction = 1f
    }

    /** 松手后吸附到展开或收起（One UI 折叠栏不会停在半折叠）。[velocityY] 向上为负，快速甩动按方向、否则按过半判断。 */
    suspend fun settle(velocityY: Float = 0f) {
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
fun rememberOneUIXTopAppBarState(
    collapsedHeight: Dp = OneUIXTheme.dimensions.appBarCollapsedHeight,
    expandedHeight: Dp = OneUIXTheme.dimensions.appBarExpandedHeight,
    /** 二级页默认收起（小标题），到顶后继续下拉才展开大标题。 */
    collapsedByDefault: Boolean = false,
): OneUIXTopAppBarState = rememberSaveable(
    collapsedHeight, expandedHeight,
    saver = Saver(
        save = { it.collapseFraction },
        restore = { fraction -> OneUIXTopAppBarState(collapsedHeight, expandedHeight).also { it.fraction = fraction } },
    ),
) {
    OneUIXTopAppBarState(collapsedHeight, expandedHeight).also { if (collapsedByDefault) it.fraction = 1f }
}

/** 只消费改变折叠进度所需的位移，其余还给列表。 */
@Composable
fun rememberOneUIXTopAppBarNestedScrollConnection(
    state: OneUIXTopAppBarState,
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
 * 结构与实测布局一致：`collapsing_toolbar_content_layout.xml` 的工具栏是
 * `layout_collapseMode="pin"`，因此**返回键与操作按钮固定在最上方 64dp 栏内**；
 * 展开的大标题位于下方（`expanded_title_margin_start/end = 24dp`、`expanded_title_margin_bottom = 32dp`），
 * 折起时与栏内标题交叉淡入淡出（36dp → 20dp，`CollapsingToolbarTitle.Expanded/Collapsed`）。
 * 首页把搜索入口放右下（`headerAction`，`search_bar_margin` = 16dp），
 * 二级页按 app-bar 文档的“Action button (Search)”放右上（`actions`）。
 */
@Composable
fun OneUIXTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    state: OneUIXTopAppBarState = rememberOneUIXTopAppBarState(),
    titleAlignment: Alignment.Horizontal = Alignment.Start,
    compact: Boolean = false,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    headerAction: (@Composable () -> Unit)? = null,
) {
    val dimensions = OneUIXTheme.dimensions
    val colors = OneUIXTheme.colors
    val centered = titleAlignment == Alignment.CenterHorizontally
    val fraction = if (compact) 1f else state.collapseFraction

    val expandedAlpha = if (compact) 0f else (1f - fraction * 1.6f).coerceIn(0f, 1f)
    val collapsedAlpha = if (compact) 1f else ((fraction - 0.4f) * 1.8f).coerceIn(0f, 1f)
    val titleSize = (
        dimensions.appBarCollapsedTitleSize.value +
            (dimensions.appBarExpandedTitleSize.value - dimensions.appBarCollapsedTitleSize.value) * (1f - fraction)
        ).sp
    val titleStart = when {
        centered -> dimensions.appBarTitleMarginHorizontal
        compact -> 8.dp
        else -> dimensions.appBarTitleStartInset
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
            .height(if (compact) dimensions.appBarCollapsedHeight else state.height)
            .padding(top = dimensions.appBarTopPadding),
    ) {
        // 顶部栏：返回键 / 操作按钮固定在此（layout_collapseMode="pin"）
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(dimensions.appBarCollapsedHeight)
                .padding(start = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (centered) 20.dp else (titleStart - 8.dp).coerceAtLeast(0.dp), end = dimensions.appBarTitleMarginHorizontal),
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
            if (headerAction != null && collapsedAlpha > 0f) {
                Box(Modifier.padding(end = 16.dp).alpha(collapsedAlpha)) { headerAction() }
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }

        // 展开态位于观看区中央；收起态独立使用左对齐标题。
        if (expandedAlpha > 0f) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = dimensions.appBarTitleMarginHorizontal)
                    .alpha(expandedAlpha),
                horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                Text(
                    text = title,
                    fontSize = titleSize,
                    lineHeight = (titleSize.value * 1.2f).sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = colors.onBackground,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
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

        // 首页式搜索入口：右下（search_bar_margin = 16dp、avatar_margin_end = 24dp）
        if (headerAction != null && expandedAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = dimensions.appBarSearchActionMarginEnd,
                        bottom = dimensions.appBarSearchActionBottomMargin,
                    )
                    .alpha(expandedAlpha),
            ) { headerAction() }
        }
    }
}