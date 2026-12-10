package io.github.oneuix.compose.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * One UI 提示条（Widget.Design.Snackbar + sem_snackbar_frame_mtrl）：
 * 背景 #E647474A、圆角 22dp、上下 9dp；文字 16sp 白色（text1_dark）左右 20dp、上下 8dp、最多 2 行；
 * 操作按钮 18sp、#598FFF（sesl_blue_dark_color_dark）、左右 20dp；距底 55dp（sesl_design_snackbar_layout_padding_bottom）。
 * animationMode = fade：淡入 150ms / 淡出 75ms（Material Snackbar 的 fade 模式时长）。
 */
public class OneuixSnackbarState {
    internal var current by mutableStateOf<Pair<String, String?>?>(null)
    internal var action: (() -> Unit)? = null
    internal var serial by mutableStateOf(0)

    public fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        current = message to actionLabel
        action = onAction
        serial++
    }

    public fun dismiss() { current = null }
}

@Composable
public fun rememberOneuixSnackbarState(): OneuixSnackbarState = remember { OneuixSnackbarState() }

/** 放在页面根 Box 里，自动贴底；显示时长：无按钮 2s，有按钮 3.5s（Snackbar LENGTH_SHORT / LONG）。 */
@Composable
public fun BoxScope.OneuixSnackbarHost(state: OneuixSnackbarState, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf<Pair<String, String?>?>(null) }
    LaunchedEffect(state.serial) {
        val now = state.current ?: return@LaunchedEffect
        shown = now
        delay(if (now.second != null) 3500 else 2000)
        state.dismiss()
    }
    AnimatedVisibility(
        visible = state.current != null,
        enter = fadeIn(tween(150, easing = LinearEasing)),
        exit = fadeOut(tween(75, easing = LinearEasing)),
        modifier = modifier
            .align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 10.dp, end = 10.dp, bottom = 55.dp),
    ) {
        val (message, actionLabel) = shown ?: return@AnimatedVisibility
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xE647474A), RoundedCornerShape(22.dp))
                .padding(vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                message,
                fontSize = 16.sp,
                color = Color(0xFFFAFAFF),
                maxLines = 2,
                modifier = Modifier.weight(1f).padding(horizontal = 20.dp, vertical = 8.dp),
            )
            if (actionLabel != null) {
                Text(
                    actionLabel,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF598FFF),
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .oneuixClickable(role = Role.Button, recoil = OneuixRecoil.Button) {
                            state.action?.invoke()
                            state.dismiss()
                        }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }
    }
}
