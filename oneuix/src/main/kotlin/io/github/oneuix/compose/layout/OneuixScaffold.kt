package io.github.oneuix.compose.layout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 页面骨架：自绘折叠顶栏 + Material3 Scaffold 的侵入与 Insets 处理。
 *
 * 内容区通过 [content] 拿到 PaddingValues（顶部为当前顶栏高度），
 * 因此请把内边距应用到 `LazyColumn` 或 `verticalScroll` 的容器上，让列表随顶栏折叠上移。
 *
 * 首页式大标题用 `titleAlignment = Alignment.CenterHorizontally`（对应设置首页），
 * 二级页保持默认的起点对齐。
 */
@Composable
public fun OneuixScaffold(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    subtitle: String? = null,
    titleAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    compact: Boolean = false,
    collapsedByDefault: Boolean = false,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    // Reference screenshot: viewing area ends at roughly 39% of the portrait window.
    // This is a screenshot calibration, not a ratio specified by Samsung's basic layout page.
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val expandedHeight = (configuration.screenHeightDp.dp * 0.39f -
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
        .coerceIn(220.dp, 420.dp)
    val state = rememberOneuixTopAppBarState(expandedHeight = expandedHeight, collapsedByDefault = collapsedByDefault)
    val connection = rememberOneuixTopAppBarNestedScrollConnection(state)
    Scaffold(
        modifier = modifier.nestedScroll(connection),
        containerColor = OneuixTheme.colors.background,
        contentColor = OneuixTheme.colors.onBackground,
        topBar = {
            OneuixTopAppBar(
                title = title,
                subtitle = subtitle,
                state = state,
                titleAlignment = titleAlignment,
                compact = compact,
                navigationIcon = navigationIcon,
                actions = actions,
                headerAction = headerAction,
            )
        },
        content = { padding ->
            // Samsung Grid system: keep content out of the camera cutout in landscape.
            val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
            val cutout = WindowInsets.displayCutout.asPaddingValues()
            content(
                PaddingValues(
                    start = padding.calculateStartPadding(layoutDirection) + cutout.calculateStartPadding(layoutDirection),
                    top = padding.calculateTopPadding(),
                    end = padding.calculateEndPadding(layoutDirection) + cutout.calculateEndPadding(layoutDirection),
                    bottom = padding.calculateBottomPadding(),
                ),
            )
        },
    )
}