# APK 提取基线（One UI 8 / Android 16）

本文件记录 OneUIX 视觉基线的**实测来源**：两份 Samsung 系统应用的解包结果、统计口径和局限。
Token 数值见 [design-tokens.md](design-tokens.md)，组件清单见 [component-catalog.md](component-catalog.md)。

## 样本

| 文件 | 包名 | versionName / Code | minSdk / targetSdk | 字节 | SHA-256（前 16 位） |
| --- | --- | --- | --- | --- | --- |
| `设置_16.apk` | `com.android.settings` | 16 / 36 | 36 / 36 | 71,533,233 | `8ccd132aaa6adb7a…` |
| `系统 UI_16.apk` | `com.android.systemui` | 16 / 36 | 36 / 36 | 60,560,487 | `652de0be4e4966a9…` |

两者都是 `compileSdkVersion 36`、`platformBuildVersionName 16`，即 Android 16（One UI 8）系统分区应用。
`versionName` 在 Samsung 系统应用里等于平台版本号，不能当作应用自身的版本次号。

### 静态清单

| 指标 | Settings | SystemUI |
| --- | --- | --- |
| classes.dex 个数 | 4 | 4 |
| 顶层类（JADX 元数据） | 16,284 | 21,722 |
| `resources.arsc` 资源条目 | 9,505 | 9,276 |
| 解包出的资源文件 | 9,244 | 9,112 |
| 唯一布局名（含多配置） | 2,888（3,344 个文件） | 1,531（1,581 个文件） |
| `dimen` 声明（含多配置） | 5,902 | 7,201 |
| `color` 声明（含多配置） | 3,630 | 3,135 |
| `style` 声明 | 2,862 | 2,695 |
| 资源限定符配置数 | 215 | 285 |

`resources.arsc` 的类型条目数（Settings）：`string` 15,290、`dimen` 5,532、`id` 4,694、`drawable` 3,963、`layout` 3,344、`color` 3,287、`style` 2,755、`attr` 2,068、`xml` 747、`array` 544、`integer` 247、`anim` 211、`bool` 143、`raw` 145、`plurals` 119、`interpolator` 63、`animator` 51、`menu` 51、`mipmap` 21、`fraction` 13、`navigation` 4。
它按类型条目统计，与上面的"文件数"口径不同，不能相互换算。

Manifest 组件声明在 512 条处触发了提取上限（`Settings$*Activity` 一族有数百个都是 `FRAGMENT_CLASS` 的壳 Activity），
因此本文件不对组件总数下结论；需要精确清单时重新提取并分页。

## 提取方法

```powershell
# 资源 + Manifest（跳过 smali，dex 原样保留，后续用 JADX 按需反编译）
java -jar apktool_2.11.1.jar d -s -f -o decoded settings16.apk

# 资源表与限定符配置（交叉校验 apktool 的解码结果）
aapt2 dump resources settings16.apk > resources.txt
aapt2 dump configurations settings16.apk > configs.txt

# 资源清单与 token 归一化（Python，见 tools/apk-inventory/）
python inventory.py decoded dumps/settings16      # files/dimens/colors/styles/layouts + summary.json
python merge_tokens.py                            # 合并 default/night 两套取值
python emit_docs_data.py                          # 解析 @color 引用并输出 docs/data/*.tsv
```

工具链：Apktool 2.11.1、aapt2 2.20（build-tools 36.0.0）、JADX 0.7.1（经 REA 只读调用）、Python 3.12。
解码产物约 20 万文件体积，放在仓库外的 `apk-analysis/`（已加入 `.gitignore`），只在 `docs/` 保留结论与小型 TSV。

## 关键观察

1. **两应用共享同一套 SESL 设计资源。** `sesl_*` 尺寸在两份 APK 里同名同值（如 `sesl_list_preferred_item_height_small = 56dip`
   在 Settings 与 SystemUI 中完全一致），SystemUI 只是额外带了 `qs_*`、`status_bar_*`、`notification_*` 等场景 token。
   因此 One UI 的基础 token 只需要提取一次，场景 token 按模块增量补充。
2. **Settings 由三层控件叠加而成**：AOSP `SettingsLib`（`settingslib_*` 资源、`com.android.settingslib.widget.*` 类）、
   AOSP Settings 的 `preference_*` 布局，以及 Samsung 自研的 `Sec*` 控件（`com.samsung.android.settings.widget.*`，46 个类）。
   One UI 观感主要来自第三层：`SecPrimarySwitchPreference`、`SecMainSwitchBar`、`SecRadioButtonGearPreference`、
   `SecActionButtonsPreference`、`SecInsetCategoryPreference` 等。
3. **SystemUI 的 QS 面板在 Android 16 已迁移到 Compose**：`com.android.systemui.qs.composefragment.QSFragmentCompose`、
   `…qs.ui.composable.QuickSettingsScene`、`…qs.ui.compose.BorderOnFocus`。Samsung 层仍是 View 体系
   （`SecQSPanel`、`SecTileLayout`、`SecTileChunkLayout`、`qs.bar.BarController` 及其 `BrightnessBar`/`VolumeBar`/`MediaDevicesBar`）。
   这意味着 QS 的布局 XML 只能解释 Samsung 覆盖层，不能当作完整实现参考。
4. **`glance_*` 前缀的 552 个布局与 One UI 视觉无关**：它们是 `androidx.glance`（Compose 写应用小组件）的
   内部布局与 `androidx.glance.oneui` 扩展，属于实现细节，不作为设计依据。
5. **设置页是平铺列表，不是卡片列表**：`preference_background` 解析为 `?android:colorBackground`，
   行内没有卡片容器，分组靠 13sp 分组标题 + 1dp 内缩分割线表达。OneUIX 仍保留分组卡片模型（见 design-tokens.md 的偏离说明）。

## 局限

- 未验证 APK 签名，也不代表设备上的真实行为；所有结论来自静态字节。
- `?attr` 的解析只覆盖能在本应用 `styles.xml` 里追到具体值的链条；解析到 `android:` 平台主题的部分（如
  `?android:listPreferredItemPaddingStart` 在 SESL 主题里的覆盖）已按应用内覆盖值采用，未覆盖的部分标注为未知。
- 未做运行时截图比对；像素结论需真机验证。
- SystemUI 的 Compose 实现无法从字节恢复源码，只有类名与尺寸资源可引用。