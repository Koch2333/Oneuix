# 设计 Token 基线（实测）

数值全部来自 [apk-baseline.md](apk-baseline.md) 描述的解包结果，原始表在
[`data/sesl-dimens.tsv`](data/sesl-dimens.tsv) 与 [`data/sesl-colors.tsv`](data/sesl-colors.tsv)（`value` 列已把 `@color/…`
引用解析成 ARGB）。代码侧的落点集中在 `OneUIXTheme.kt` 的 `ColorScheme`、`OneUIXDimensions`、`OneUIXExtraColors`
与 `Typography`；`oneuix/src/test/.../MetricTest.kt` 逐条锁定下表的尺寸，防止无声漂移。

## 颜色

浅色取自 `values/colors.xml`（`sesl_*_light`），深色取自 `values-night/colors.xml`（`sesl_*_dark`）。

| 语义 | 实测资源 | 浅色 | 深色 | OneUIX 落点 | 是否采用 |
| --- | --- | --- | --- | --- | --- |
| 页面底色 | `sesl_background_color_light/dark` | `#FCFCFF` | `#17171A` | `background` | 保留 `#F2F2F2` / `#000000`（见"刻意偏离"） |
| 圆角面板底色 | `sesl_round_and_bgcolor_light/dark` | `#F1F1F3` | `#010102` | — | 未采用（与卡片模型冲突） |
| 浮层底色 | `sesl_background_floating_light/dark` | `#FAFAFF` | `#252528` | `surface`（深色参考） | 部分采用 |
| 主文字 | `sesl_text1_light/dark` | `#010102` | `#FAFAFF` | `onBackground` / `onSurface` | 采用 |
| 次文字 | `sesl_text4_light/dark` | `#636368` | `#B7B7BB` | `onSurfaceVariant` | 采用 |
| 分割线 | `sesl_list_divider_color_light/dark` | `#E4E4E7` | `#3A3A3D` | `outlineVariant` | 采用 |
| 分组标题 | `sesl_list_subheader_text_color(_dark)` | `#848487` | `#99999E` | `OneUIXExtraColors.sectionHeader` | 采用 |
| 强调蓝 | `sesl_blue_color_light/dark` | `#387AFF` | `#387AFF` | `primary` | 未采用（见"刻意偏离"） |
| 加深强调蓝 | `sesl_blue_dark_color_light` | `#376FDE` | — | — | 未采用 |
| 控件激活色 | `sesl_control_activated_color` | `#376FDE` | — | — | 未采用 |
| 开关轨道·关 | `sesl_switch_track_off_color(_dark)` | `#99999E` | `#636368` | `extras.switchTrackOff` | 采用 |
| 开关滑块描边·关 | `sesl_switch_thumb_off_stroke_color(_dark)` | `#8C8C8C` | `#8F8F8F` | `extras.switchThumbOffStroke` | 采用 |
| 滑杆未激活轨道 | `sesl_seekbar_control_color_default(_dark)` | `#73C9C9CC` | `#66C9C9CC` | `extras.sliderInactiveTrack` | 采用 |
| 圆角按钮底/文字 | `sesl_btn_background_color_*` / `sec_widget_default_round_button_text_color` | `#E4E4E7` / `#010102` | `#2D2D30` / `#FAFAFA` | `extras.tonalButtonBackground/Content` | 采用 |
| 提示卡背景 | `banner_background_attention_*` | `#FFDAD5` / `#F0E3A8` / `#CFEBC0`（高/中/低） | `#3B2D2C` / `#333121` / `#2B3328` | `extras.bannerBackground*` | 采用（normal 用 surface） |
| 提示卡强调 | `banner_accent_attention_*` | `#BB3322` / `#895900` / `#1D7233` | `#F28B82` / `#FDD663` / `#81C995` | `extras.bannerAccent*` | 已提取，卡片内按钮仍走主色 |
| 单选圈 | `sesl_control_normal_color_light` | `#CC99999E` | `#CC8F8F8F`（深色未实测，取近似） | `extras.radioRing` | 采用 |
| 涟漪 | `sesl_ripple_color_light/dark` | `#1A000000` | `#33FFFFFF` | `extras.ripple` | 已提取，涟漪仍走 Material |
| 灰阶 | `sesl_gray_L1…L10` / `D1…D10` | `#FCFCFF #F6F6F8 #F1F1F3 #EEEEF0 #E9E9EC …` | `#010102 #101013 #17171A #2D2D30 #3A3A3D …` | — | 参考 |

