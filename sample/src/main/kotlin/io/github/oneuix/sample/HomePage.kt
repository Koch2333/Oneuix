package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.*
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*

/** 单独演示页，对应 miuix example 的 ComponentDemo。 */
enum class Demo(val title: String, val group: String, @StringRes val titleRes: Int = 0) {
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
    SwitchDetail("SwitchDetail", "", R.string.switch_detail),
}

/** 列表与标题里显示的名称：组件名本身不翻译，只有中文说明性的标题走资源。 */
@Composable
fun Demo.label(): String = if (titleRes != 0) stringResource(titleRes) else title

@Composable
fun HomePage(open: (Demo) -> Unit, onAbout: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    TabPage(
        title = "Oneuix",
        subtitle = stringResource(R.string.home_subtitle),
        actions = {
            Box {
                OneuixIconButton(onClick = { menu = true }) { Glyph(GlyphKind.More) }
                OneuixPopupMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    items = listOf(
                        OneuixMenuItem(stringResource(R.string.menu_refresh)) {},
                        OneuixMenuItem(stringResource(R.string.sort_by), dividerAfter = true) {},
                        OneuixMenuItem(stringResource(R.string.about)) { onAbout() },
                    ),
                )
            }
        },
    ) {
        item(key = "search") {
            var query by rememberSaveable { mutableStateOf("") }
            OneuixSearchField(query, { query = it }, hint = stringResource(R.string.search_components))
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
                    Preference(demo.label(), onClick = { open(demo) })
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.basicSection() = section("BasicComponent") {
    Preference(stringResource(R.string.title))
    PreferenceDivider()
    Preference(stringResource(R.string.title), summary = stringResource(R.string.summary_text))
    PreferenceDivider()
    Preference(stringResource(R.string.primary_summary), summary = stringResource(R.string.connected), summaryColor = OneuixTheme.colors.primary)
    PreferenceDivider()
    Preference(stringResource(R.string.clickable), summary = stringResource(R.string.clickable_summary), onClick = {})
    PreferenceDivider()
    Preference(stringResource(R.string.disabled), summary = "enabled = false", enabled = false, onClick = {})
}

/** 一级页与二级页共用的开关状态（示例里没有 ViewModel，简单放在顶层）。 */
internal var detailSwitchChecked by mutableStateOf(false)

private fun androidx.compose.foundation.lazy.LazyListScope.switchSection(open: (Demo) -> Unit) = section("Switch") {
    var a by rememberSaveable { mutableStateOf(true) }
    var c by rememberSaveable { mutableStateOf(true) }
    SwitchPreference(stringResource(R.string.switch_title), a, { a = it }, summary = stringResource(R.string.switch_summary))
    PreferenceDivider()
    SwitchPreference(stringResource(R.string.switch_detail), detailSwitchChecked, { detailSwitchChecked = it }, summary = stringResource(R.string.switch_detail_summary), onDetailClick = { open(Demo.SwitchDetail) })
    PreferenceDivider()
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OneuixSwitch(c, { c = it })
            OneuixSwitch(!c, { c = !it })
            OneuixSwitch(true, {}, enabled = false)
            OneuixSwitch(false, {}, enabled = false)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.checkboxSection() = section("Checkbox") {
    var a by rememberSaveable { mutableStateOf(true) }
    var b by rememberSaveable { mutableStateOf(false) }
    CheckboxPreference(stringResource(R.string.checkbox_row), a, { a = it })
    PreferenceDivider()
    CheckboxPreference(stringResource(R.string.checkbox_row), b, { b = it }, summary = stringResource(R.string.with_summary))
    PreferenceDivider()
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            var c by rememberSaveable { mutableStateOf(true) }
            OneuixCheckbox(c, { c = it })
            OneuixCheckbox(!c, { c = !it })
            OneuixCheckbox(true, {}, enabled = false)
            OneuixCheckbox(false, {}, enabled = false)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.radioSection() = section("RadioButton") {
    var selected by rememberSaveable { mutableStateOf(0) }
    listOf(stringResource(R.string.timeout_15s), stringResource(R.string.timeout_30s), stringResource(R.string.timeout_1m)).forEachIndexed { i, label ->
        if (i > 0) PreferenceDivider()
        RadioPreference(label, selected == i, { selected = i })
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.buttonSection() = section("Button") {
    Padded {
        OneuixButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.button)) }
        OneuixButton(onClick = {}, modifier = Modifier.fillMaxWidth(), enabled = false) { Text(stringResource(R.string.disabled)) }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OneuixIconButton(onClick = {}) { Glyph(GlyphKind.Search) }
            OneuixIconButton(onClick = {}) { Glyph(GlyphKind.More) }
            OneuixIconButton(onClick = {}, enabled = false) { Glyph(GlyphKind.Settings) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.tabRowSection() = section("TabRow") {
    var tab by rememberSaveable { mutableStateOf(0) }
    Padded { OneuixTabRow(listOf(stringResource(R.string.tab_all), stringResource(R.string.tab_installed), stringResource(R.string.tab_updates)), tab, { tab = it }) }
}

private fun androidx.compose.foundation.lazy.LazyListScope.textFieldSection() = section("TextField") {
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("Galaxy Z Flip") }
    Padded {
        OneuixTextField(a, { a = it }, hint = stringResource(R.string.device_name), modifier = Modifier.fillMaxWidth())
        OneuixTextField(b, { b = it }, modifier = Modifier.fillMaxWidth())
        OneuixTextField(stringResource(R.string.disabled), {}, enabled = false, modifier = Modifier.fillMaxWidth())
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.progressSection() = section("ProgressIndicator") {
    Padded {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            OneuixCircularProgressIndicator(size = OneuixProgressSize.SmallTitle)
            OneuixCircularProgressIndicator(size = OneuixProgressSize.Small)
            OneuixCircularProgressIndicator(size = OneuixProgressSize.Large)
        }
        OneuixLinearProgressIndicator(progress = 0.65f)
        OneuixLinearProgressIndicator()
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.cardSection() = section("Card") {
    Padded {
        Text(stringResource(R.string.card), style = OneuixTheme.typography.titleMedium, color = OneuixTheme.colors.onSurface)
        Text(
            stringResource(R.string.card_body),
            style = OneuixTheme.typography.bodyMedium,
            color = OneuixTheme.colors.onSurfaceVariant,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.tooltipBadgeSection() = section("Tooltip & Badge") {
    OneuixTooltipBox(text = stringResource(R.string.tooltip_text)) {
        Preference(stringResource(R.string.tooltip_row), summary = stringResource(R.string.tooltip_summary))
    }
    PreferenceDivider()
    Preference(stringResource(R.string.badge_new), trailing = { OneuixBadge(text = "N") })
    PreferenceDivider()
    Preference(stringResource(R.string.badge_unread), trailing = { OneuixBadge(count = 128) })
    PreferenceDivider()
    Preference(stringResource(R.string.badge_update), trailing = { OneuixBadge() })
}

private fun androidx.compose.foundation.lazy.LazyListScope.numberPickerSection() = section("NumberPicker") {
    var hour by rememberSaveable { mutableStateOf(7) }
    var minute by rememberSaveable { mutableStateOf(30) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OneuixNumberPicker(hour, 0..23, { hour = it }, wrap = true)
        Text(":", style = OneuixTheme.typography.headlineMedium, color = OneuixTheme.colors.onSurface)
        OneuixNumberPicker(minute, 0..59, { minute = it }, wrap = true)
    }
}
