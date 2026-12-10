package io.github.oneuix.compose.component

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

/**
 * 磨砂背景的取样源：给"被压在下面的内容"加 [oneuixBackdropSource]，
 * 再把同一个 [OneuixBackdrop] 交给浮在上面的组件（如 [OneuixFloatingNavigationBar]），
 * 后者就能把自己身后那块内容模糊后画成背景——效果同 Galaxy Wearable 插件的底部栏。
 *
 * 内容只录制一次，以 RenderNode 引用的方式被模糊层复用，滚动时不会重复绘制内容。
 * 模糊依赖 RenderEffect，仅 Android 12（API 31）及以上生效，[isSupported] 为 false 时调用方应退回半透明底色。
 * 取样源和使用者必须是兄弟关系（使用者不能画在取样源内部），否则会递归绘制。
 */
@Stable
public class OneuixBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin: Offset by mutableStateOf(Offset.Zero)

    public companion object {
        /** 当前系统是否支持实时模糊（API 31+）。 */
        public val isSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
}

@Composable
public fun rememberOneuixBackdrop(): OneuixBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OneuixBackdrop(layer) }
}

/** 把这块内容录进 [backdrop]，供浮在上方的组件做磨砂背景；内容本身照常显示。 */
public fun Modifier.oneuixBackdropSource(backdrop: OneuixBackdrop): Modifier =
    this
        .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
        .drawWithContent {
            backdrop.layer.record { this@drawWithContent.drawContent() }
            drawLayer(backdrop.layer)
        }

/**
 * 在当前 DrawScope 里画出 [backdrop] 中位于本组件身后的那一块，模糊 [blurRadiusPx] 后再叠一层 [tint]。
 * [selfOrigin] 是本组件在根布局中的位置；[blurLayer] 由调用方 remember，用来承载 RenderEffect。
 */
internal fun DrawScope.drawFrostedBackdrop(
    backdrop: OneuixBackdrop,
    blurLayer: GraphicsLayer,
    selfOrigin: Offset,
    blurRadiusPx: Float,
    tint: Color,
) {
    blurLayer.renderEffect = BlurEffect(blurRadiusPx, blurRadiusPx, TileMode.Clamp)
    val delta = backdrop.origin - selfOrigin
    blurLayer.record { translate(delta.x, delta.y) { drawLayer(backdrop.layer) } }
    drawLayer(blurLayer)
    drawRect(tint)
}
