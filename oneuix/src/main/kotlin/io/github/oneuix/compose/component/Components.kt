package io.github.oneuix.compose.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneUIXTheme

@Composable
fun OneUIXButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick, modifier = modifier.heightIn(min = 48.dp), enabled = enabled,
        shape = OneUIXTheme.shapes.extraLarge,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        content = content,
    )
}

@Composable
fun OneUIXCard(
    modifier: Modifier = Modifier,
    shape: Shape = OneUIXTheme.shapes.large,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = modifier, shape = shape, color = OneUIXTheme.colors.surface) {
        Column(content = content)
    }
}

/** Pass null when a parent row owns the toggle semantics and interaction. */
@Composable
fun OneUIXSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked, onCheckedChange = onCheckedChange,
        modifier = modifier, enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = OneUIXTheme.colors.primary,
            checkedThumbColor = OneUIXTheme.colors.onPrimary,
            uncheckedTrackColor = OneUIXTheme.colors.surfaceVariant,
            uncheckedThumbColor = OneUIXTheme.colors.outline,
            uncheckedBorderColor = OneUIXTheme.colors.outline,
        ),
    )
}
