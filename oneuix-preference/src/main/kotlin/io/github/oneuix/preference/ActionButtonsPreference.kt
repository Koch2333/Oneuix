package io.github.oneuix.preference

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme

/** [ActionButtonsPreference] 的单个按钮。 */
public data class ActionButton(
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

/**
 * 双动作按钮行，对应 Samsung 的 `sec_two_action_buttons.xml` 与 SecRoundButtonView。
 *
 * 实测：容器上下内边距 16/24dp、两列各占一半、列间 16dp；
 * 按钮最小高 52dp、圆角 26dp（`sec_widget_round_button_bg_radius`）、
 * 左右内边距 16dp、文字 17sp、底色 `sesl_btn_background_color_*`、文字 `#010102`/`#FAFAFA`。
 */
@Composable
public fun ActionButtonsPreference(
    primary: ActionButton,
    modifier: Modifier = Modifier,
    secondary: ActionButton? = null,
): Unit = ActionButtonsPreference(listOfNotNull(primary, secondary), modifier)

/** 1~3 列动作按钮行，列等宽（SecActionButtonsPreference 的三列形态，间距沿用双列取值）。 */
@Composable
public fun ActionButtonsPreference(
    buttons: List<ActionButton>,
    modifier: Modifier = Modifier,
) {
    val dimensions = OneuixTheme.dimensions
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = dimensions.rowPaddingStart,
                end = dimensions.rowPaddingStart,
                top = dimensions.actionButtonsPaddingTop,
                bottom = dimensions.actionButtonsPaddingBottom,
            ),
        horizontalArrangement = Arrangement.spacedBy(dimensions.actionButtonsSpacing),
    ) {
        buttons.forEach { ActionButtonSurface(it, Modifier.weight(1f)) }
    }
}

@Composable
private fun ActionButtonSurface(button: ActionButton, modifier: Modifier) {
    val dimensions = OneuixTheme.dimensions
    Surface(
        onClick = button.onClick,
        enabled = button.enabled,
        modifier = modifier.heightIn(min = dimensions.roundButtonMinHeight),
        shape = RoundedCornerShape(dimensions.roundButtonCornerRadius),
        color = OneuixTheme.extras.tonalButtonBackground,
        contentColor = OneuixTheme.extras.tonalButtonContent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensions.roundButtonPaddingHorizontal, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = button.label,
                style = OneuixTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}