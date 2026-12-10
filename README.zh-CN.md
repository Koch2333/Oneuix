# Oneuix

[English](README.md) | **简体中文**

面向 Android 的 One UI 风格 Jetpack Compose 组件库。当前版本 **0.2.4**（0.x 阶段，API 仍可能调整），以 `io.github.oneuix` 为 groupId 发布 AAR，见[使用](#使用)。

独立社区项目，与 Samsung 无隶属关系。不包含 Samsung 字体、图标或其他专有素材，也不声称像素级复刻任何特定 One UI 版本。
尺寸与颜色基线来自对 **One UI 8 / Android 16 系统应用**（`com.android.settings` 16、`com.android.systemui` 16）的静态解包，
见 [docs/apk-baseline.md](docs/apk-baseline.md)、[docs/design-tokens.md](docs/design-tokens.md)、[docs/component-catalog.md](docs/component-catalog.md)，逐项取值出处登记在 [docs/provenance.md](docs/provenance.md)。

## 截图

示例应用（`sample`）在模拟器（API 36）上的截图。

| 主页 | 开关与勾选框 | 对话框 |
| :---: | :---: | :---: |
| <img src="docs/images/home.png" width="260" alt="主页：居中大标题、搜索框与基础列表"> | <img src="docs/images/controls.png" width="260" alt="收起的标题栏，开关与勾选框分组"> | <img src="docs/images/dialog.png" width="260" alt="贴底弹出的对话框"> |
| **颜色选择器** | **带图标与说明的下拉** | **深色模式** |
| <img src="docs/images/colorpicker.png" width="260" alt="颜色选择器对话框：色板、亮度与不透明度滑条"> | <img src="docs/images/spinner.png" width="260" alt="SpinnerPreference 弹出菜单"> | <img src="docs/images/dark-prefs.png" width="260" alt="深色模式下的设置组件页"> |

## 下载示例应用

- **正式版**：[GitHub Releases](https://github.com/Koch2333/Oneuix/releases) 中的 `oneuix-sample-v*.apk`（推送 `v*` 标签时由 `.github/workflows/release.yml` 自动构建）。示例应用的「关于」页会查询 Releases 的最新版本并提示更新。
- **开发版**：每次推送后 [Actions](https://github.com/Koch2333/Oneuix/actions/workflows/ci.yml) 的 CI 运行会上传 `oneuix-sample-<commit>` 构建产物（含 release 与 debug APK，保留 30 天，需登录 GitHub 下载）。

## 模块

| 模块 | 内容 |
| --- | --- |
| `oneuix` | 主题与动效 token、页面骨架与折叠大标题、基础组件（见下表） |
| `oneuix-preference` | 设置页组件：分组、各类设置项、页面开关条、提示卡、说明段等 |
| `sample` | 组件演示应用（组织方式参照 miuix 的 example）：底部导航「主页 / 颜色 / 文字 / 设置」，主页内联展示各组件，复杂组件进独立演示页 |

### oneuix 组件

| 分类 | 组件 |
| --- | --- |
| 页面 | `OneuixTheme`（三星设备上自动使用系统字体 SamsungOne / One UI Sans 并跟随"字体样式"，见 `OneuixFonts`）、`OneuixScaffold`、`OneuixPageHost`（返回栈转场 + 预测性返回）、`OneuixTopAppBar`（下拉展开 / 上滑收起的居中大标题）、`OneuixBottomNavigation`、`OneuixFloatingNavigationBar`（悬浮导航栏：默认同 Galaxy Store 半透明，可配合 `OneuixBackdrop` 做磨砂）、`OneuixBottomBar`、`OneuixTabRow`、`OneuixAboutPage` + `OneuixAboutLink`（"关于应用"页，带检查更新状态） 、`OneuixIcon`（返回 / 更多 / 搜索 / 清除：三星设备上用系统自带图标，其它设备用内置版本） 、`OneuixHaptics`（开关、滑杆、选择器、下拉刷新的触感反馈：三星设备上使用系统自带的振动效果，其它设备用 Android 标准振动） |
| 基础 | `OneuixButton`、`OneuixIconButton`、`OneuixCard`、`OneuixBadge`、`OneuixTooltipBox` |
| 选择 | `OneuixSwitch`（可拖动）、`OneuixCheckbox`、`OneuixRadioButton`、`OneuixSlider`、`OneuixNumberPicker`、`OneuixColorPicker` |
| 输入 | `OneuixTextField`、`OneuixSearchField`（带清除键）、`OneuixSearchBar`（工具栏搜索模式） |
| 浮层 | `OneuixDialog`、`OneuixColorPickerDialog`、`OneuixBottomSheet`、`OneuixPopupMenu`、`OneuixSnackbarHost` |
| 反馈 | `OneuixCircularProgressIndicator`、`OneuixLinearProgressIndicator`、`OneuixPullToRefresh`、`Modifier.oneuixScrollbar` |
| 交互 | `Modifier.oneuixClickable / oneuixToggleable / oneuixSelectable`：One UI 按压高亮 + 回弹缩放 |

### oneuix-preference 组件

`PreferenceGroup`、`PreferenceHeader`、`SubHeaderPreference`、`PreferenceDivider`、`Preference`、`SwitchPreference`、`SwitchBarPreference`、
`CheckboxPreference`、`RadioPreference`、`DropdownPreference`、`SpinnerPreference`（选项带图标与说明）、`ListPreference`（对话框单选）、`SliderPreference`、`SegmentedButtonPreference`、`ThemeSelectPreference`、
`ActionButtonsPreference`、`BannerPreference`、`TipLinkPreference`、`FooterPreference`，以及整页的 `OpenSourceLicensesPage`（开源许可列表 + 许可文本对话框，`OpenSourceLibrary.apache2 / mit` 生成常见声明）。

### 多语言

库内置的少量文字（对话框的「取消 / 完成」、搜索提示、颜色选择器标签、开源许可页标题等）放在 Android 字符串资源里，
默认英文，另带简体中文（`zh-rCN`）与繁体中文（`zh-rTW`、`zh-rHK`），按系统或应用语言自动切换；对应参数也都可以显式传入覆盖。
资源名统一以 `oneuix_` 为前缀（`resourcePrefix`），不会与应用自己的资源冲突。示例应用提供英文与简体中文，并声明了 Android 13+ 的「应用语言」列表。

动效时长与曲线集中在 `OneuixMotion`（页面切换 450ms、按压 100ms / 回弹 350ms、对话框、弹出菜单、提示等），取自解包的 SESL `anim` / `interpolator` 资源。
设计依据见 [docs/architecture.md](docs/architecture.md)。

## 环境与构建

- JDK 17 或 21
- Android SDK Platform 35（最低运行版本 API 23）
- Gradle 8.14.3，由 Wrapper 管理
- Android Gradle Plugin 8.11.1 / Kotlin 2.2.10 / Compose BOM 2025.02.00

使用 Android Studio 打开根目录并同步。通过 Android Studio 设置 SDK 路径，或在未提交的 `local.properties` 中配置 `sdk.dir`。

```powershell
.\gradlew.bat :sample:assembleDebug :oneuix:testDebugUnitTest :sample:lintDebug
```

示例 APK：`sample/build/outputs/apk/debug/sample-debug.apk`；`:sample:assembleRelease` 产出经过 R8 压缩的 release APK（未配置签名时用 debug 密钥签名）。

## 使用

### 依赖

两个模块以 AAR 发布，`oneuix-preference` 会自动带上 `oneuix`：

```kotlin
dependencies {
    implementation("io.github.koch2333:oneuix:0.2.4")
    implementation("io.github.koch2333:oneuix-preference:0.2.4") // 设置页组件，按需
}
```

尚未上传 Maven Central 之前，可以先用以下任一方式：

- **JitPack**：在 `settings.gradle.kts` 的仓库里加 `maven("https://jitpack.io")`，
  依赖写成 `com.github.Koch2333.Oneuix:oneuix:<标签或提交>`、`com.github.Koch2333.Oneuix:oneuix-preference:<标签或提交>`。
- **本地 Maven**：在本仓库运行 `./gradlew publishToMavenLocal`，再在使用方仓库里加 `mavenLocal()`，坐标同上。
- **工程内依赖**：`implementation(project(":oneuix"))`。

### 预测性返回

`OneuixPageHost` 的页面返回、`OneuixDialog`、`OneuixBottomSheet` 都支持 Android 14+ 的预测性返回手势：
页面随手指滑出并露出下层页，对话框与底部面板随手势缩小，松手确认、取消回弹。需要在应用清单的 `<application>` 上加
`android:enableOnBackInvokedCallback="true"`；更早的系统上行为与普通返回键一致。

```kotlin
var stack by rememberSaveable { mutableStateOf(listOf("home")) }
OneuixPageHost(backStack = stack, onBack = { stack = stack.dropLast(1) }) { route ->
    when (route) {
        "home" -> HomePage(open = { stack = stack + it })
        else -> DetailPage(route, onBack = { stack = stack.dropLast(1) })
    }
}
```

### API 稳定性

两个库模块都开启了 Kotlin explicit API 模式，公开 API 的快照保存在 `oneuix/api/oneuix.api` 与 `oneuix-preference/api/oneuix-preference.api`。
CI 会运行 `apiCheck`，改动公开 API 后需执行 `./gradlew apiDump` 并一起提交，让每次 API 变化都在评审里可见。
0.x 版本之间仍可能有不兼容变更，会在发布说明中写明。

### 发布（维护者）

1. 修改 `gradle.properties` 中的 `VERSION_NAME`，提交。
2. 推送同名标签，例如 `git tag v0.1.0 && git push origin v0.1.0`。
3. `.github/workflows/release.yml` 会构建示例 APK 并创建 GitHub Release；`.github/workflows/publish.yml` 会把构件上传到 Central Portal，在 [central.sonatype.com](https://central.sonatype.com) 的 Deployments 中确认后发布。
   需要先在仓库 Secrets 配置 `MAVEN_CENTRAL_USERNAME`、`MAVEN_CENTRAL_PASSWORD`（Portal 的 user token）、`SIGNING_KEY`、`SIGNING_KEY_PASSWORD`（GPG 私钥）。
   使用 `io.github.oneuix` 作为 groupId 需要先在 Central Portal 验证该命名空间（对应 GitHub 组织 `oneuix`）。
   想让示例 APK 使用固定签名，再配置 `SAMPLE_KEYSTORE_BASE64`、`SAMPLE_KEYSTORE_PASSWORD`、`SAMPLE_KEY_ALIAS`、`SAMPLE_KEY_PASSWORD`。

### 示例


```kotlin
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import io.github.oneuix.compose.layout.OneuixScaffold
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*

@Composable
fun Settings() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var volume by rememberSaveable { mutableStateOf(0.4f) }
    OneuixTheme {
        OneuixScaffold(title = "设置") { padding ->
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
  需要 WCAG AA 时改传 `OneuixTheme.colors.onSurfaceVariant`。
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

- Material 3 仍提供容器、点击与 Insets 基础；开关、勾选框、单选、滑杆、顶栏、颜色选择器等为自绘实现。
- 部分值在 SESL 里由代码硬编码、资源中查不到（如颜色选择器的色板色值、标签指示器的滑动时长），按观感推定，在 [docs/provenance.md](docs/provenance.md) 中标为 `[D]`。
- 图标是示例内自绘的占位图形，不引入图标库。
- 大标题通过嵌套滚动收起；内容必须使用 `LazyColumn` 或 `verticalScroll` 并应用传入的内边距。
- 已有尺寸与语义颜色的单元测试；尚无仪器测试与截图回归。主要在模拟器（API 36）上目测验证，尚未与三星真机逐项对比。
- 编译/目标 SDK 暂定 35。
- 不包含动态取色与导航框架；QS 磁贴、胶囊等只在 SystemUI 出现的样式不做。

groupId 与包名 `io.github.oneuix` 已确定；上传 Maven Central 前需在 Central Portal 验证该命名空间。

## 致谢

- [miuix](https://github.com/compose-miuix-ui/miuix)：本项目很大程度上参考了Miuix的思路和经验，感谢该项目的所有贡献者所做出的努力，Miuix是一个出色的项目，我们向其学习。
- Samsung One UI 公开的设计规范，为组件的样式与交互提供了依据。

## 许可证

[Apache License 2.0](LICENSE)
