package io.github.oneuix.sample

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.*
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*
import kotlinx.coroutines.delay

/** 二级演示页：默认收起的小标题 + 返回键（对应 miuix example 的 ComponentPage）。 */
@Composable
fun DemoPage(demo: Demo, onBack: () -> Unit, onSearch: () -> Unit) {
    val snackbar = rememberOneuixSnackbarState()
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) { if (refreshing) { delay(1500); refreshing = false } }
    Box(Modifier.fillMaxSize()) {
        OneuixScaffold(
            title = demo.title,
            subtitle = if (demo == Demo.TopAppBar) "下拉展开、上滑收起" else null,
            collapsedByDefault = demo != Demo.TopAppBar,
            navigationIcon = { BackButton(onBack) },
            actions = { OneuixIconButton(onClick = onSearch) { Glyph(GlyphKind.Search) } },
        ) { insets ->
            if (demo == Demo.PullToRefresh) {
                OneuixPullToRefresh(refreshing, { refreshing = true }, Modifier.padding(insets)) {
                    PageList(PaddingValues()) { refreshList(refreshing) }
                }
            } else {
                PageList(insets) {
                    when (demo) {
                        Demo.TopAppBar -> topAppBarDemo()
                        Demo.Dialog -> dialogDemo()
                        Demo.BottomSheet -> bottomSheetDemo()
                        Demo.Snackbar -> snackbarDemo(snackbar)
                        Demo.PopupMenu -> popupMenuDemo()
                        Demo.Slider -> sliderDemo()
                        Demo.ColorPicker -> colorPickerDemo()
                        Demo.Preferences -> preferencesDemo()
                        Demo.SwitchDetail -> switchDetailDemo()
                        Demo.PullToRefresh -> Unit
                    }
                }
            }
        }
        OneuixSnackbarHost(snackbar)
    }
}

private fun LazyListScope.topAppBarDemo() {
    section("说明") {
        Preference("展开", summary = "列表在顶部时继续下拉")
        PreferenceDivider()
        Preference("收起", summary = "上滑先收起顶栏，再滚动列表")
        PreferenceDivider()
        Preference("吸附", summary = "松手时按 0.5 阈值吸附到展开或收起")
    }
    items(12) { i -> PreferenceGroup { Preference("列表项 ${i + 1}") } }
}

private fun LazyListScope.dialogDemo() = section("Dialog") {
    var simple by remember { mutableStateOf(false) }
    var destructive by remember { mutableStateOf(false) }
    var three by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf(false) }
    Preference("标题 + 正文 + 两个按钮", onClick = { simple = true })
    PreferenceDivider()
    Preference("破坏性操作", summary = "红色按钮", onClick = { destructive = true })
    PreferenceDivider()
    Preference("三个按钮", summary = "按钮字号 16sp", onClick = { three = true })
    PreferenceDivider()
    Preference("自定义内容", summary = "单选列表", onClick = { custom = true })
    if (simple) OneuixDialog(
        onDismissRequest = { simple = false },
        title = "允许访问位置信息？",
        message = "应用将使用位置信息来提供附近的推荐内容。",
        confirmText = "允许",
        dismissText = "拒绝",
        onConfirm = {},
    )
    if (destructive) OneuixDialog(
        onDismissRequest = { destructive = false },
        title = "删除 3 个项目？",
        confirmText = "删除",
        dismissText = "取消",
        destructive = true,
        onConfirm = {},
    )
    if (three) OneuixDialog(
        onDismissRequest = { three = false },
        title = "保存更改？",
        message = "你对此文档所做的更改尚未保存。",
        buttons = listOf(
            OneuixDialogButton("取消") {},
            OneuixDialogButton("放弃", destructive = true) {},
            OneuixDialogButton("保存") {},
        ),
    )
    if (custom) {
        var choice by remember { mutableStateOf(0) }
        OneuixDialog(
            onDismissRequest = { custom = false },
            title = "屏幕超时",
            buttons = listOf(OneuixDialogButton("取消") {}),
        ) {
            listOf("15 秒", "30 秒", "1 分钟", "2 分钟").forEachIndexed { i, label ->
                RadioPreference(label, choice == i, { choice = i })
            }
        }
    }
}