### 刻意偏离实测值的两处

1. **页面底色与分组表面**：实测页面 `#FCFCFF`、浮层 `#FAFAFF`，两者亮度差不足 1.5%，无法承载"分组卡片"模型。
   本库保留 `#F2F2F2` + `#FFFFFF`（深色 `#000000` + `#17171A`），并在 `docs/architecture.md` 里同步说明。
   真实设置页用的是**平铺列表**（`preference_background` = `?android:colorBackground`），卡片是本库的取舍。
2. **主色**：实测强调色 `#387AFF`，白字对比度约 3.9:1，不满足 WCAG AA。本库继续用 `#0065CB`（白字约 5.6:1）。
   需要展示 One UI 原始蓝时可自行传入 `colors = lightColors().copy(primary = Color(0xFF387AFF))`。

### 已知不达 AA 的实测色

分组标题 `#848487` 对 `#F2F2F2` 约 **3.3:1**，对实测页面 `#FCFCFF` 约 3.6:1；深色 `#99999E` 对 `#000000` 约 7.4:1。
`PreferenceHeader` 因此提供了 `color` 参数，需要 AA 时传 `OneUIXTheme.colors.onSurfaceVariant`（对 `#F2F2F2` 约 5.3:1）。
`ThemeTest.sectionHeaderKeepsMeasuredTone` 锁定该比值，避免被悄悄改掉又没人知道原因。

## 尺寸

括号内是代码字段与实测资源名。

| 场景 | 实测值 | 资源 | 说明 |
| --- | --- | --- | --- |
| 设置项最小高度 | 56dp | `sesl_list_preferred_item_height_small` | 常规列表项 58.5dp（`…_height`） |
| 行左/右内边距 | 12dp / 2dp | `sesl_list_item_padding_horizontal` / `…_padding_end` | 由 SESL 主题覆盖 `listPreferredItemPaddingStart/End` |
| 文本上下内边距 | 14dp | `sesl_preference_item_padding_vertical` | |
| 图标尺寸 / 图标槽 | 36dp / 56dp | `sesl_preference_item_icon_size` + 布局内 `minWidth` | 槽尾 9dp（`sesl_list_image_end_padding`） |
| 尾部控件内边距 | 6dp / 14dp | `sesl_list_widget_start_padding` / `…_end_padding` | |
| 分组标题 | 13sp、上 13dp、下 5dp、最小高 20dp | `sesl_list_subheader_*` | |
| 分割线 | 1px、左右内缩 10dp | `sesl_list_divider_height` / `…_inset` | 代码用 1dp |
| 分组卡片圆角 | 28dp | `homepage_preference_corner_radius` | 设置页卡片 |
| 面板/对话框圆角 | 26dp | `sesl_rounded_corner_radius` | |
| 按钮 | 圆角 18dp、文字 15sp、最小高 36dp（对话框内） | `sesl_button_corner_radius` / `sesl_button_text_size` / `sesl_dialog_button_min_height` | 页面按钮仍取 48dp 触控下限 |
| 顶栏 | 收起 64dp、展开 179dp、顶部内边距 8dp、标题内缩 28dp | `sesl_action_bar_default_height`、`sesl_action_bar_top_padding`、`sesl_action_bar_content_inset`、`settingslib_toolbar_layout_height` | 已落到 `OneUIXTopAppBar`（34sp→22sp 折起） |
| 大标题 | 34sp，带副标题 30sp，副标题 15sp，内边距 24dp | `sesl_appbar_extended_*` | 折起后应回到 22sp（未实现） |
| 对话框 | 标题 17sp、正文 14sp、按钮 18sp、内边距 24dp | `sesl_dialog_*` | |
| 页面开关条 | 最小高 72dp、圆角 28dp、左右 20dp、上下外边距 16dp、标题间距 24dp | `settingslib_min_switch_bar_height` / `settingslib_switch_bar_radius` / … | 背景 = `primaryContainer`（`settingslib_state_on/off_color`） |
| 滑杆 | 轨道 3dp（按下 13dp）、滑块半径 6.5dp、描边 2dp、涟漪 16dp、左右内边距 16dp、数值区 36dp | `sesl_seekbar_*` / `sesl_preference_seekbar_value_width` | 按下展开未实现 |
| 动作按钮行 | 上 16dp / 下 24dp / 列间 16dp、两列等分 | `sec_widget_two_button_padding_top/bottom`、`sec_two_action_buttons` 的 Space | |
| 圆角按钮 | 最小高 52dp、圆角 26dp、左右 16dp、文字 17sp | `sec_widget_round_button_*`、`body_contained_button_text_size` | Samsung 侧为灰调按钮，不是主色填充 |
| 单选 | 32dp 画布、外圈半径 9dp（描边 1.5dp）、选中内点半径 5dp、选中描边 2dp | `preference_widget_radiobutton.xml`、`sec_widget_list_with_checkbox_size`、`sesl_btn_radio_to_on_000/_026.xml` | |
| 提示卡 | 圆角 28dp、内边距 20/20/20/8dp、上下外边距 8dp、图标 24dp、标题 20sp、正文 14sp | `settingslib_card_background`、`Banner.Preference/Title/Summary.SettingsLib` | |
| 说明段 | 行高 58.5dp、文本上 16dp / 下 8dp、图标槽 56dp + 尾 12dp | `preference_footer.xml`、`sesl_list_preferred_item_height` | |
| 开关 | 轨道 35x20dp、圆角 10dp；滑块 20dp 圆 + 2dp 描边；打开时轨道与描边取 `?colorPrimary` | `sesl_switch_width`、`sesl_switch_track_off.xml`、`sesl_switch_thumb_on.xml` | 已自绘（`OneUIXSwitch`） |
| QS 磁贴 | **真机实测**：宽磁贴 155×67dp 药丸、48dp 圆形图标、列距 9dp（见 device-measurements.md）；`qs_tile_height` 80dp 与真机不符 | 真机截图 | `OneUIXTile` 已按真机重写 |
| 通知行 | 最小高 106dp（`_before_s`）、货架 60dp | `notification_min_height_*` / `sec_notification_shelf_height` | 已入表，未实现 |
| 亮度条 | 高 146dp | `brightness_bar_height` | 已入表，未实现 |

