package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.oneuixScrollbar
import io.github.oneuix.compose.component.OneuixIconButton
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.PreferenceGroup

/** 示例里用到的简笔图标（不引入图标库）。 */
enum class GlyphKind { Home, Palette, Text, Settings, Back, Search, More, Info }

@Composable
fun Glyph(kind: GlyphKind, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier.size(24.dp)) {
        val s = size.minDimension
        val w = 1.8.dp.toPx()
        val stroke = Stroke(w, cap = StrokeCap.Round)
        when (kind) {
            GlyphKind.Home -> {
                drawLine(color, Offset(s * 0.15f, s * 0.45f), Offset(s * 0.5f, s * 0.15f), w, StrokeCap.Round)
                drawLine(color, Offset(s * 0.5f, s * 0.15f), Offset(s * 0.85f, s * 0.45f), w, StrokeCap.Round)
                drawRoundRect(color, Offset(s * 0.25f, s * 0.4f), Size(s * 0.5f, s * 0.45f), CornerRadius(3.dp.toPx()), style = stroke)
            }
            GlyphKind.Palette -> {
                drawCircle(color, s * 0.36f, Offset(s / 2, s / 2), style = stroke)
                drawCircle(color, s * 0.06f, Offset(s * 0.38f, s * 0.36f))
                drawCircle(color, s * 0.06f, Offset(s * 0.6f, s * 0.36f))
                drawCircle(color, s * 0.06f, Offset(s * 0.34f, s * 0.58f))
            }
            GlyphKind.Text -> {
                drawLine(color, Offset(s * 0.2f, s * 0.22f), Offset(s * 0.8f, s * 0.22f), w, StrokeCap.Round)
                drawLine(color, Offset(s * 0.5f, s * 0.22f), Offset(s * 0.5f, s * 0.82f), w, StrokeCap.Round)
            }
            GlyphKind.Settings -> {
                drawCircle(color, s * 0.13f, Offset(s / 2, s / 2), style = stroke)
                drawCircle(color, s * 0.34f, Offset(s / 2, s / 2), style = stroke)
            }
            GlyphKind.Back -> {
                drawLine(color, Offset(s * 0.62f, s * 0.18f), Offset(s * 0.30f, s * 0.5f), w * 1.1f, StrokeCap.Round)
                drawLine(color, Offset(s * 0.30f, s * 0.5f), Offset(s * 0.62f, s * 0.82f), w * 1.1f, StrokeCap.Round)
            }
            GlyphKind.Search -> {
                drawCircle(color, s * 0.28f, Offset(s * 0.43f, s * 0.43f), style = stroke)
                drawLine(color, Offset(s * 0.64f, s * 0.64f), Offset(s * 0.86f, s * 0.86f), w, StrokeCap.Round)
            }
            GlyphKind.More -> repeat(3) { i -> drawCircle(color, s * 0.07f, Offset(s / 2, s * (0.25f + 0.25f * i))) }
            GlyphKind.Info -> {
                drawCircle(color, s * 0.38f, Offset(s / 2, s / 2), style = stroke)
                drawCircle(color, s * 0.055f, Offset(s / 2, s * 0.32f))
                drawLine(color, Offset(s / 2, s * 0.46f), Offset(s / 2, s * 0.7f), w, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    OneuixIconButton(onClick = onClick) { Glyph(GlyphKind.Back) }
}

/** 一级页：居中大标题、可折叠。 */
@Composable
fun TabPage(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    OneuixScaffold(title = title, subtitle = subtitle, actions = actions) { insets ->
        PageList(insets, content)
    }
}

/** 列表底部留白：普通底部导航时 24dp，悬浮导航栏时由外层提供栏的高度。 */
val LocalListBottomPadding = androidx.compose.runtime.compositionLocalOf { 24.dp }

@Composable
fun PageList(insets: PaddingValues, content: LazyListScope.() -> Unit) {
    val state = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(
        state = state,
        modifier = Modifier.fillMaxSize().padding(insets).oneuixScrollbar(state),
        contentPadding = PaddingValues(start = OneuixTheme.dimensions.pagePadding, end = OneuixTheme.dimensions.pagePadding, bottom = LocalListBottomPadding.current),
        verticalArrangement = Arrangement.spacedBy(OneuixTheme.dimensions.groupSpacing),
        content = content,
    )
}

/** 一个"小标题 + 卡片"分组，对应 miuix example 的 xxxSection()。 */
fun LazyListScope.section(title: String?, content: @Composable ColumnScope.() -> Unit) {
    item(key = title ?: content.hashCode()) { PreferenceGroup(title = title, content = content) }
}

/** 标题来自字符串资源的分组。 */
fun LazyListScope.section(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    item(key = "res:$title") { PreferenceGroup(title = stringResource(title), content = content) }
}

/** 卡片内放非行式内容时的内边距。 */
@Composable
fun Padded(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = OneuixTheme.dimensions.rowPaddingStart, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}