private fun LazyListScope.bottomSheetDemo() = section("BottomSheet") {
    var sheet by remember { mutableStateOf(false) }
    Preference("打开底部面板", summary = "向下拖动或点外部关闭", onClick = { sheet = true })
    if (sheet) OneuixBottomSheet(onDismissRequest = { sheet = false }, title = "共享") {
        listOf("复制链接", "快速共享", "附近设备", "保存到文件").forEach { Preference(it, onClick = { sheet = false }) }
    }
}

private fun LazyListScope.snackbarDemo(state: OneuixSnackbarState) = section("Snackbar") {
    Preference("仅文字", summary = "显示 2 秒", onClick = { state.show("已复制到剪贴板") })
    PreferenceDivider()
    Preference("带操作按钮", summary = "显示 3.5 秒", onClick = { state.show("已删除 1 个项目", "撤销") {} })
}

private fun LazyListScope.popupMenuDemo() = section("PopupMenu") {
    var menu by remember { mutableStateOf(false) }
    var sort by rememberSaveable { mutableStateOf(0) }
    Box {
        Preference("弹出菜单", summary = "缩放 0.8→1 · 350ms", onClick = { menu = true })
        OneuixPopupMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            items = listOf(
                OneuixMenuItem("编辑") {},
                OneuixMenuItem("共享", dividerAfter = true) {},
                OneuixMenuItem("不可用", enabled = false) {},
                OneuixMenuItem("设置") {},
            ),
        )
    }
    PreferenceDivider()
    DropdownPreference("排序方式", listOf("名称", "日期", "大小"), sort, { sort = it })
}

private fun LazyListScope.sliderDemo() {
    section("Slider") {
        var a by rememberSaveable { mutableStateOf(0.4f) }
        var b by rememberSaveable { mutableStateOf(0.7f) }
        var c by rememberSaveable { mutableStateOf(2f) }
        Padded {
            OneuixSlider(a, { a = it })
            OneuixSlider(b, { b = it }, thick = true)
            OneuixSlider(c, { c = it }, valueRange = 0f..4f, steps = 3)
            OneuixSlider(0.5f, {}, enabled = false)
        }
    }
    section("SliderPreference") {
        var v by rememberSaveable { mutableStateOf(0.45f) }
        var b by rememberSaveable { mutableStateOf(0.6f) }
        SliderPreference("媒体音量", v, { v = it })
        SliderPreference("亮度", b, { b = it }, thick = true, summary = "粗轨道样式")
    }
}

private fun LazyListScope.refreshList(refreshing: Boolean) {
    section("PullToRefresh") {
        Preference("下拉刷新", summary = if (refreshing) "正在刷新…" else "在列表顶部下拉")
    }
    items(15) { i -> PreferenceGroup { Preference("列表项 ${i + 1}") } }
}

