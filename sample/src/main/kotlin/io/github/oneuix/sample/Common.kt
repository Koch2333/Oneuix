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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.oneuixScrollbar
import io.github.oneuix.compose.component.OneuixIconButton
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.component.OneuixIcon
import io.github.oneuix.compose.component.OneuixIcons
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.PreferenceGroup

enum class GlyphKind { Home, Palette, Text, Settings, Back, Search, More, Info }

/**
 * 示例里用到的图标（不引入图标库）。返回 / 搜索 / 更多走库的 [OneuixIcon]：三星设备上是系统图标。
 * 导航图标三星没有放进系统（各应用自带），这里按 One UI 的风格自己画：圆角线条，选中时用填充版本（[filled]）。
 */
@Composable
fun Glyph(kind: GlyphKind, modifier: Modifier = Modifier, filled: Boolean = false) {
    when (kind) {
        GlyphKind.Back -> return OneuixIcon(OneuixIcons.Back, contentDescription = null, modifier = modifier)
        GlyphKind.Search -> return OneuixIcon(OneuixIcons.Search, contentDescription = null, modifier = modifier)
        GlyphKind.More -> return OneuixIcon(OneuixIcons.More, contentDescription = null, modifier = modifier)
        else -> Unit
    }
    val color = LocalContentColor.current
    // 填充版本要镂空（BlendMode.Clear），需要离屏图层，否则会把窗口背景一起挖穿
    val layer = if (filled) Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen } else Modifier
    Canvas(modifier.size(24.dp).then(layer)) {
        val s = size.minDimension
        val w = 1.7.dp.toPx()
        val line = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Float, y: Float) = Offset(s * x, s * y)
        when (kind) {
            GlyphKind.Home -> {
                // 圆角屋顶的房子，门洞在填充版本里镂空
                val house = Path().apply {
                    moveTo(s * 0.17f, s * 0.44f)
                    lineTo(s * 0.5f, s * 0.16f)
                    lineTo(s * 0.83f, s * 0.44f)
                    lineTo(s * 0.83f, s * 0.80f)
                    quadraticTo(s * 0.83f, s * 0.86f, s * 0.77f, s * 0.86f)
                    lineTo(s * 0.23f, s * 0.86f)
                    quadraticTo(s * 0.17f, s * 0.86f, s * 0.17f, s * 0.80f)
                    close()
                }
                if (filled) {
                    drawPath(house, color)
                    drawPath(house, color, style = line)
                    drawRoundRect(Color.Transparent, p(0.42f, 0.58f), Size(s * 0.16f, s * 0.28f), CornerRadius(s * 0.05f), blendMode = BlendMode.Clear)
                } else {
                    drawPath(house, color, style = line)
                    drawLine(color, p(0.42f, 0.86f), p(0.42f, 0.64f), w, StrokeCap.Round)
                    drawLine(color, p(0.42f, 0.64f), p(0.58f, 0.64f), w, StrokeCap.Round)
                    drawLine(color, p(0.58f, 0.64f), p(0.58f, 0.86f), w, StrokeCap.Round)
                }
            }
            GlyphKind.Palette -> {
                val dots = listOf(p(0.36f, 0.38f), p(0.58f, 0.32f), p(0.70f, 0.52f), p(0.38f, 0.62f))
                if (filled) {
                    drawCircle(color, s * 0.38f, p(0.5f, 0.5f))
                    dots.forEach { drawCircle(Color.Transparent, s * 0.065f, it, blendMode = BlendMode.Clear) }
                } else {
                    drawCircle(color, s * 0.36f, p(0.5f, 0.5f), style = line)
                    dots.forEach { drawCircle(color, s * 0.055f, it) }
                }
            }
            GlyphKind.Text -> {
                val tw = if (filled) w * 1.6f else w
                drawLine(color, p(0.22f, 0.22f), p(0.78f, 0.22f), tw, StrokeCap.Round)
                drawLine(color, p(0.5f, 0.22f), p(0.5f, 0.80f), tw, StrokeCap.Round)
            }
            GlyphKind.Settings -> {
                // 齿轮：8 个圆角齿 + 中心孔
                val teeth = 8
                val gear = Path().apply {
                    for (i in 0 until teeth * 2) {
                        val a = Math.PI * i / teeth
                        val r = if (i % 2 == 0) 0.40f else 0.31f
                        val x = (0.5f + r * kotlin.math.cos(a).toFloat()) * s
                        val y = (0.5f + r * kotlin.math.sin(a).toFloat()) * s
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                if (filled) {
                    drawPath(gear, color)
                    drawPath(gear, color, style = line)
                    drawCircle(Color.Transparent, s * 0.12f, p(0.5f, 0.5f), blendMode = BlendMode.Clear)
                } else {
                    drawPath(gear, color, style = line)
                    drawCircle(color, s * 0.12f, p(0.5f, 0.5f), style = line)
                }
            }
            GlyphKind.Info -> {
                drawCircle(color, s * 0.38f, p(0.5f, 0.5f), style = line)
                drawCircle(color, s * 0.055f, p(0.5f, 0.32f))
                drawLine(color, p(0.5f, 0.46f), p(0.5f, 0.7f), w, StrokeCap.Round)
            }
            GlyphKind.Back, GlyphKind.Search, GlyphKind.More -> Unit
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
