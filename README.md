# OneUIX

面向 Android 的 One UI 风格 Jetpack Compose 组件库。当前为 **0.1.0 基础原型**，API 尚不稳定，未发布 Maven 制品。

独立社区项目，与 Samsung 无隶属关系。不包含 Samsung 字体、图标或其他专有素材，也不声称像素级复刻任何特定 One UI 版本。

## 模块

| 模块 | 职责 |
| --- | --- |
| `oneuix` | 主题 token、Material 3 互操作、按钮、卡片、开关、大标题页面 |
| `oneuix-preference` | 设置分组、普通设置项、开关设置项、分割线 |
| `sample` | 可交互 Android 示例，支持深浅色切换 |

参考 miuix 的“基础 UI / 设置组件 / 示例”分层，当前不引入其依赖，也未复制其实现。设计依据与参考版本见 [docs/architecture.md](docs/architecture.md)。

## 环境与构建

- JDK 17 或 21
- Android SDK Platform 35（最低运行版本 API 23）
- Gradle 8.14.3，由 Wrapper 管理
- Android Gradle Plugin 8.11.1 / Kotlin 2.2.10 / Compose BOM 2025.02.00

使用 Android Studio 打开根目录并同步。通过 Android Studio 设置 SDK 路径，或在未提交的 `local.properties` 中配置 `sdk.dir`。

```powershell
.\gradlew.bat :sample:assembleDebug :oneuix:testDebugUnitTest :sample:lintDebug
```

示例 APK：`sample/build/outputs/apk/debug/sample-debug.apk`。

## 使用

当前通过本地工程依赖接入；以下不是已发布的 Maven 坐标：

```kotlin
dependencies {
    implementation(project(":oneuix"))
    implementation(project(":oneuix-preference")) // 按需
}
```

```kotlin
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import io.github.oneuix.compose.layout.OneUIXScaffold
import io.github.oneuix.compose.theme.OneUIXTheme
import io.github.oneuix.preference.PreferenceGroup
import io.github.oneuix.preference.SwitchPreference

@Composable
fun Settings() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    OneUIXTheme {
        OneUIXScaffold(title = "设置") { padding ->
            LazyColumn(Modifier.padding(padding)) {
                item {
                    PreferenceGroup(title = "通知") {
                        SwitchPreference(
                            title = "允许通知",
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                        )
                    }
                }
            }
        }
    }
}
```

组件状态由调用方持有。`SwitchPreference` 由整行提供唯一的开关语义，内部开关不创建第二个可点击入口。设置项不固定高度，允许长文本与大字号换行。

## 当前边界

- Material 3 是明确的实现基础，按钮、开关及大标题行为尚不是独立绘制的 One UI 精确实现。
- 大标题通过嵌套滚动收起；`OneUIXScaffold` 内容必须使用 `LazyColumn` 或 `verticalScroll` 并应用传入的内边距。
- 已提供语义颜色对比度单元测试；尚未提供仪器测试、截图回归和真机无障碍验证。
- 编译/目标 SDK 暂定 35；Lint 对较新 SDK 有升级提示，未宣称已验证新版本平台行为。
- 不包含动态取色、图标库、导航框架、弹窗、滑块或发布流水线。
- 对外命名空间 `io.github.oneuix` 为暂定，不代表对应 GitHub 组织或制品已注册。
