package io.github.oneuix.compose.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme
import kotlinx.coroutines.launch

/** 对话框按钮。[destructive] 用 sesl_functional_red（如"删除"）。 */
public data class OneuixDialogButton(
    val text: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * One UI 对话框，几何全部取自 sesl_dialog_*：
 * 圆角 26dp、窗口内缩 左右 10dp / 上下 16dp、宽屏限宽 380dp、内边距 24dp、
 * 标题 17sp（上 24 / 下 12）、正文 14sp text2、按钮 18sp text1（三个按钮时 16sp）、按钮栏下内边距 20dp。
 *
 * 动效取自 sesl_dialog_enter / exit：自下方 100px 上移 300ms sine_out_80 + 淡入 150ms；
 * 退出为下移 300ms + 淡出 100ms。竖屏手机贴底显示、横屏或宽屏居中为 [D]（SESL 在代码里设置 gravity）。
 */
/**
 * 在 [OneuixDialog] 的 content 里读取：带退场动画关闭对话框，动画结束后执行 after。
 * 例如单选列表点某项后立即选中并关闭（ListPreference 的行为）。
 */
public val LocalOneuixDialogDismiss: ProvidableCompositionLocal<(after: () -> Unit) -> Unit> = staticCompositionLocalOf<(after: () -> Unit) -> Unit> { { it() } }

@Composable
public fun OneuixDialog(
    onDismissRequest: () -> Unit,
    title: String?,
    buttons: List<OneuixDialogButton>,
    modifier: Modifier = Modifier,
    message: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val progress = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(OneuixMotion.DialogEnterFadeMillis, easing = OneuixMotion.SineOut80)) }
        progress.animateTo(1f, tween(OneuixMotion.DialogTranslateMillis, easing = OneuixMotion.SineOut80))
    }
    fun close(after: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            launch { alpha.animateTo(0f, tween(OneuixMotion.DialogExitFadeMillis, easing = LinearEasing)) }
            progress.animateTo(0f, tween(OneuixMotion.DialogTranslateMillis, easing = OneuixMotion.SineOut80))
            after()
            onDismissRequest()
        }
    }
    val configuration = LocalConfiguration.current
    val bottom = configuration.screenWidthDp < 600 && configuration.screenHeightDp > configuration.screenWidthDp
    Dialog(onDismissRequest = { close {} }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        EdgeToEdgeDialogWindow()
        // 预测性返回：手势中卡片随进度缩小，松手播放正常退场，取消则回弹
        val back = rememberOverlayPredictiveBack(enabled = !closing) { close {} }
        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close {} }
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 10.dp, vertical = 16.dp),
            contentAlignment = if (bottom) Alignment.BottomCenter else Alignment.Center,
        ) {
            val colors = OneuixTheme.colors
            val extras = OneuixTheme.extras
            Column(
                modifier = modifier
                    // 手机竖屏只保留 10dp 内缩；宽屏限宽 380dp（sesl_dialog_width_with_small_screen）
                    .then(if (bottom) Modifier else Modifier.widthIn(max = 380.dp))
                    .fillMaxWidth()
                    .predictiveBackScale({ back.value }, TransformOrigin(0.5f, if (bottom) 1f else 0.5f))
                    .graphicsLayer {
                        translationY = (1f - progress.value) * OneuixMotion.DialogTranslatePx
                        this.alpha = alpha.value
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.surface)
                    // 吃掉卡片内的点击，避免穿透到外层的"点外部关闭"
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            ) {
                if (title != null) {
                    Text(
                        title,
                        style = OneuixTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        color = colors.onSurface,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
                    )
                }
                if (message != null) {
                    Text(
                        message,
                        style = OneuixTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.sp),
                        color = extras.dialogBody,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = if (title == null) 24.dp else 0.dp, bottom = 16.dp),
                    )
                }
                if (content != null) {
                    val column = this
                    CompositionLocalProvider(LocalOneuixDialogDismiss provides { after -> close(after) }) { content(column) }
                }
                if (buttons.isNotEmpty()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val textSize = if (buttons.size >= 3) 16.sp else 18.sp
                        buttons.forEach { button ->
                            DialogButton(button, textSize, Modifier.weight(1f)) { close(button.onClick) }
                        }
                    }
                }
            }
        }
    }
}

/** 单按钮/双按钮的便捷重载。 */
@Composable
public fun OneuixDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    dismissText: String? = null,
    destructive: Boolean = false,
) {
    OneuixDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        message = message,
        modifier = modifier,
        buttons = listOfNotNull(
            dismissText?.let { OneuixDialogButton(it) {} },
            OneuixDialogButton(confirmText, destructive = destructive, onClick = onConfirm),
        ),
    )
}

@Composable
private fun DialogButton(button: OneuixDialogButton, textSize: androidx.compose.ui.unit.TextUnit, modifier: Modifier, onClick: () -> Unit) {
    val extras = OneuixTheme.extras
    // sesl_dialog_btn_default_borderless_recoil_background：左右内缩 4dp、圆角 26dp 的高亮 + 0.96 回弹
    Text(
        button.text,
        style = OneuixTheme.typography.labelLarge.copy(fontSize = textSize),
        color = if (button.destructive) extras.destructive else OneuixTheme.colors.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(26.dp))
            .oneuixClickable(role = Role.Button, recoil = OneuixRecoil.Button, onClick = onClick)
            .heightIn(min = 36.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
