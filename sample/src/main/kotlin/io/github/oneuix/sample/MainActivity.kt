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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.component.OneUIXButton
import io.github.oneuix.compose.component.OneUIXSnackbarHost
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
            // 简单回退栈，用 "/" 连接以便 rememberSaveable 保存
            var stack by rememberSaveable { mutableStateOf("home") }
            fun push(s: String) { stack = "$stack/$s" }
            fun pop() { stack = stack.substringBeforeLast("/", "home") }
            SideEffect {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            OneUIXTheme(darkTheme = dark) {
                androidx.activity.compose.BackHandler(enabled = stack.contains("/")) { pop() }
                androidx.compose.animation.AnimatedContent(
                    targetState = stack,
                    transitionSpec = {
                        // sesl_fragment_open_* / close_*（见 OneUIXTransitions）
                        if (targetState.length > initialState.length) io.github.oneuix.compose.layout.OneUIXTransitions.forward()
                        else io.github.oneuix.compose.layout.OneUIXTransitions.backward()
                    },
                    label = "screen",
                ) { current ->
                    when (current.substringAfterLast("/")) {
                    "home" -> HomeScreen(onOpenDetail = { push("detail") }, onOpenComponents = { push("components") })
                    "components" -> ComponentScreen(dark, { dark = it }, { push("detail") }, { pop() })
                    else -> DetailScreen(onBack = { pop() })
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

    val snackbar = io.github.oneuix.compose.component.rememberOneUIXSnackbarState()
    Box(Modifier.fillMaxSize()) {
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
                PreferenceGroup(title = "勾选与下拉") {
                    var sync by rememberSaveable { mutableStateOf(true) }
                    var backup by rememberSaveable { mutableStateOf(false) }
                    var font by rememberSaveable { mutableStateOf(1) }
                    CheckboxPreference("自动同步", sync, { sync = it }, summary = "圆形勾选框 · 433ms 过渡")
                    PreferenceDivider()
                    CheckboxPreference("仅在 WLAN 下备份", backup, { backup = it })
                    PreferenceDivider()
                    DropdownPreference("字体大小", listOf("小", "默认", "大", "特大"), font, { font = it })
                }
            }
            item {
                var tab by rememberSaveable { mutableStateOf(0) }
                Column {
                    io.github.oneuix.compose.component.OneUIXTabRow(listOf("全部", "已安装", "更新"), tab, { tab = it })
                    Spacer(Modifier.height(12.dp))
                    io.github.oneuix.compose.component.OneUIXBottomNavigation(
                        items = listOf(
                            io.github.oneuix.compose.component.OneUIXNavItem("首页"),
                            io.github.oneuix.compose.component.OneUIXNavItem("发现", badge = ""),
                            io.github.oneuix.compose.component.OneUIXNavItem("我的", badge = "N"),
                        ),
                        selectedIndex = tab,
                        onSelect = { tab = it },
                        modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(OneUIXTheme.dimensions.groupCornerRadius)),
                    )
                }
            }
            item {
                PreferenceGroup(title = "输入") {
                    var query by rememberSaveable { mutableStateOf("") }
                    var name by rememberSaveable { mutableStateOf("") }
                    Column(Modifier.padding(horizontal = OneUIXTheme.dimensions.rowPaddingStart, vertical = 12.dp)) {
                        io.github.oneuix.compose.component.OneUIXSearchField(query, { query = it })
                        Spacer(Modifier.height(12.dp))
                        io.github.oneuix.compose.component.OneUIXTextField(name, { name = it }, hint = "设备名称", modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            item {
                PreferenceGroup(title = "弹出层") {
                    var menu by remember { mutableStateOf(false) }
                    var deleteDialog by remember { mutableStateOf(false) }
                    Box {
                        Preference("弹出菜单", summary = "缩放 0.8→1 · 350ms", onClick = { menu = true })
                        io.github.oneuix.compose.component.OneUIXPopupMenu(
                            expanded = menu,
                            onDismissRequest = { menu = false },
                            items = listOf(
                                io.github.oneuix.compose.component.OneUIXMenuItem("编辑") {},
                                io.github.oneuix.compose.component.OneUIXMenuItem("共享", dividerAfter = true) {},
                                io.github.oneuix.compose.component.OneUIXMenuItem("设置", checked = true) {},
                            ),
                        )
                    }
                    PreferenceDivider()
                    Preference("删除确认对话框", summary = "红色破坏性按钮", onClick = { deleteDialog = true })
                    if (deleteDialog) {
                        io.github.oneuix.compose.component.OneUIXDialog(
                            onDismissRequest = { deleteDialog = false },
                            title = "删除 3 个项目？",
                            confirmText = "删除",
                            dismissText = "取消",
                            destructive = true,
                            onConfirm = {},
                        )
                    }
                    PreferenceDivider()
                    io.github.oneuix.compose.component.OneUIXTooltipBox(text = "长按出现的提示") {
                        Preference("长按显示提示", summary = "Tooltip · 150ms 淡入", trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                io.github.oneuix.compose.component.OneUIXBadge(count = 3)
                            }
                        })
                    }
                }
            }
            item {
                PreferenceGroup(title = "滚轮、面板与提示条") {
                    var hour by rememberSaveable { mutableStateOf(7) }
                    var minute by rememberSaveable { mutableStateOf(30) }
                    var sheet by remember { mutableStateOf(false) }
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        io.github.oneuix.compose.component.OneUIXNumberPicker(hour, 0..23, { hour = it }, wrap = true)
                        Text(":", fontSize = 32.sp, color = OneUIXTheme.colors.onSurface)
                        io.github.oneuix.compose.component.OneUIXNumberPicker(minute, 0..59, { minute = it }, wrap = true)
                    }
                    PreferenceDivider()
                    Preference("闹钟时间", summary = "%02d:%02d".format(hour, minute), summaryColor = OneUIXTheme.colors.primary)
                    PreferenceDivider()
                    Preference("打开底部面板", summary = "可下拉关闭", onClick = { sheet = true })
                    PreferenceDivider()
                    Preference("显示提示条", summary = "Snackbar · 带操作按钮", onClick = {
                        snackbar.show("已删除 1 个项目", "撤销") {}
                    })
                    if (sheet) {
                        io.github.oneuix.compose.component.OneUIXBottomSheet(onDismissRequest = { sheet = false }, title = "共享") {
                            Preference("复制链接", onClick = { sheet = false })
                            Preference("快速共享", onClick = { sheet = false })
                            Preference("附近设备", onClick = { sheet = false })
                        }
                    }
                }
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
    OneUIXSnackbarHost(snackbar)
    }
}

@Composable
private fun DetailScreen(onBack: () -> Unit) {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var bluetooth by rememberSaveable { mutableStateOf(true) }
    var nfc by rememberSaveable { mutableStateOf(false) }
    var airplane by rememberSaveable { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) { if (refreshing) { kotlinx.coroutines.delay(1500); refreshing = false } }

    OneUIXScaffold(
        title = "连接",
        compact = true,
        navigationIcon = { BackButton(onBack) },
        actions = { SearchGlyph() },
    ) { insets ->
        // 下拉刷新演示：松手后 1.5s 结束
        io.github.oneuix.compose.component.OneUIXPullToRefresh(refreshing, { refreshing = true }, Modifier.padding(insets)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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