## 字号

| 用途 | 实测 | 资源 | Typography 槽位 |
| --- | --- | --- | --- |
| 列表主文 | 17sp | `sesl_list_primary_text_size` | `bodyLarge`（行高取 24sp） |
| 列表说明 / 分组标题 | 13sp | `sesl_list_secondary_text_size` / `sesl_list_subheader_text_size` | `bodyMedium`（行高取 18sp） |
| 按钮 | 15sp | `sesl_button_text_size` | `labelLarge` |
| 对话框标题 | 17sp | `sesl_dialog_title_text_size` | `titleMedium` |
| 大标题 | 34sp | `sesl_appbar_extended_title_text_size` | `displaySmall` |

行高没有直接资源（SESL 由框架 `TextAppearance` 提供），代码里按 1.4 倍近似：24sp / 18sp。这一项是**推算值**，不是实测。

## 与 0.1.0 原 token 的差异

| 项 | 原值 | 现值 | 依据 |
| --- | --- | --- | --- |
| 主文字 | `#151515` | `#010102` / `#FAFAFF` | `sesl_text1_*` |
| 次文字 | `#626262` | `#636368` / `#B7B7BB` | `sesl_text4_*` |
| 分割线 | `#E3E3E3` | `#E4E4E7` / `#3A3A3D` | `sesl_list_divider_color_*` |
| 列表主文 | 16sp | 17sp | `sesl_list_primary_text_size` |
| 列表说明 | 14sp | 13sp | `sesl_list_secondary_text_size` |
| 设置项最小高 | 64dp | 56dp | `sesl_list_preferred_item_height_small` |
| 行内边距 | 20dp / 14dp | 12dp + 14dp 文本内边距 | `sesl_preference*` 布局 |
| 按钮圆角 | 32dp（胶囊） | 18dp | `sesl_button_corner_radius` |
| 分组标题 | 14sp + 20dp 起点 | 13sp + 12dp 起点 + 实测色 | `sesl_list_subheader_*` |
| 分割线内缩 | 20dp | 10dp | `sesl_list_divider_inset` |
| 开关颜色 | 主题推导 | `sesl_switch_*` 三色 | 实测 |

## 待补齐（已提取但未实现）

1. 开关：One UI 的 35dp 轨道 + 滑块形态（当前 Material3 Switch）。
2. 滑杆按下态：轨道展开到 13dp、涟漪 16dp。
3. 顶栏：64dp / 8dp 顶部内边距、34sp→22sp 折起过渡、标题内缩 28dp。
4. 对话框、泛型 radio/gear/action-buttons 设置项、`SecSubHeaderPreference`、`SecInsetCategoryPreference`。
5. QS 磁贴与通知行（`qs_*`、`notification_*`、`status_bar_*` 已入表）。