private fun LazyListScope.preferencesDemo() {
    item(key = "banner") {
        var visible by rememberSaveable { mutableStateOf(true) }
        AnimatedVisibility(visible, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            BannerPreference(
                title = "软件更新可用",
                summary = "新版本会带来更好的续航表现。",
                onDismiss = { visible = false },
                actions = {
                    Text("稍后", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    Text("更新", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                },
            )
        }
    }
    item(key = "switchbar") {
        var on by rememberSaveable { mutableStateOf(true) }
        SwitchBarPreference("WLAN", on, { on = it }, summary = if (on) "已开启" else "已关闭")
    }
    section("SwitchPreference") {
        var a by rememberSaveable { mutableStateOf(true) }
        var b by rememberSaveable { mutableStateOf(false) }
        SwitchPreference("普通开关", a, { a = it })
        PreferenceDivider()
        SwitchPreference("Wi-Fi", b, { b = it }, summary = "Oneuix-Demo", summaryColor = OneuixTheme.colors.primary, onDetailClick = {})
        PreferenceDivider()
        SwitchPreference("不可用", false, {}, enabled = false)
    }
    section("CheckboxPreference") {
        var a by rememberSaveable { mutableStateOf(true) }
        var b by rememberSaveable { mutableStateOf(false) }
        CheckboxPreference("自动同步", a, { a = it })
        PreferenceDivider()
        CheckboxPreference("仅在 WLAN 下备份", b, { b = it })
    }
    section("RadioPreference") {
        var s by rememberSaveable { mutableStateOf(1) }
        listOf("标准", "高", "最高").forEachIndexed { i, label ->
            if (i > 0) PreferenceDivider()
            RadioPreference(label, s == i, { s = i }, onDetailClick = if (i == 2) ({}) else null)
        }
    }
    section("DropdownPreference") {
        var f by rememberSaveable { mutableStateOf(1) }
        DropdownPreference("字体大小", listOf("小", "默认", "大", "特大"), f, { f = it })
    }
    section("SpinnerPreference") {
        var net by rememberSaveable { mutableStateOf(0) }
        SpinnerPreference(
            "首选网络类型",
            listOf(
                SpinnerEntry("5G / LTE / 3G / 2G", summary = "自动连接", icon = { Glyph(GlyphKind.Settings) }),
                SpinnerEntry("LTE / 3G / 2G", summary = "更省电", icon = { Glyph(GlyphKind.Home) }),
                SpinnerEntry("仅 3G", summary = "仅在信号差时使用", icon = { Glyph(GlyphKind.Text) }),
            ),
            net,
            { net = it },
        )
    }
    section("ListPreference") {
        var timeout by rememberSaveable { mutableStateOf(1) }
        ListPreference("屏幕超时", listOf("15 秒", "30 秒", "1 分钟", "2 分钟", "5 分钟", "10 分钟"), timeout, { timeout = it })
        PreferenceDivider()
        var mode by rememberSaveable { mutableStateOf(0) }
        ListPreference(
            "电池模式",
            listOf("优化", "省电", "性能"),
            mode,
            { mode = it },
            summaries = listOf("兼顾性能与续航", "限制后台活动", "更高的亮度与刷新率"),
        )
    }
    section("SegmentedButtonPreference") {
        var seg by rememberSaveable { mutableStateOf(0) }
        SegmentedButtonPreference(listOf("跟随系统", "浅色", "深色"), seg, { seg = it })
    }
    section("SubHeader & TipLink") {
        SubHeaderPreference("分组内小标题")
        Preference("SIM 管理器")
        PreferenceDivider()
        Preference("移动热点和网络共享")
        TipLinkPreference("了解更多", onClick = {})
    }
    item(key = "actions") {
        ActionButtonsPreference(primary = ActionButton("恢复默认", onClick = {}), secondary = ActionButton("查看详情", onClick = {}))
    }
    item(key = "actions3") {
        ActionButtonsPreference(listOf(ActionButton("打开", {}), ActionButton("停止", {}), ActionButton("卸载", {})))
    }
    item(key = "footer") {
        FooterPreference(text = "FooterPreference：页面底部的说明文字。")
    }
}

private fun LazyListScope.colorPickerDemo() {
    section("对话框") {
        var color by remember { mutableStateOf(Color(0xFF3E91FF)) }
        var recent by remember { mutableStateOf(listOf<Color>()) }
        var open by remember { mutableStateOf(false) }
        Preference(
            "选择颜色",
            summary = "#%06X".format(color.toArgb() and 0xFFFFFF),
            onClick = { open = true },
            trailing = { Box(Modifier.size(28.dp).clip(CircleShape).background(color)) },
        )
        if (open) OneuixColorPickerDialog(
            initialColor = color,
            onDismissRequest = { open = false },
            onColorSelected = { c -> color = c; recent = (listOf(c) + recent.filter { it != c }).take(6) },
            recentColors = recent,
        )
    }
    section("内嵌") {
        Padded {
            var color by remember { mutableStateOf(Color(0xFFFC6E4F)) }
            OneuixColorPicker(color, { color = it }, Modifier.fillMaxWidth(), showOpacity = false)
        }
    }
}

/** One UI 带开关的二级页：顶部页面开关条与一级页的开关同步，下面是该功能的详细设置。 */
private fun LazyListScope.switchDetailDemo() {
    item(key = "bar") {
        SwitchBarPreference(
            if (detailSwitchChecked) "开" else "关",
            detailSwitchChecked,
            { detailSwitchChecked = it },
        )
    }
    section("选项") {
        var sound by rememberSaveable { mutableStateOf(true) }
        var vibrate by rememberSaveable { mutableStateOf(false) }
        SwitchPreference("声音", sound, { sound = it }, enabled = detailSwitchChecked)
        PreferenceDivider()
        SwitchPreference("振动", vibrate, { vibrate = it }, enabled = detailSwitchChecked)
    }
    item(key = "footer") { FooterPreference("返回上一页后，一级页上的开关会显示这里的状态。") }
}
