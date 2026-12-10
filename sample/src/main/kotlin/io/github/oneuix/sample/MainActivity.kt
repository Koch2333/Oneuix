package io.github.oneuix.sample

import androidx.compose.animation.togetherWith
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneUIXButton
import io.github.oneuix.compose.component.OneUIXCircularProgressIndicator
import io.github.oneuix.compose.component.OneUIXLinearProgressIndicator
import io.github.oneuix.compose.layout.OneUIXScaffold
import io.github.oneuix.compose.theme.OneUIXTheme
import io.github.oneuix.preference.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var dark by rememberSaveable { mutableStateOf(systemDark) }
            var screen by rememberSaveable { mutableStateOf("home") }
            SideEffect {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            OneUIXTheme(darkTheme = dark) {
                androidx.activity.compose.BackHandler(enabled = screen != "home") { screen = "home" }
                androidx.compose.animation.AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val forward = targetState != "home"
                        // 真机录屏：新页整页从右滑入（约 400ms），旧页向左小幅视差并变暗；返回时反向。
                        // 曲线为 [D] 估值。
                        val spec = androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(400, easing = androidx.compose.animation.core.CubicBezierEasing(0.22f, 0.25f, 0f, 1f))
                        val fadeSpec = androidx.compose.animation.core.tween<Float>(400)
                        if (forward) {
                            (androidx.compose.animation.slideInHorizontally(spec) { it } togetherWith
                                (androidx.compose.animation.slideOutHorizontally(spec) { -it / 4 } + androidx.compose.animation.fadeOut(fadeSpec, targetAlpha = 0.6f)))
                                .apply { targetContentZIndex = 1f }
                        } else {
                            ((androidx.compose.animation.slideInHorizontally(spec) { -it / 4 } + androidx.compose.animation.fadeIn(fadeSpec, initialAlpha = 0.6f)) togetherWith
                                androidx.compose.animation.slideOutHorizontally(spec) { it })
                                .apply { targetContentZIndex = -1f }
                        }
                    },
                    label = "screen",
                ) { current ->
                    when (current) {
                    "home" -> HomeScreen(onOpenDetail = { screen = "detail" }, onOpenComponents = { screen = "components" })
                    "components" -> ComponentScreen(dark, { dark = it }, { screen = "detail" }, { screen = "home" })
                    else -> DetailScreen(onBack = { screen = "home" })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpenDetail: () -> Unit, onOpenComponents: () -> Unit) {
    OneUIXScaffold(
        title = "设置",
        titleAlignment = Alignment.CenterHorizontally,
        headerAction = { SearchGlyph() },
    ) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(horizontal = OneUIXTheme.dimensions.pagePadding, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(OneUIXTheme.dimensions.groupSpacing),
        ) {
            item {
                io.github.oneuix.compose.component.OneUIXCard(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("OneUIX", style = OneUIXTheme.typography.titleLarge)
                            Spacer(Modifier.height(6.dp))
                            Text("本地演示账号", color = OneUIXTheme.colors.onSurfaceVariant, style = OneUIXTheme.typography.bodyMedium)
                        }
                        CategoryGlyph("人", androidx.compose.ui.graphics.Color(0xFF92B1EF), 60.dp)
                    }
                }
            }
            item {
                PreferenceGroup {
                    Preference("通过备份保护您的数据", summary = "其他 1 条建议", leading = { CategoryGlyph("☼", androidx.compose.ui.graphics.Color(0xFF757575)) })
                }
            }
            item {
                PreferenceGroup {
                    Preference("连接", summary = "Wi-Fi · 蓝牙 · SIM 管理器", leading = { CategoryGlyph("Wi", androidx.compose.ui.graphics.Color(0xFF387AFF)) }, onClick = onOpenDetail)
                    PreferenceDivider(hasLeadingIcon = true)
                    Preference("已连接的设备", summary = "快速分享 · Android Auto", leading = { CategoryGlyph("▣", androidx.compose.ui.graphics.Color(0xFF387AFF)) })
                }
            }
            item {
                PreferenceGroup {
                    Preference("盖乐世 AI", summary = "写作助手 · 笔记助手 · 照片助手", leading = { CategoryGlyph("✦", androidx.compose.ui.graphics.Color(0xFF427CEB)) })
                    PreferenceDivider(hasLeadingIcon = true)
                    Preference("模式和日常程序", summary = "模式 · 日常程序", leading = { CategoryGlyph("✓", androidx.compose.ui.graphics.Color(0xFF7854F7)) })
                }
            }
            item {
                PreferenceGroup {
                    Preference("组件展示", summary = "外观、按钮、滑杆与进度", onClick = onOpenComponents)
                }
            }
        }
    }
}

