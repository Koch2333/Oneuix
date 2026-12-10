package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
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
            title = demo.label(),
            subtitle = if (demo == Demo.TopAppBar) stringResource(R.string.topappbar_subtitle) else null,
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
    section(R.string.how_it_works) {
        Preference(stringResource(R.string.expand), summary = stringResource(R.string.expand_summary))
        PreferenceDivider()
        Preference(stringResource(R.string.collapse), summary = stringResource(R.string.collapse_summary))
        PreferenceDivider()
        Preference(stringResource(R.string.snap), summary = stringResource(R.string.snap_summary))
    }
    items(12) { i -> PreferenceGroup { Preference(stringResource(R.string.item_n, i + 1)) } }
}

private fun LazyListScope.dialogDemo() = section("Dialog") {
    var simple by remember { mutableStateOf(false) }
    var destructive by remember { mutableStateOf(false) }
    var three by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf(false) }
    Preference(stringResource(R.string.dialog_simple), onClick = { simple = true })
    PreferenceDivider()
    Preference(stringResource(R.string.dialog_destructive), summary = stringResource(R.string.dialog_destructive_summary), onClick = { destructive = true })
    PreferenceDivider()
    Preference(stringResource(R.string.dialog_three), summary = stringResource(R.string.dialog_three_summary), onClick = { three = true })
    PreferenceDivider()
    Preference(stringResource(R.string.dialog_custom), summary = stringResource(R.string.dialog_custom_summary), onClick = { custom = true })
    if (simple) OneuixDialog(
        onDismissRequest = { simple = false },
        title = stringResource(R.string.location_title),
        message = stringResource(R.string.location_message),
        confirmText = stringResource(R.string.allow),
        dismissText = stringResource(R.string.deny),
        onConfirm = {},
    )
    if (destructive) OneuixDialog(
        onDismissRequest = { destructive = false },
        title = stringResource(R.string.delete_title),
        confirmText = stringResource(R.string.delete),
        dismissText = stringResource(R.string.cancel),
        destructive = true,
        onConfirm = {},
    )
    if (three) OneuixDialog(
        onDismissRequest = { three = false },
        title = stringResource(R.string.save_title),
        message = stringResource(R.string.save_message),
        buttons = listOf(
            OneuixDialogButton(stringResource(R.string.cancel)) {},
            OneuixDialogButton(stringResource(R.string.discard), destructive = true) {},
            OneuixDialogButton(stringResource(R.string.save)) {},
        ),
    )
    if (custom) {
        var choice by remember { mutableStateOf(0) }
        OneuixDialog(
            onDismissRequest = { custom = false },
            title = stringResource(R.string.screen_timeout),
            buttons = listOf(OneuixDialogButton(stringResource(R.string.cancel)) {}),
        ) {
            listOf(stringResource(R.string.timeout_15s), stringResource(R.string.timeout_30s), stringResource(R.string.timeout_1m), stringResource(R.string.timeout_2m)).forEachIndexed { i, label ->
                RadioPreference(label, choice == i, { choice = i })
            }
        }
    }
}

private fun LazyListScope.bottomSheetDemo() = section("BottomSheet") {
    var sheet by remember { mutableStateOf(false) }
    Preference(stringResource(R.string.open_sheet), summary = stringResource(R.string.open_sheet_summary), onClick = { sheet = true })
    if (sheet) OneuixBottomSheet(onDismissRequest = { sheet = false }, title = stringResource(R.string.share)) {
        listOf(stringResource(R.string.copy_link), stringResource(R.string.quick_share), stringResource(R.string.nearby_devices), stringResource(R.string.save_to_files)).forEach { Preference(it, onClick = { sheet = false }) }
    }
}

private fun LazyListScope.snackbarDemo(state: OneuixSnackbarState) = section("Snackbar") {
    val copied = stringResource(R.string.copied)
    val deleted = stringResource(R.string.deleted_one)
    val undo = stringResource(R.string.undo)
    Preference(stringResource(R.string.text_only), summary = stringResource(R.string.shown_2s), onClick = { state.show(copied) })
    PreferenceDivider()
    Preference(stringResource(R.string.with_action), summary = stringResource(R.string.shown_3_5s), onClick = { state.show(deleted, undo) {} })
}

