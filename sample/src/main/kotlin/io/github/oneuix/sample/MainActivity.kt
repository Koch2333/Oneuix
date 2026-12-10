package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import io.github.oneuix.compose.component.OneuixBottomNavigation
import io.github.oneuix.compose.component.OneuixNavItem
import io.github.oneuix.compose.layout.OneuixPageHost
import io.github.oneuix.compose.theme.OneuixTheme

enum class ThemeMode { System, Light, Dark }

/** 示例结构对齐 miuix 的 example：底部导航分页 + 主页内联组件 + 单独演示页。 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var mode by rememberSaveable { mutableStateOf(ThemeMode.System) }
            val dark = when (mode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            SideEffect {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            OneuixTheme(darkTheme = dark) {
                SampleApp(mode = mode, onModeChange = { mode = it })
            }
        }
    }
}

@Composable
private fun SampleApp(mode: ThemeMode, onModeChange: (ThemeMode) -> Unit) {
    // 回退栈用 "/" 连接成字符串，方便 rememberSaveable 保存
    var stack by rememberSaveable { mutableStateOf("main") }
    var tab by rememberSaveable { mutableStateOf(0) }
    fun push(route: String) { stack = "$stack/$route" }
    fun pop() { stack = stack.substringBeforeLast("/", "main") }

    // 转场、预测性返回、各层页面状态保存都由 OneuixPageHost 处理
    OneuixPageHost(backStack = stack.split("/"), onBack = { pop() }) { route ->
        when (route) {
            "main" -> MainShell(tab = tab, onTabChange = { tab = it }, mode = mode, onModeChange = onModeChange, open = { push(it.name) }, onAbout = { push("about") })
            "search" -> SearchPage(onBack = { pop() }, open = { push(it.name) })
            "about" -> AboutPage(onBack = { pop() }, onLicenses = { push("licenses") })
            "licenses" -> LicensesPage(onBack = { pop() })
            else -> DemoPage(demo = Demo.valueOf(route), onBack = { pop() }, onSearch = { push("search") })
        }
    }
}

@Composable
private fun MainShell(
    tab: Int,
    onTabChange: (Int) -> Unit,
    mode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit,
    open: (Demo) -> Unit,
    onAbout: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(OneuixTheme.colors.background)) {
        Box(
            Modifier
                .weight(1f)
                // 底部导航自己处理导航栏 inset，页面里不要再加一次
                .consumeWindowInsets(WindowInsets.navigationBars),
        ) {
            val tabs = rememberSaveableStateHolder()
            Crossfade(targetState = tab, animationSpec = tween(150), label = "tab") { page ->
                tabs.SaveableStateProvider(page) {
                    when (page) {
                        0 -> HomePage(open = open, onAbout = onAbout)
                        1 -> ColorPage()
                        2 -> TextStylePage()
                        else -> SettingsPage(mode = mode, onModeChange = onModeChange, onAbout = onAbout)
                    }
                }
            }
        }
        OneuixBottomNavigation(
            items = listOf(
                OneuixNavItem(stringResource(R.string.tab_home), icon = { Glyph(GlyphKind.Home) }),
                OneuixNavItem(stringResource(R.string.tab_colors), icon = { Glyph(GlyphKind.Palette) }),
                OneuixNavItem(stringResource(R.string.tab_text), icon = { Glyph(GlyphKind.Text) }),
                OneuixNavItem(stringResource(R.string.settings), icon = { Glyph(GlyphKind.Settings) }),
            ),
            selectedIndex = tab,
            onSelect = onTabChange,
        )
    }
}