/** Original placeholder glyphs; no Samsung artwork is bundled. */
@Composable
private fun CategoryGlyph(text: String, color: androidx.compose.ui.graphics.Color, size: androidx.compose.ui.unit.Dp = OneUIXTheme.dimensions.iconSize) {
    androidx.compose.material3.Surface(shape = androidx.compose.foundation.shape.CircleShape, color = color, modifier = Modifier.size(size)) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = androidx.compose.ui.graphics.Color.White, style = OneUIXTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ComponentScreen(dark: Boolean, onDarkChange: (Boolean) -> Unit, onOpenDetail: () -> Unit, onBack: () -> Unit) {
    var notifications by rememberSaveable { mutableStateOf(true) }
    var wifi by rememberSaveable { mutableStateOf(true) }
    var volume by rememberSaveable { mutableStateOf(0.45f) }
    var timeout by rememberSaveable { mutableStateOf("30") }
    var bannerVisible by rememberSaveable { mutableStateOf(true) }

    OneUIXScaffold(
        title = "组件展示",
        collapsedByDefault = true,
        navigationIcon = { BackButton(onBack) },
        actions = { SearchGlyph() },
    ) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(horizontal = OneUIXTheme.dimensions.pagePadding, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(OneUIXTheme.dimensions.groupSpacing),
        ) {
            item {
                androidx.compose.animation.AnimatedVisibility(
                    visible = bannerVisible,
                    enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
                    exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut(),
                ) {
                    BannerPreference(
                        title = "软件更新可用",
                        summary = "新版本会带来更好的续航表现。",
                        onDismiss = { bannerVisible = false },
                        actions = {
                            Text("稍后", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                            Text("更新", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        },
                    )
                }
            }
            item {
                SwitchBarPreference(
                    title = "WLAN",
                    summary = "已连接到 OneUIX-Demo",
                    checked = wifi,
                    onCheckedChange = { wifi = it },
                )
            }
            item {
                PreferenceGroup(title = "外观") {
                    SwitchPreference("深色模式", dark, onDarkChange, summary = "切换整个示例的配色")
                    PreferenceDivider()
                    Preference("连接", summary = "Wi-Fi · 蓝牙 · SIM 管理器", onClick = onOpenDetail)
                }
            }
            item {
                PreferenceGroup(title = "屏幕超时") {
                    RadioPreference("15 秒", timeout == "15", { timeout = "15" })
                    PreferenceDivider()
                    RadioPreference("30 秒", timeout == "30", { timeout = "30" })
                    PreferenceDivider()
                    RadioPreference("1 分钟", timeout == "60", { timeout = "60" })
                }
            }
            item {
                PreferenceGroup {
                    var themeDark by rememberSaveable { mutableStateOf(false) }
                    ThemeSelectPreference(
                        options = listOf(
                            ThemeOption("浅色", !themeDark, { themeDark = false }) { ThemePreviewMock(dark = false) },
                            ThemeOption("黑暗", themeDark, { themeDark = true }) { ThemePreviewMock(dark = true) },
                        ),
                    )
                }
            }
            item {
                PreferenceGroup(title = "声音与振动") {
                    SliderPreference(
                        title = "媒体音量",
                        value = volume,
                        onValueChange = { volume = it },
                        summary = "滑杆几何取自 One UI 8 实测资源",
                        thick = true,
                    )
                }
            }
            item {
                PreferenceGroup(title = "交互") {
                    SwitchPreference("通知", notifications, { notifications = it })
                    PreferenceDivider()
                    SwitchPreference("不可用的开关", false, {}, enabled = false)
                }
            }
            item {
                PreferenceGroup(title = "加载与进度") {
                    Preference(
                        title = "正在同步",
                        summary = "四点环 · 24dp（1 绿 3 蓝）",
                        trailing = { OneUIXCircularProgressIndicator() },
                    )
                    PreferenceDivider()
                    Column(
                        modifier = Modifier.padding(
                            start = OneUIXTheme.dimensions.rowPaddingStart,
                            end = OneUIXTheme.dimensions.rowPaddingStart,
                            top = 14.dp,
                            bottom = 14.dp,
                        ),
                    ) {
                        Text("下载中 65%", style = OneUIXTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                        OneUIXLinearProgressIndicator(progress = 0.65f)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "不确定进度",
                            style = OneUIXTheme.typography.bodyMedium,
                            color = OneUIXTheme.colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        OneUIXLinearProgressIndicator()
                    }
                }
            }
            item {
                var confirmReset by remember { mutableStateOf(false) }
                if (confirmReset) {
                    io.github.oneuix.compose.component.OneUIXDialog(
                        onDismissRequest = { confirmReset = false },
                        title = "恢复默认设置？",
                        message = "通知、WLAN、音量与屏幕超时将恢复为默认值。",
                        confirmText = "恢复",
                        dismissText = "取消",
                        onConfirm = {
                        notifications = true
                        wifi = true
                        volume = 0.45f
                        timeout = "30"
                        bannerVisible = true
                        },
                    )
                }
                ActionButtonsPreference(
                    primary = ActionButton("恢复默认", onClick = { confirmReset = true }),
                    secondary = ActionButton("查看详情", onClick = onOpenDetail),
                )
            }
            item {
                FooterPreference(
                    text = "尺寸与颜色取自 One UI 8 / Android 16 系统应用的解包结果；" +
                        "独立社区项目，与 Samsung 无隶属关系。",
                )
            }
            item {
                var segment by rememberSaveable { mutableStateOf(0) }
                SegmentedButtonPreference(options = listOf("跟随系统", "浅色", "深色"), selectedIndex = segment, onSelect = { segment = it })
            }
            item {
                TipLinkPreference(text = "了解更多", onClick = onOpenDetail)
            }
            item {
                OneUIXButton(onClick = { onDarkChange(false) }, modifier = Modifier.fillMaxWidth()) {
                    Text("仅重置配色")
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(onBack: () -> Unit) {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var bluetooth by rememberSaveable { mutableStateOf(true) }
    var nfc by rememberSaveable { mutableStateOf(false) }
    var airplane by rememberSaveable { mutableStateOf(false) }

    OneUIXScaffold(
        title = "连接",
        compact = true,
        navigationIcon = { BackButton(onBack) },
        actions = { SearchGlyph() },
    ) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(horizontal = OneUIXTheme.dimensions.pagePadding, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(OneUIXTheme.dimensions.groupSpacing),
        ) {
            item {
                PreferenceGroup {
                    SwitchPreference(
                        "Wi-Fi", wifi, { wifi = it },
                        summary = "OneUIX-Demo",
                        summaryColor = OneUIXTheme.colors.primary,
                        onDetailClick = {},
                    )
                    PreferenceDivider()
                    SwitchPreference(
                        "蓝牙", bluetooth, { bluetooth = it },
                        summary = "已连接的设备",
                        summaryColor = OneUIXTheme.colors.primary,
                        onDetailClick = {},
                    )
                    PreferenceDivider()
                    SwitchPreference("NFC 和非接触式支付", nfc, { nfc = it })
                }
            }
            item {
                PreferenceGroup {
                    SwitchPreference("飞行模式", airplane, { airplane = it })
                }
            }
            item {
                PreferenceGroup {
                    Preference("SIM 管理器")
                    PreferenceDivider()
                    Preference("流量监控")
                    PreferenceDivider()
                    Preference("移动热点和网络共享")
                }
            }
            item {
                PreferenceGroup {
                    Preference("全球漫游")
                    PreferenceDivider()
                    Preference("更多连接设置")
                }
            }
            item {
                io.github.oneuix.compose.component.OneUIXCard {
                    Column(Modifier.fillMaxWidth().padding(24.dp)) {
                        Text("在查找其他功能吗？", style = OneUIXTheme.typography.bodyLarge)
                        Spacer(Modifier.height(20.dp))
                        Text("三星云", color = OneUIXTheme.extras.progressColor)
                        Spacer(Modifier.height(20.dp))
                        Text("重置移动网络设置", color = OneUIXTheme.extras.progressColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val color = OneUIXTheme.colors.onBackground
        Canvas(Modifier.size(24.dp)) {
            val stroke = 2.dp.toPx()
            drawLine(
                color = color,
                start = Offset(size.width * 0.62f, size.height * 0.18f),
                end = Offset(size.width * 0.30f, size.height * 0.50f),
                strokeWidth = stroke,
            )
            drawLine(
                color = color,
                start = Offset(size.width * 0.30f, size.height * 0.50f),
                end = Offset(size.width * 0.62f, size.height * 0.82f),
                strokeWidth = stroke,
            )
        }
    }
}

/** 对应 `ic_homepage_search` 的放大镜，暂不引入图标库。 */
@Composable
private fun SearchGlyph() {
    val color = OneUIXTheme.colors.onSurface
    Canvas(Modifier.size(OneUIXTheme.dimensions.appBarSearchActionSize)) {
        val radius = size.minDimension * 0.30f
        val stroke = 2.dp.toPx()
        val center = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color = color, radius = radius, center = center, style = Stroke(width = stroke))
        drawLine(
            color = color,
            start = Offset(center.x + radius * 0.72f, center.y + radius * 0.72f),
            end = Offset(size.width * 0.92f, size.height * 0.92f),
            strokeWidth = stroke,
        )
    }
}