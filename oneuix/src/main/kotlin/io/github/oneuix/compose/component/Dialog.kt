package io.github.oneuix.compose.component

import androidx.compose.animation.*
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.oneuix.compose.theme.OneUIXTheme

/**
 * One UI 风格对话框：圆角 28dp、内边距 24dp、标题 17sp / 正文 14sp，按钮行文字用主色。
 * 进出动画（淡入 + 0.9→1 缩放 / 遮罩渐显）的时长与曲线为 [D] 估值，待真机录屏校准。
 */
@Composable
fun OneUIXDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String? = null,
) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    var closing by remember { mutableStateOf(false) }
    var pendingAfter by remember { mutableStateOf<(() -> Unit)?>(null) }
    fun close(after: () -> Unit) { closing = true; visible.targetState = false; pendingAfter = after }
    LaunchedEffect(visible.currentState, visible.targetState) {
        if (closing && !visible.currentState && !visible.targetState) { pendingAfter?.invoke(); onDismissRequest() }
    }
    Dialog(onDismissRequest = { close {} }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        AnimatedVisibility(
            visibleState = visible,
            enter = fadeIn(tween(200)) + scaleIn(tween(250), initialScale = 0.9f),
            exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.9f),
        ) {
            val colors = OneUIXTheme.colors
            Column(
                modifier = modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 360.dp)
                    .background(colors.surface, RoundedCornerShape(28.dp))
                    .padding(top = 24.dp, start = 24.dp, end = 24.dp, bottom = 12.dp),
            ) {
                Text(title, style = OneUIXTheme.typography.titleMedium.copy(fontSize = 17.sp), color = colors.onSurface)
                if (message != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(message, style = OneUIXTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = colors.onSurface)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    if (dismissText != null) {
                        DialogButton(dismissText) { close {} }
                    }
                    DialogButton(confirmText) { close(onConfirm) }
                }
            }
        }
    }
}

@Composable
private fun DialogButton(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = OneUIXTheme.typography.labelLarge.copy(fontSize = 15.sp),
        color = OneUIXTheme.colors.primary,
        modifier = Modifier
            .heightIn(min = 36.dp)
            .oneUIXClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