private fun LazyListScope.popupMenuDemo() = section("PopupMenu") {
    var menu by remember { mutableStateOf(false) }
    var sort by rememberSaveable { mutableStateOf(0) }
    Box {
        Preference(stringResource(R.string.popup_menu), summary = stringResource(R.string.popup_menu_summary), onClick = { menu = true })
        OneuixPopupMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            items = listOf(
                OneuixMenuItem(stringResource(R.string.edit)) {},
                OneuixMenuItem(stringResource(R.string.share), dividerAfter = true) {},
                OneuixMenuItem(stringResource(R.string.disabled), enabled = false) {},
                OneuixMenuItem(stringResource(R.string.settings)) {},
            ),
        )
    }
    PreferenceDivider()
    DropdownPreference(stringResource(R.string.sort_by), listOf(stringResource(R.string.sort_name), stringResource(R.string.sort_date), stringResource(R.string.sort_size)), sort, { sort = it })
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
        SliderPreference(stringResource(R.string.media_volume), v, { v = it })
        SliderPreference(stringResource(R.string.brightness), b, { b = it }, thick = true, summary = stringResource(R.string.thick_track))
    }
}

private fun LazyListScope.refreshList(refreshing: Boolean) {
    section("PullToRefresh") {
        Preference(stringResource(R.string.pull_to_refresh), summary = if (refreshing) stringResource(R.string.refreshing) else stringResource(R.string.pull_hint))
    }
    items(15) { i -> PreferenceGroup { Preference(stringResource(R.string.item_n, i + 1)) } }
}

