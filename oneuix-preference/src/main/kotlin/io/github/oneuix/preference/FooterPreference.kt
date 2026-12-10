package io.github.oneuix.preference

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 说明段，对应 SettingsLib 的 FooterPreference / `preference_footer.xml`。
 *
 * 实测几何：行高 58.5dp（`sesl_list_preferred_item_height`）、
 * 文本上 16dp / 下 8dp、图标槽最小宽 56dp + 尾 12dp、正文用 textColorSecondary。
 */
@Composable
public fun FooterPreference(
    text: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
) {
    val dimensions = OneuixTheme.dimensions
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensions.footerMinHeight)
            .padding(start = dimensions.rowPaddingStart, end = dimensions.rowPaddingStart),
        verticalAlignment = Alignment.Top,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .widthIn(min = dimensions.iconFrameMinWidth)
                    .padding(top = dimensions.footerTextPaddingTop, end = 12.dp),
                contentAlignment = Alignment.TopStart,
            ) { icon() }
        }
        Text(
            text = text,
            style = OneuixTheme.typography.bodyMedium,
            color = OneuixTheme.colors.onSurfaceVariant,
            modifier = Modifier.padding(
                top = dimensions.footerTextPaddingTop,
                bottom = dimensions.footerTextPaddingBottom,
            ),
        )
    }
}