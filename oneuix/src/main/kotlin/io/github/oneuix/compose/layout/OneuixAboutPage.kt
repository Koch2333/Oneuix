package io.github.oneuix.compose.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.component.OneuixCircularProgressIndicator
import io.github.oneuix.compose.component.OneuixProgressSize
import io.github.oneuix.compose.component.OneuixRecoil
import io.github.oneuix.compose.component.pressOverlay
import io.github.oneuix.compose.theme.OneuixMotion
import io.github.oneuix.compose.theme.OneuixTheme

/** 关于页上"检查更新"的状态。 */
public sealed interface OneuixUpdateState {
    /** 不显示更新状态（应用没有更新渠道）。 */
    public data object None : OneuixUpdateState

    /** 正在检查：版本号下方显示一个小圆形进度。 */
    public data object Checking : OneuixUpdateState

    /** 已是最新版本。 */
    public data class Latest(val message: String) : OneuixUpdateState

    /** 有可用更新：显示说明和更新按钮。 */
    public data class Available(val message: String, val buttonText: String, val onUpdate: () -> Unit) : OneuixUpdateState

    /** 检查失败（如无网络），可附带"重试"按钮。 */
    public data class Failed(val message: String, val retryText: String? = null, val onRetry: () -> Unit = {}) : OneuixUpdateState
}

/**
 * One UI 的"关于 <应用>"页（Samsung 自带应用的 About 页 / SESL AppInfo 布局）：
 *
 * - 顶栏不显示标题，只有返回键和右侧操作（通常是跳转系统"应用信息"的 ⓘ 按钮）；
 * - 页面上部居中：可选图标、应用名、版本号、更新状态，有更新时下方出现填充按钮；
 * - 底部居中竖排若干圆角按钮（开源许可、条款、隐私声明等），用 [OneuixAboutLink]。
 *
 * 内容超过一屏时整页可滚动，底部按钮跟随在信息区之后。
 * 更新状态切换带淡入淡出，更新按钮展开/收起。
 * 尺寸与配色取自 Galaxy Wearable 的 fragment_about_galaxy_wearable_start：
 * 应用名 34sp 粗体、版本 13sp、状态 14sp、加载圈 60dp 单色；按钮为 52dp 高的胶囊（圆角 26dp），
 * 最小宽 240dp、17sp 半粗；更新按钮是黑白反色，底部按钮为浅灰。
 */
@Composable
public fun OneuixAboutPage(
    appName: String,
    version: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    icon: (@Composable () -> Unit)? = null,
    updateState: OneuixUpdateState = OneuixUpdateState.None,
    description: String? = null,
    links: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = OneuixTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = OneuixTheme.dimensions.appBarTopPadding)
                .height(OneuixTheme.dimensions.appBarCollapsedHeight)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon?.invoke()
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewport = maxHeight
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewport)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                AboutInfo(appName, version, icon, updateState, description)
                // 多个按钮等宽：取最宽的那个（不小于 240dp）
                Column(
                    Modifier
                        .padding(top = 40.dp, bottom = 36.dp)
                        .width(IntrinsicSize.Max),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = links,
                )
            }
        }
    }
}

@Composable
private fun AboutInfo(
    appName: String,
    version: String,
    icon: (@Composable () -> Unit)?,
    updateState: OneuixUpdateState,
    description: String?,
) {
    val colors = OneuixTheme.colors
    val about = aboutColors()
    Column(
        Modifier.fillMaxWidth().padding(top = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.height(20.dp))
        }
        Text(
            appName,
            fontSize = 34.sp,
            lineHeight = 45.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Text(version, fontSize = 13.sp, lineHeight = 17.sp, color = about.version, textAlign = TextAlign.Center)

        // 状态行：检查中 → 结果，交叉淡入淡出
        AnimatedContent(
            targetState = updateState,
            contentKey = { it::class },
            transitionSpec = {
                fadeIn(tween(OneuixMotion.PopupFadeMillis, delayMillis = 80)) togetherWith
                    fadeOut(tween(OneuixMotion.PageFadeMillis))
            },
            contentAlignment = Alignment.TopCenter,
            label = "updateState",
        ) { state ->
            when (state) {
                OneuixUpdateState.None -> Spacer(Modifier.fillMaxWidth())
                OneuixUpdateState.Checking -> Box(Modifier.fillMaxWidth().padding(top = 23.dp), contentAlignment = Alignment.Center) {
                    OneuixCircularProgressIndicator(size = OneuixProgressSize.Large, color = about.monoButton, headColor = about.monoButton)
                }
                is OneuixUpdateState.Latest -> StatusText(state.message)
                is OneuixUpdateState.Available -> StatusText(state.message)
                is OneuixUpdateState.Failed -> StatusText(state.message)
            }
        }

        val button = when (updateState) {
            is OneuixUpdateState.Available -> updateState.buttonText to updateState.onUpdate
            is OneuixUpdateState.Failed -> updateState.retryText?.let { it to updateState.onRetry }
            else -> null
        }
        AnimatedVisibility(
            visible = button != null,
            enter = fadeIn(tween(OneuixMotion.PopupFadeMillis)) + expandVertically(tween(OneuixMotion.PageOpenMillis, easing = OneuixMotion.Elastic50)),
            exit = fadeOut(tween(OneuixMotion.PageFadeMillis)) + shrinkVertically(tween(OneuixMotion.PageCloseMillis, easing = OneuixMotion.Elastic50)),
        ) {
            // 退出动画期间 button 已为 null，沿用上一次的文字
            val last = remember { arrayOfNulls<Pair<String, () -> Unit>>(1) }
            if (button != null) last[0] = button
            val (text, onClick) = last[0] ?: return@AnimatedVisibility
            AboutButton(
                text = text,
                onClick = onClick,
                filled = true,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        if (description != null) {
            Spacer(Modifier.height(24.dp))
            Text(
                description,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StatusText(text: String) {
    Text(
        text,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = aboutColors().status,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 23.dp),
    )
}

/**
 * 关于页底部的胶囊按钮（"开源许可""条款与条件"等）：浅灰填充、主文字色，按下时轻微缩小并叠高亮。
 * 多个按钮在 [OneuixAboutPage] 里等宽排列（取最宽者，不小于 240dp）。
 */
@Composable
public fun OneuixAboutLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AboutButton(text = text, onClick = onClick, filled = false, modifier = modifier.fillMaxWidth())
}

@Composable
private fun AboutButton(text: String, onClick: () -> Unit, filled: Boolean, modifier: Modifier) {
    val about = aboutColors()
    val extras = OneuixTheme.extras
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .widthIn(min = 240.dp)
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .background(if (filled) about.monoButton else extras.tonalButtonBackground)
            .pressOverlay(source, onTop = true, recoil = OneuixRecoil.Button)
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (filled) about.onMonoButton else extras.tonalButtonContent,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

/** Galaxy Wearable 关于页的配色（about_galaxy_wearable_* / monotone_color_*），按当前背景亮度取浅色或深色值。 */
private class AboutColors(val version: Color, val status: Color, val monoButton: Color, val onMonoButton: Color)

@Composable
private fun aboutColors(): AboutColors {
    val dark = OneuixTheme.colors.background.luminance() < 0.5f
    return if (dark) {
        AboutColors(Color(0xFFA3A3A7), Color(0xFF99999E), Color(0xFFE9E9EC), Color(0xFF17171A))
    } else {
        AboutColors(Color(0xFF848487), Color(0xFF929295), Color(0xFF252528), Color(0xFFFCFCFF))
    }
}
