package io.github.oneuix.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.component.OneUIXButton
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
            var notifications by rememberSaveable { mutableStateOf(true) }
            var wifi by rememberSaveable { mutableStateOf(true) }
            var volume by rememberSaveable { mutableStateOf(0.45f) }
            var detail by rememberSaveable { mutableStateOf(false) }
            SideEffect {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            OneUIXTheme(darkTheme = dark) {
                OneUIXScaffold(title = "OneUIX") { insets ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(insets),
                        contentPadding = PaddingValues(horizontal = OneUIXTheme.dimensions.pagePadding, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(OneUIXTheme.dimensions.groupSpacing),
                    ) {
                        item {
                            Text("为单手操作而设计", style = OneUIXTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text("One UI 风格的 Compose 组件库", color = OneUIXTheme.colors.onSurfaceVariant)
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
                                SwitchPreference("深色模式", dark, { dark = it }, summary = "切换整个示例的配色")
                                PreferenceDivider()
                                Preference("主题色", summary = "OneUIX 蓝")
                            }
                        }
                        item {
                            PreferenceGroup(title = "声音与振动") {
                                SliderPreference(
                                    title = "媒体音量",
                                    value = volume,
                                    onValueChange = { volume = it },
                                    summary = "滑杆几何取自 One UI 8 实测资源",
                                )
                            }
                        }
                        item {
                            PreferenceGroup(title = "交互") {
                                SwitchPreference("通知", notifications, { notifications = it }, summary = "整行可点击，状态由调用方管理")
                                PreferenceDivider()
                                SwitchPreference("不可用的开关", false, {}, enabled = false)
                                PreferenceDivider()
                                Preference("关于 OneUIX", summary = if (detail) "0.1.0 · Android Compose 基础版" else "点按显示版本", onClick = { detail = !detail })
                            }
                        }
                        item {
                            OneUIXButton(
                                onClick = { dark = systemDark; notifications = true; wifi = true; volume = 0.45f; detail = false },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("恢复默认设置")
                            }
                        }
                        item {
                            Text(
                                "独立社区项目，与 Samsung 无隶属关系。",
                                style = OneUIXTheme.typography.bodyMedium,
                                color = OneUIXTheme.colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}