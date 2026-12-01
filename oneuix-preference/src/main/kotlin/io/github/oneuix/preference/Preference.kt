package io.github.oneuix.preference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneUIXCard
import io.github.oneuix.compose.component.OneUIXSwitch
import io.github.oneuix.compose.theme.OneUIXTheme

@Composable
fun PreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                text = title, style = OneUIXTheme.typography.bodyMedium,
                color = OneUIXTheme.colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 20.dp, bottom = 8.dp),
            )
        }
        OneUIXCard(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun Preference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    PreferenceContent(
        title = title, summary = summary, enabled = enabled, leading = leading, trailing = trailing,
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier,
        ),
    )
}

@Composable
fun SwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    PreferenceContent(
        title = title, summary = summary, enabled = enabled,
        modifier = modifier.toggleable(
            value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange,
        ),
        trailing = { OneUIXSwitch(checked = checked, onCheckedChange = null, enabled = enabled) },
    )
}

@Composable
private fun PreferenceContent(
    title: String,
    summary: String?,
    enabled: Boolean,
    modifier: Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = OneUIXTheme.dimensions.rowMinHeight)
            .alpha(if (enabled) 1f else 0.38f).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OneUIXTheme.dimensions.contentSpacing),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, style = OneUIXTheme.typography.bodyLarge, color = OneUIXTheme.colors.onSurface)
            if (summary != null) {
                Spacer(Modifier.height(4.dp))
                Text(summary, style = OneUIXTheme.typography.bodyMedium, color = OneUIXTheme.colors.onSurfaceVariant)
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun PreferenceDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 20.dp),
        color = OneUIXTheme.colors.outlineVariant,
    )
}
