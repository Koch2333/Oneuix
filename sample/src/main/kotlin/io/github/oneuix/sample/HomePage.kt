package io.github.oneuix.sample

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.*
import io.github.oneuix.compose.theme.OneUIXTheme
import io.github.oneuix.preference.*

/** 单独演示页，对应 miuix example 的 ComponentDemo。 */
enum class Demo(val title: String, val group: String) {
    TopAppBar("TopAppBar", "oneuix"),
    Dialog("Dialog", "oneuix"),
    BottomSheet("BottomSheet", "oneuix"),
    Snackbar("Snackbar", "oneuix"),
    PopupMenu("PopupMenu", "oneuix"),
    Slider("Slider", "oneuix"),
    PullToRefresh("PullToRefresh", "oneuix"),
    ColorPicker("ColorPicker", "oneuix"),
    Preferences("Preferences", "oneuix-preference"),
    // 不在主页列表里出现，只由「带二级页的开关」进入
    SwitchDetail("带二级页的开关", ""),
}

@Composable
fun HomePage(open: (Demo) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    TabPage(
        title = "OneUIX",
        subtitle = "One UI 风格的 Compose 组件",
        actions = {
            Box {
                OneUIXIconButton(onClick = { menu = true }) { Glyph(GlyphKind.More) }
                OneUIXPopupMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    items = listOf(
                        OneUIXMenuItem("刷新") {},
                        OneUIXMenuItem("排序方式", dividerAfter = true) {},
                        OneUIXMenuItem("关于") {},
                    ),
                )
            }
        },
    ) {
        item(key = "search") {
            var query by rememberSaveable { mutableStateOf("") }
            OneUIXSearchField(query, { query = it }, hint = "搜索组件")
        }
        basicSection()
        switchSection(open)
        checkboxSection()
        radioSection()
        buttonSection()
        tabRowSection()
        textFieldSection()
        progressSection()
        cardSection()
        tooltipBadgeSection()
        numberPickerSection()
        Demo.entries.filter { it.group.isNotEmpty() }.groupBy { it.group }.forEach { (group, demos) ->
            section(group) {
                demos.forEachIndexed { index, demo ->
                    if (index > 0) PreferenceDivider()
                    Preference(demo.title, onClick = { open(demo) })
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.basicSection() = section("BasicComponent") {
    Preference("标题")
    PreferenceDivider()
    Preference("标题", summary = "摘要文字")
    PreferenceDivider()
    Preference("带主色摘要", summary = "已连接", summaryColor = OneUIXTheme.colors.primary)
    PreferenceDivider()
    Preference("可点击", summary = "按下：平的高亮 + 0.98 回弹", onClick = {})
    PreferenceDivider()
    Preference("不可用", summary = "enabled = false", enabled = false, onClick = {})
}

/** 一级页与二级页共用的开关状态（示例里没有 ViewModel，简单放在顶层）。 */
internal var detailSwitchChecked by mutableStateOf(false)

private fun androidx.compose.foundation.lazy.LazyListScope.switchSection(open: (Demo) -> Unit) = section("Switch") {
    var a by rememberSaveable { mutableStateOf(true) }
    var c by rememberSaveable { mutableStateOf(true) }
    SwitchPreference("开关", a, { a = it }, summary = "点按整行或拖动滑块")
    PreferenceDivider()
    SwitchPreference("带二级页的开关", detailSwitchChecked, { detailSwitchChecked = it }, summary = "点行进二级页，点开关切换", onDetailClick = { open(Demo.SwitchDetail) })
    PreferenceDivider()
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OneUIXSwitch(c, { c = it })
            OneUIXSwitch(!c, { c = !it })
            OneUIXSwitch(true, {}, enabled = false)
            OneUIXSwitch(false, {}, enabled = false)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.checkboxSection() = section("Checkbox") {
    var a by rememberSaveable { mutableStateOf(true) }
    var b by rememberSaveable { mutableStateOf(false) }
    CheckboxPreference("勾选行", a, { a = it })
    PreferenceDivider()
    CheckboxPreference("勾选行", b, { b = it }, summary = "带摘要")
    PreferenceDivider()
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            var c by rememberSaveable { mutableStateOf(true) }
            OneUIXCheckbox(c, { c = it })
            OneUIXCheckbox(!c, { c = !it })
            OneUIXCheckbox(true, {}, enabled = false)
            OneUIXCheckbox(false, {}, enabled = false)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.radioSection() = section("RadioButton") {
    var selected by rememberSaveable { mutableStateOf(0) }
    listOf("15 秒", "30 秒", "1 分钟").forEachIndexed { i, label ->
        if (i > 0) PreferenceDivider()
        RadioPreference(label, selected == i, { selected = i })
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.buttonSection() = section("Button") {
    Padded {
        OneUIXButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("按钮") }
        OneUIXButton(onClick = {}, modifier = Modifier.fillMaxWidth(), enabled = false) { Text("不可用") }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OneUIXIconButton(onClick = {}) { Glyph(GlyphKind.Search) }
            OneUIXIconButton(onClick = {}) { Glyph(GlyphKind.More) }
            OneUIXIconButton(onClick = {}, enabled = false) { Glyph(GlyphKind.Settings) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.tabRowSection() = section("TabRow") {
    var tab by rememberSaveable { mutableStateOf(0) }
    Padded { OneUIXTabRow(listOf("全部", "已安装", "更新"), tab, { tab = it }) }
}

private fun androidx.compose.foundation.lazy.LazyListScope.textFieldSection() = section("TextField") {
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("Galaxy Z Flip") }
    Padded {
        OneUIXTextField(a, { a = it }, hint = "设备名称", modifier = Modifier.fillMaxWidth())
        OneUIXTextField(b, { b = it }, modifier = Modifier.fillMaxWidth())
        OneUIXTextField("不可用", {}, enabled = false, modifier = Modifier.fillMaxWidth())
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.progressSection() = section("ProgressIndicator") {
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            OneUIXCircularProgressIndicator(size = OneUIXProgressSize.SmallTitle)
            OneUIXCircularProgressIndicator(size = OneUIXProgressSize.Small)
            OneUIXCircularProgressIndicator(size = OneUIXProgressSize.Large)
        }
        OneUIXLinearProgressIndicator(progress = 0.65f)
        OneUIXLinearProgressIndicator()
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.cardSection() = section("Card") {
    Padded {
        Text("卡片", style = OneUIXTheme.typography.titleMedium, color = OneUIXTheme.colors.onSurface)
        Text(
            "分组卡片圆角 28dp（homepage_preference_corner_radius），对话框与面板 26dp。",
            style = OneUIXTheme.typography.bodyMedium,
            color = OneUIXTheme.colors.onSurfaceVariant,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.tooltipBadgeSection() = section("Tooltip & Badge") {
    OneUIXTooltipBox(text = "长按出现的提示气泡") {
        Preference("长按显示提示", summary = "淡入 150ms")
    }
    PreferenceDivider()
    Preference("新内容", trailing = { OneUIXBadge(text = "N") })
    PreferenceDivider()
    Preference("未读消息", trailing = { OneUIXBadge(count = 128) })
    PreferenceDivider()
    Preference("有更新", trailing = { OneUIXBadge() })
}

private fun androidx.compose.foundation.lazy.LazyListScope.numberPickerSection() = section("NumberPicker") {
    var hour by rememberSaveable { mutableStateOf(7) }
    var minute by rememberSaveable { mutableStateOf(30) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OneUIXNumberPicker(hour, 0..23, { hour = it }, wrap = true)
        Text(":", style = OneUIXTheme.typography.headlineMedium, color = OneUIXTheme.colors.onSurface)
        OneUIXNumberPicker(minute, 0..59, { minute = it }, wrap = true)
    }
}
