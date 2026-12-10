package io.github.oneuix.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import io.github.oneuix.compose.component.OneUIXBottomNavigation
import io.github.oneuix.compose.component.OneUIXNavItem
import io.github.oneuix.compose.layout.OneUIXTransitions
import io.github.oneuix.compose.theme.OneUIXTheme

enum class ThemeMode(val label: String) { System("跟随系统"), Light("浅色"), Dark("深色") }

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
            OneUIXTheme(darkTheme = dark) {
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

    BackHandler(enabled = stack.contains("/")) { pop() }
    // 页面离开组合时保存其 rememberSaveable 状态（列表滚动位置等），返回时恢复
    val holder = rememberSaveableStateHolder()
    AnimatedContent(
        targetState = stack,
        transitionSpec = {
            if (targetState.length > initialState.length) OneUIXTransitions.forward() else OneUIXTransitions.backward()
        },
        label = "route",
    ) { current ->
        holder.SaveableStateProvider(current) {
            when (val route = current.substringAfterLast("/")) {
                "main" -> MainShell(tab = tab, onTabChange = { tab = it }, mode = mode, onModeChange = onModeChange, open = { push(it.name) })
                "search" -> SearchPage(onBack = { pop() }, open = { push(it.name) })
                else -> DemoPage(demo = Demo.valueOf(route), onBack = { pop() }, onSearch = { push("search") })
            }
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
) {
    Column(Modifier.fillMaxSize().background(OneUIXTheme.colors.background)) {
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
                        0 -> HomePage(open = open)
                        1 -> ColorPage()
                        2 -> TextStylePage()
                        else -> SettingsPage(mode = mode, onModeChange = onModeChange)
                    }
                }
            }
        }
        OneUIXBottomNavigation(
            items = listOf(
                OneUIXNavItem("主页", icon = { Glyph(GlyphKind.Home) }),
                OneUIXNavItem("颜色", icon = { Glyph(GlyphKind.Palette) }),
                OneUIXNavItem("文字", icon = { Glyph(GlyphKind.Text) }),
                OneUIXNavItem("设置", icon = { Glyph(GlyphKind.Settings) }),
            ),
            selectedIndex = tab,
            onSelect = onTabChange,
        )
    }
}

