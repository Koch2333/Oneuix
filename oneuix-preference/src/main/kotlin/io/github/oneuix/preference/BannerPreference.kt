package io.github.oneuix.preference

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 提示等级，对应实测的 banner_background_attention_* / banner_accent_attention_* 两组颜色。
 * [Normal] 用浮层表面色（`banner_background_attention_normal` = system_surface_bright）。
 */
public enum class BannerLevel { Normal, Low, Medium, High }

/**
 * 页面级提示卡，对应 SettingsLib 的 BannerMessagePreference / `settingslib_banner_message.xml`。
 *
 * 实测几何：卡片圆角 28dp（`settingslib_card_background`）、内边距 20/20/20/8dp、
 * 上下外边距 8dp、图标 24dp、标题 20sp、正文 14sp、按钮行右对齐。
 */
@Composable
public fun BannerPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    level: BannerLevel = BannerLevel.Normal,
    icon: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val dimensions = OneuixTheme.dimensions
    val colors = OneuixTheme.colors
    val extras = OneuixTheme.extras
    val background = when (level) {
        BannerLevel.Normal -> colors.surface
        BannerLevel.Low -> extras.bannerBackgroundLow
        BannerLevel.Medium -> extras.bannerBackgroundMedium
        BannerLevel.High -> extras.bannerBackgroundHigh
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(dimensions.bannerCornerRadius),
        color = background,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(
                start = dimensions.bannerPaddingHorizontal,
                end = dimensions.bannerPaddingHorizontal,
                top = dimensions.bannerPaddingTop,
                bottom = dimensions.bannerPaddingBottom,
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(dimensions.bannerIconSize), contentAlignment = Alignment.Center) {
                    icon?.invoke()
                }
                Spacer(Modifier.weight(1f))
                if (onDismiss != null) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        DismissGlyph(color = colors.onSurfaceVariant)
                    }
                }
            }
            Text(
                text = title,
                style = OneuixTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp),
                color = colors.onSurface,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = OneuixTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
            if (actions != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
        }
    }
}

/** `settingslib_ic_cross` 的等价绘制：两条 2dp 斜线，38% 透明度的次要文字色。 */
@Composable
internal fun DismissGlyph(color: Color, size: androidx.compose.ui.unit.Dp = 20.dp) {
    Canvas(Modifier.size(size)) {
        val stroke = 2.dp.toPx()
        val extent = this.size.width
        drawLine(color, Offset(0f, 0f), Offset(extent, extent), stroke)
        drawLine(color, Offset(extent, 0f), Offset(0f, extent), stroke)
    }
}