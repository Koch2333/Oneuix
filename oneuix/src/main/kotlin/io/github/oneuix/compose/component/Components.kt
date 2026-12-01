package io.github.oneuix.compose.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneUIXTheme

/** 实测 sesl_button_corner_radius = 18dp、sesl_button_text_size = 15sp（labelLarge）。 */
@Composable
fun OneUIXButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick, modifier = modifier.heightIn(min = OneUIXTheme.dimensions.buttonMinHeight), enabled = enabled,
        shape = RoundedCornerShape(OneUIXTheme.dimensions.buttonCornerRadius),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        content = content,
    )
}

@Composable
fun OneUIXCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(OneUIXTheme.dimensions.cardCornerRadius),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier, shape = shape, color = OneUIXTheme.colors.surface) {
        Column(content = content)
    }
}

/**
 * Pass null when a parent row owns the toggle semantics and interaction.
 * 颜色取自实测 sesl_switch_*（轨道/描边见 OneUIXTheme.extras）。
 */
@Composable
fun OneUIXSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extras = OneUIXTheme.extras
    Switch(
        checked = checked, onCheckedChange = onCheckedChange,
        modifier = modifier, enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = OneUIXTheme.colors.primary,
            checkedThumbColor = OneUIXTheme.colors.onPrimary,
            uncheckedTrackColor = extras.switchTrackOff,
            uncheckedThumbColor = OneUIXTheme.colors.surface,
            uncheckedBorderColor = extras.switchThumbOffStroke,
            disabledCheckedTrackColor = OneUIXTheme.colors.surfaceVariant,
            disabledCheckedThumbColor = OneUIXTheme.colors.surface,
            disabledUncheckedTrackColor = extras.switchTrackOff,
            disabledUncheckedThumbColor = OneUIXTheme.colors.surface,
        ),
    )
}