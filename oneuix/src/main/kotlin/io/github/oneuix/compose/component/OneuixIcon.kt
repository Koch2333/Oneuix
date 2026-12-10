package io.github.oneuix.compose.component

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.LayoutDirection as AndroidLayoutDirection
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.LocalSystemIcons

/**
 * One UI 常用的系统图标。三星设备的 framework-res 里带有这些图标（[samsungName]），
 * [OneuixIcon] 在设备上找得到时直接用系统的，找不到（非三星设备）时画内置的简笔版本。
 * 图标只是运行时从系统按名字取用，库里不包含三星的图标素材。
 */
public enum class OneuixIcons(internal val samsungName: String) {
    /** 返回（随 RTL 镜像）。 */
    Back("sem_ic_ab_back_mtrl"),

    /** 更多（⋮）。 */
    More("sem_ic_ab_more_material"),

    /** 搜索。 */
    Search("tw_ic_search_api_material"),

    /** 清除输入。 */
    Clear("tw_ic_clear_search_api_material"),
}

/**
 * 24dp 的图标位。系统图标按其固有尺寸居中绘制（例如三星的返回箭头为 10×20dp），并统一着色为 [tint]。
 * 可用 `OneuixTheme(systemIcons = false)` 关闭系统图标、始终使用内置版本。
 */
@Composable
public fun OneuixIcon(
    icon: OneuixIcons,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val context = LocalContext.current
    val useSystem = LocalSystemIcons.current
    val drawable = remember(icon, context, useSystem) { if (useSystem) loadSystemDrawable(context, icon.samsungName) else null }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val semantics = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription; role = Role.Image }
    } else {
        Modifier
    }
    Canvas(modifier.then(semantics).size(24.dp)) {
        if (drawable != null) {
            val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: size.width.toInt()
            val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: size.height.toInt()
            val left = ((size.width - w) / 2).toInt()
            val top = ((size.height - h) / 2).toInt()
            drawable.setBounds(left, top, left + w, top + h)
            drawable.setTint(tint.toArgb())
            drawable.layoutDirection = if (rtl) AndroidLayoutDirection.RTL else AndroidLayoutDirection.LTR
            drawIntoCanvas { drawable.draw(it.nativeCanvas) }
        } else {
            drawFallback(icon, tint, rtl)
        }
    }
}

@SuppressLint("DiscouragedApi")
private fun loadSystemDrawable(context: Context, name: String): Drawable? = runCatching {
    val id = context.resources.getIdentifier(name, "drawable", "android")
    if (id == 0) null else context.getDrawable(id)?.mutate()
}.getOrNull()

private fun DrawScope.drawFallback(icon: OneuixIcons, color: Color, rtl: Boolean) {
    val s = size.minDimension
    val w = 2.dp.toPx()
    when (icon) {
        OneuixIcons.Back -> {
            val x0 = if (rtl) s * 0.62f else s * 0.38f
            val x1 = if (rtl) s * 0.38f else s * 0.62f
            drawLine(color, Offset(x1, s * 0.2f), Offset(x0, s * 0.5f), w, StrokeCap.Round)
            drawLine(color, Offset(x0, s * 0.5f), Offset(x1, s * 0.8f), w, StrokeCap.Round)
        }
        OneuixIcons.More -> repeat(3) { i -> drawCircle(color, s * 0.07f, Offset(s / 2, s * (0.25f + 0.25f * i))) }
        OneuixIcons.Search -> {
            drawCircle(color, s * 0.28f, Offset(s * 0.43f, s * 0.43f), style = Stroke(w * 0.9f))
            drawLine(color, Offset(s * 0.64f, s * 0.64f), Offset(s * 0.86f, s * 0.86f), w * 0.9f, StrokeCap.Round)
        }
        OneuixIcons.Clear -> {
            drawLine(color, Offset(s * 0.3f, s * 0.3f), Offset(s * 0.7f, s * 0.7f), w * 0.8f, StrokeCap.Round)
            drawLine(color, Offset(s * 0.7f, s * 0.3f), Offset(s * 0.3f, s * 0.7f), w * 0.8f, StrokeCap.Round)
        }
    }
}
