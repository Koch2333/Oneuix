package io.github.oneuix.preference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.component.oneuixClickable
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * "了解更多"式提示链接（对应 SecTipLinkView / `TextAppearance.Footer.Title.SettingsLib`）。
 * 14sp + 主题强调色；通常放在 [FooterPreference] 之后。触控高度不小于 48dp。
 */
@Composable
public fun TipLinkPreference(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = OneuixTheme.dimensions
    Text(
        text = text,
        style = OneuixTheme.typography.bodyMedium.copy(fontSize = 14.sp),
        color = OneuixTheme.colors.primary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .oneuixClickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = dimensions.rowPaddingStart, vertical = dimensions.footerTextPaddingBottom),
    )
}
