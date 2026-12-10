package io.github.oneuix.compose.component

import androidx.compose.ui.res.stringResource
import io.github.oneuix.compose.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * One UI 工具栏搜索模式（SeslSearchView 放进 Toolbar 时的样子，对应 miuix 的 SearchBar）。
 *
 * sesl_search_view.xml / dimens：整条高 64dp（sesl_search_view_preferred_height），
 * 左侧返回键，右侧搜索框 44dp 高、圆角 22dp（sesl_search_plate_height / radius），
 * 框内放大镜 24dp、有内容时出现清除键。
 * SESL 搜索文字 21sp（sesl_search_view_search_text_size），手机宽度下改用 19sp [D]。
 *
 * 自带状态栏 inset；出现时自动聚焦并弹出键盘。
 */
@Composable
public fun OneuixSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = stringResource(R.string.oneuix_search),
    onSearch: ((String) -> Unit)? = null,
    autoFocus: Boolean = true,
) {
    val focus = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { focus.requestFocus() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val iconColor = OneuixTheme.colors.onSurface
    Row(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = OneuixTheme.dimensions.appBarTopPadding)
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val backLabel = stringResource(R.string.oneuix_back)
        OneuixIconButton(onClick = onClose, modifier = Modifier.semantics { contentDescription = backLabel }) {
            Canvas(Modifier.size(24.dp)) {
                val s = size.minDimension
                val stroke = 2.dp.toPx()
                val x0 = if (rtl) s * 0.62f else s * 0.38f
                val x1 = if (rtl) s * 0.38f else s * 0.62f
                drawLine(iconColor, Offset(x1, s * 0.2f), Offset(x0, s * 0.5f), stroke, StrokeCap.Round)
                drawLine(iconColor, Offset(x0, s * 0.5f), Offset(x1, s * 0.8f), stroke, StrokeCap.Round)
            }
        }
        Spacer(Modifier.width(4.dp))
        OneuixSearchField(
            value = query,
            onValueChange = onQueryChange,
            hint = hint,
            onSearch = onSearch,
            textSize = 19.sp,
            modifier = Modifier.weight(1f).focusRequester(focus),
        )
    }
}

