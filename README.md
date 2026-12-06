# OneUIX

面向 Android 的 One UI 风格 Jetpack Compose 组件库。当前为 **0.1.0 基础原型**，API 尚不稳定，未发布 Maven 制品。

独立社区项目，与 Samsung 无隶属关系。不包含 Samsung 字体、图标或其他专有素材，也不声称像素级复刻任何特定 One UI 版本。
尺寸与颜色基线来自对 **One UI 8 / Android 16 系统应用**（`com.android.settings` 16、`com.android.systemui` 16）的静态解包，
见 [docs/apk-baseline.md](docs/apk-baseline.md)、[docs/design-tokens.md](docs/design-tokens.md)、[docs/component-catalog.md](docs/component-catalog.md)，逐项取值出处登记在 [docs/provenance.md](docs/provenance.md)。

## 模块

| 模块 | 职责 |
| --- | --- |
| `oneuix` | 主题 token（颜色/尺寸/字号/附加语义色）、Material 3 互操作、按钮、卡片、35dp 开关、自绘折叠顶栏与页面骨架 |
| `oneuix-preference` | 设置分组、分组标题、普通/开关/滑杆/单选设置项、页面开关条、提示卡、说明段、双动作按钮行、分割线 |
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
import io.github.oneuix.preference.*

@Composable
fun Settings() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var volume by rememberSaveable { mutableStateOf(0.4f) }
    OneUIXTheme {
        OneUIXScaffold(title = "设置") { padding ->
            LazyColumn(Modifier.padding(padding)) {
                item {
                    SwitchBarPreference("WLAN", enabled, { enabled = it }, summary = "已连接")
                }
                item {
                    PreferenceGroup(title = "通知") {
                        SwitchPreference(
                            title = "允许通知",
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                        )
                        PreferenceDivider()
                        SliderPreference(
                            title = "媒体音量",
                            value = volume,
                            onValueChange = { volume = it },
                        )
                    }
                }
            }
        }
    }
}
```

组件状态由调用方持有。`SwitchPreference` 与 `SwitchBarPreference` 由整行提供唯一的开关语义，内部开关不创建第二个可点击入口。
设置项不固定高度，允许长文本与大字号换行（实测基线为最小 56dp）。

## 尺寸与颜色基线

- 设置项：最小高 56dp、行内边距 12dp/2dp、图标 36dp（槽 56dp）、文本上下 14dp。
- 分组标题：13sp 半粗，起点 12dp，上 13dp / 下 5dp，颜色 `#848487`（浅）/ `#99999E`（深）；该实测色对页面底色约 3.3:1，
  需要 WCAG AA 时改传 `OneUIXTheme.colors.onSurfaceVariant`。
- 分割线：1dp，左右各内缩 10dp。
- 顶栏：收起 64dp、展开 179dp、顶部内边距 8dp、标题内缩 28dp，大标题 34sp 折起到 22sp，副标题 15sp。
- 开关：轨道 35×20dp、圆角 10dp，滑块 20dp 圆 + 2dp 描边，打开时轨道与描边取主色。
- 圆角：分组卡片 28dp、面板/对话框 26dp、按钮 18dp、页面开关条 28dp、提示卡 28dp、动作按钮 26dp。
- 提示卡与说明段：卡片内边距 20/20/20/8dp、图标 24dp、标题 20sp、正文 14sp；说明段行高 58.5dp、文本上 16dp / 下 8dp。
- 单选与动作按钮：单选 32dp 画布（18dp 圈 + 10dp 内点）；动作按钮 52dp 高、26dp 圆角、灰调底 `#E4E4E7`/`#2D2D30`、文字 17sp。
- 字号：列表主文 17sp、说明与分组标题 13sp、按钮 15sp、大标题 34sp。
- 主色保留 `#0065CB`（实测 SESL 强调色是 `#387AFF`，白字对比度不足 4.5:1）。
- 页面底色/分组表面保留 `#F2F2F2`/`#FFFFFF`：实测的 `#FCFCFF`/`#FAFAFF` 之间没有可见层次，无法承载分组卡片模型。

完整表格、解析方法与偏离记录见 [docs/design-tokens.md](docs/design-tokens.md)，
`oneuix/src/test/.../MetricTest.kt` 与 `ThemeTest.kt` 锁定这些数值。

## 当前边界

- Material 3 仍提供容器、点击与 Insets 基础；开关、单选、滑杆轨道、顶栏为自绘实现。
- 大标题展开区留白，尚未放搜索入口；开关不支持拖动切换与涟漪反馈。
- 滑杆只实现静态几何（3dp 轨道、13dp 滑块），按下时轨道展开到 13dp 的效果未实现。
- 提示卡的关闭图标、单选行的详情入口都是自绘占位图形（不引入图标库）；提示卡内按钮排版由调用方决定，默认走主色文字按钮。
- 大标题通过嵌套滚动收起；内容必须使用 `LazyColumn` 或 `verticalScroll` 并应用传入的内边距。
- 已提供语义颜色对比度与尺寸规格单元测试；尚未提供仪器测试、截图回归和真机无障碍验证。
- 编译/目标 SDK 暂定 35；解包样本是 API 36，新平台行为未在设备上验证。
- 不包含动态取色、图标库、导航框架、对话框、QS 磁贴或发布流水线。

对外命名空间 `io.github.oneuix` 为暂定，不代表对应 GitHub 组织或制品已注册。