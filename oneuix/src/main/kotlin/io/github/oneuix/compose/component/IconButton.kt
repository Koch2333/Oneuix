package io.github.oneuix.compose.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * 图标按钮（标题栏动作按钮，Base.V29.Widget.AppCompat.ActionButton）：48dp 触控区、圆形 SeslRecoil 高亮、
 * 按下回弹 0.96（stateListAnimator = sesl_recoil_button_selector）。图标建议 24dp。
 */
@Composable
public fun OneuixIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .oneuixClickable(enabled = enabled, role = Role.Button, recoil = OneuixRecoil.Button, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides OneuixTheme.colors.onSurface) { content() }
    }
}