private fun LazyListScope.preferencesDemo() {
    item(key = "banner") {
        var visible by rememberSaveable { mutableStateOf(true) }
        AnimatedVisibility(visible, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            BannerPreference(
                title = stringResource(R.string.banner_title),
                summary = stringResource(R.string.banner_summary),
                onDismiss = { visible = false },
                actions = {
                    Text(stringResource(R.string.later), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    Text(stringResource(R.string.update), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                },
            )
        }
    }
    item(key = "switchbar") {
        var on by rememberSaveable { mutableStateOf(true) }
        SwitchBarPreference("WLAN", on, { on = it }, summary = if (on) stringResource(R.string.state_on) else stringResource(R.string.state_off))
    }
    section("SwitchPreference") {
        var a by rememberSaveable { mutableStateOf(true) }
        var b by rememberSaveable { mutableStateOf(false) }
        SwitchPreference(stringResource(R.string.basic_switch), a, { a = it })
        PreferenceDivider()
        SwitchPreference("Wi-Fi", b, { b = it }, summary = "Oneuix-Demo", summaryColor = OneuixTheme.colors.primary, onDetailClick = {})
        PreferenceDivider()
        SwitchPreference(stringResource(R.string.disabled), false, {}, enabled = false)
    }
    section("CheckboxPreference") {
        var a by rememberSaveable { mutableStateOf(true) }
        var b by rememberSaveable { mutableStateOf(false) }
        CheckboxPreference(stringResource(R.string.auto_sync), a, { a = it })
        PreferenceDivider()
        CheckboxPreference(stringResource(R.string.backup_wlan), b, { b = it })
    }
    section("RadioPreference") {
        var s by rememberSaveable { mutableStateOf(1) }
        listOf(stringResource(R.string.quality_standard), stringResource(R.string.quality_high), stringResource(R.string.quality_highest)).forEachIndexed { i, label ->
            if (i > 0) PreferenceDivider()
            RadioPreference(label, s == i, { s = i }, onDetailClick = if (i == 2) ({}) else null)
        }
    }
    section("DropdownPreference") {
        var f by rememberSaveable { mutableStateOf(1) }
        DropdownPreference(stringResource(R.string.font_size), listOf(stringResource(R.string.size_small), stringResource(R.string.size_default), stringResource(R.string.size_large), stringResource(R.string.size_xlarge)), f, { f = it })
    }
    section("SpinnerPreference") {
        var net by rememberSaveable { mutableStateOf(0) }
        SpinnerPreference(
            stringResource(R.string.network_type),
            listOf(
                SpinnerEntry("5G / LTE / 3G / 2G", summary = stringResource(R.string.network_auto), icon = { Glyph(GlyphKind.Settings) }),
                SpinnerEntry("LTE / 3G / 2G", summary = stringResource(R.string.network_saver), icon = { Glyph(GlyphKind.Home) }),
                SpinnerEntry(stringResource(R.string.network_3g), summary = stringResource(R.string.network_3g_summary), icon = { Glyph(GlyphKind.Text) }),
            ),
            net,
            { net = it },
        )
    }
    section("ListPreference") {
        var timeout by rememberSaveable { mutableStateOf(1) }
        ListPreference(stringResource(R.string.screen_timeout), listOf(stringResource(R.string.timeout_15s), stringResource(R.string.timeout_30s), stringResource(R.string.timeout_1m), stringResource(R.string.timeout_2m), stringResource(R.string.timeout_5m), stringResource(R.string.timeout_10m)), timeout, { timeout = it })
        PreferenceDivider()
        var mode by rememberSaveable { mutableStateOf(0) }
        ListPreference(
            stringResource(R.string.battery_mode),
            listOf(stringResource(R.string.battery_optimized), stringResource(R.string.battery_saver), stringResource(R.string.battery_performance)),
            mode,
            { mode = it },
            summaries = listOf(stringResource(R.string.battery_optimized_summary), stringResource(R.string.battery_saver_summary), stringResource(R.string.battery_performance_summary)),
        )
    }
    section("SegmentedButtonPreference") {
        var seg by rememberSaveable { mutableStateOf(0) }
        SegmentedButtonPreference(listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark)), seg, { seg = it })
    }
    section("SubHeader & TipLink") {
        SubHeaderPreference(stringResource(R.string.subheader))
        Preference(stringResource(R.string.sim_manager))
        PreferenceDivider()
        Preference(stringResource(R.string.hotspot))
        TipLinkPreference(stringResource(R.string.learn_more), onClick = {})
    }
    item(key = "actions") {
        ActionButtonsPreference(primary = ActionButton(stringResource(R.string.reset_default), onClick = {}), secondary = ActionButton(stringResource(R.string.view_details), onClick = {}))
    }
    item(key = "actions3") {
        ActionButtonsPreference(listOf(ActionButton(stringResource(R.string.open), {}), ActionButton(stringResource(R.string.stop), {}), ActionButton(stringResource(R.string.uninstall), {})))
    }
    item(key = "footer") {
        FooterPreference(text = stringResource(R.string.footer_demo))
    }
}

private fun LazyListScope.colorPickerDemo() {
    section(R.string.dialog) {
        var color by remember { mutableStateOf(Color(0xFF3E91FF)) }
        var recent by remember { mutableStateOf(listOf<Color>()) }
        var open by remember { mutableStateOf(false) }
        Preference(
            stringResource(R.string.choose_color),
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
    section(R.string.embedded) {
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
            if (detailSwitchChecked) stringResource(R.string.on_short) else stringResource(R.string.off_short),
            detailSwitchChecked,
            { detailSwitchChecked = it },
        )
    }
    section(R.string.options) {
        var sound by rememberSaveable { mutableStateOf(true) }
        var vibrate by rememberSaveable { mutableStateOf(false) }
        SwitchPreference(stringResource(R.string.sound), sound, { sound = it }, enabled = detailSwitchChecked)
        PreferenceDivider()
        SwitchPreference(stringResource(R.string.vibration), vibrate, { vibrate = it }, enabled = detailSwitchChecked)
    }
    item(key = "footer") { FooterPreference(stringResource(R.string.switch_detail_footer)) }
}
