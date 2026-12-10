# 取值出处登记（Provenance）

约定：**每个对外可见的数值都必须能追到下面的某一类来源**，不再凭感觉给数。

| 标记 | 含义 |
| --- | --- |
| `[R]` | 从样本 APK 解包资源直接读出（写明资源名） |
| `[D]` | Samsung One UI 官方设计文档 / Android 平台文档明文规定（写明链接与原文） |
| `[X]` | **没有公开参考**，属于本库自定；本文档逐条列出，改动必须同步这里 |

样本与提取方法见 [apk-baseline.md](apk-baseline.md)。所有 `[R]` 值同时被 `MetricTest` 断言锁定。

## 1. 官方文档依据 `[D]`

| 规则 | 原文（链接） | 落到代码 |
| --- | --- | --- |
| 左右页边距至少 24dp | “display information and place interactive components with margins of at least 24 dp on both the left and right sides” — [layout/grid](https://developer.samsung.com/one-ui/layout/grid.html) | `pagePadding = 24.dp` |
| 展开态标题**水平居中** | “the title of the app or page appears right in the center of the expanded app bar” — [comp/app-bar](https://developer.samsung.com/one-ui/comp/app-bar.html) | `OneUIXTopAppBar(titleAlignment = Center)`；二级页回到起点对齐 |
| 展开态顶栏随滚动收起、回滚展开 | “When the user scrolls down, the extended app bar condenses to the standard height … If the user scrolls up, then the app bar expands again” — 同上 | `OneUIXTopAppBarNestedScrollConnection` |
| 顶栏结构：返回 / 标题 / 搜索 / 更多 | 同上，图注 1–4 | `navigationIcon`、`title`、`headerAction`、`actions` |
| 观看区（标题区）居中排版 | “With center-aligned text in the viewing area, the top of the screen has greater visual stability” — [layout/basic](https://developer.samsung.com/one-ui/layout/basic.html) | 同上（居中标题的依据） |
| 行内开关在右侧 | “If a setting can be turned on and off, a toggle switch should be provided on the right side of that row” — [comp/list](https://developer.samsung.com/one-ui/comp/list.html) | `SwitchPreference` 尾部开关 |
| 子标题用于分组 | “Sub headers can be added to help contextualize the settings or menus in a visual chunk” — 同上 | `PreferenceHeader` |
| 触控目标 ≥48dp | Android 无障碍指南 “Touch target size … at least 48dp” — [Android docs](https://developer.android.com/guide/topics/ui/accessibility/apps#touch-target) | `buttonMinHeight`、`BackButton`、提示卡关闭按钮 |

## 2. 解包资源 `[R]`

完整清单见 [data/sesl-dimens.tsv](data/sesl-dimens.tsv) 与 [data/sesl-colors.tsv](data/sesl-colors.tsv)；下面是按组件归组的关键项。

### 顶栏（Settings 首页）

| 取值 | 资源 |
| --- | --- |
| 展开高 179dp | `settingslib_toolbar_layout_height` |
| 收起高 64dp | `m3_comp_top_app_bar_small_container_height`（= `m3_appbar_size_compact` = `?actionBarSize`），与 `sesl_action_bar_default_height` 一致 |
| 顶部内边距 8dp | `sesl_action_bar_top_padding` |
| 标题起点内缩 28dp | `sesl_action_bar_content_inset` / `sesl_toolbar_content_inset` |
| 展开标题 36dp / 收起 20dp | `CollapsingToolbarTitle.Expanded`（36.0dip）/ `.Collapsed`（20.0dip） |
| 展开标题底距 32dp | `expanded_title_margin_bottom` |
| 展开标题左右 24dp | `expanded_title_margin_start` / `_end` |
| 收起标题垂直居中（底距 20dp） | 64dp 栏 − 24dp 行高（`CollapsingToolbarTitle.Collapsed` 20dip × 1.2）÷2 |
| 副标题 15sp | `sesl_appbar_extended_subtitle_text_size` |
| scrim 触发高度 137dp | `settingslib_scrim_visible_height_trigger` |
| 搜索入口图标 24dp | `settingslib_banner_message` 同级 `banner_icon` 24dp；`ic_homepage_search` 同尺寸 |
| 搜索入口右边距 24dp | `avatar_margin_end` |
| 搜索入口底距 16dp | `search_bar_margin` |

### 设置项 / 分组 / 分割线

| 取值 | 资源 |
| --- | --- |
| 行最小高 56dp | `sesl_list_preferred_item_height_small` |
| 行左右内边距 12dp / 2dp | `sesl_list_item_padding_horizontal` / `sesl_list_item_padding_end` |
| 文本上下 14dp | `sesl_preference_item_padding_vertical` |
| 图标 36dp、槽 56dp、槽尾 9dp | `sesl_preference_item_icon_size`、`sesl_preference.xml` 的 `icon_frame minWidth`、`sesl_list_image_end_padding` |
| 尾部控件 6dp / 14dp | `sesl_list_widget_start_padding` / `sesl_list_widget_end_padding` |
| 分组标题 13sp、上 13dp、下 5dp、高 20dp、色 `#848487` | `sesl_list_subheader_*`、`sesl_list_subheader_text_color` |
| 分割线 1dp、内缩 10dp、色 `#E4E4E7`/`#3A3A3D` | `sesl_list_divider_height`、`sesl_list_divider_inset`、`sesl_list_divider_color_light/dark` |
| 行内竖分隔 1dp × 22dp、左右 9dp | `sec_widget_preference_vertical_divider_width`（= `sesl_list_divider_height`）、`sec_widget_preference_vertical_divider_height`、`sec_widget_preference_vertical_divider_padding_start_end` |
| 分组卡片圆角 28dp | `homepage_preference_corner_radius` |
| 面板圆角 26dp | `sesl_rounded_corner_radius` |
| 主文/说明 17sp / 13sp | `sesl_list_primary_text_size` / `sesl_list_secondary_text_size` |

### 控件

| 取值 | 资源 |
| --- | --- |
| 开关 35×20dp、圆角 10dp、滑块 20dp + 2dp 描边 | `sesl_switch_width`、`sesl_switch_track_off.xml`、`sesl_switch_thumb_on.xml` |
| 开关打开态色 | `sesl_switch_track_on_color_light`（= `?colorPrimary`）、`sesl_switch_thumb_on_stroke_color_light`（= `?colorPrimary`） |
| 单选 32dp 画布、圈半径 9dp/描边 1.5dp、内点 5dp | `sesl_btn_radio_to_on_000/_026.xml`（2.25×4 缩放）、`sec_widget_list_with_checkbox_size` |
| 滑杆轨道 3dp、滑块 13dp、描边 2dp、左右 16dp、数值区 36dp、行高 48dp | `sesl_seekbar_*`、`presel_preference_seekbar_value_width`、`preference_widget_seekbar_settings.xml`（SeekBar 48dip） |
| 页面开关条 72dp / 圆角 28dp / 左右 20dp / 上下 16dp / 标题距 24dp | `settingslib_min_switch_bar_height`、`settingslib_switch_bar_radius`、`settingslib_switchbar_padding_left/right`、`settingslib_switchbar_margin`、`settingslib_switch_title_margin` |
| 圆角按钮 52dp 高 / 26dp 圆角 / 左右 16dp / 文字 17sp | `sec_widget_round_button_*`、`body_contained_button_text_size` |
| 动作按钮行 上 16dp / 下 24dp / 列间 16dp | `sec_widget_two_button_padding_top/bottom`、`sec_two_action_buttons.xml` 的 `Space 16dip` |
| 提示卡 圆角 28dp / 内边距 20/20/20/8dp / 图标 24dp / 标题 20sp / 正文 14sp | `settingslib_card_background`、`Banner.Preference.SettingsLib`、`Banner.Title/Summary.SettingsLib` |
| 说明段 行高 58.5dp / 文本上 16dp 下 8dp | `preference_footer.xml`、`sesl_list_preferred_item_height` |
| 进度：环四点、轨道半径 35/96、点半径 9/96、收拢到 15/96、983ms 一转 | `sesl_vector_drawable_progress.xml`、`sesl_progress_indeterminate_circle_anim1/3/5.xml` |
| 条形进度 4dp / 触控高 21dp | `sesl_progress_bar_height`、`sesl_progress_bar_min_height` |

### 颜色

主色与页面底色是**唯一两处主动偏离**，理由见 design-tokens.md；其余取 `sesl_text*`、`sesl_list_*`、`sesl_switch_*`、`sesl_seekbar_*`、`banner_*`、`sesl_progress_control_*` 等实测值。

## 3. 无公开参考、本库自定 `[X]`

这些值没有任何资源或文档依据，列在这里就是为了不让它们继续冒充“实测”：

| 取值 | 现状 | 处理 |
| --- | --- | --- |
| 行高 24sp / 18sp / 20sp、21sp | 按 1.4 倍字号推算 | 待以真机字形测量替换；目前只在 `Typography` 内 |
| 分组间距 `groupSpacing = 24dp` | 沿用页边距 | 只有横向 24dp 有文档依据，纵向间距未找到规范 |
| `buttonMinHeight = 48dp` 之外的按钮内容内边距（16dp） | 取 `roundButtonPaddingHorizontal` | 已改为引用实测值 |
| `OneUIXTopAppBar` 的 `titleStart - 8.dp`、`8.dp` 行首内边距 | 与 28dp 内缩配套的算术 | 由 28dp（[R]）+ 行首 8dp（[D]：触控目标留白）推出 |
| 提示卡按钮行右对齐、`FooterPreference` 图标尾 12dp | 布局观察 + 推断 | `preference_footer.xml` 中 `icon_frame paddingEnd` 明确是 12dp → 归入 [R] |

## 4. 执行规则

1. 新增数值先在本文件登记来源，再进代码。
2. `[R]` 项进 `MetricTest`；改动必须同时改资源引用与本文件。
3. 需要 `[X]` 时，优先寻找可替代的 `[R]`/`[D]` 值；确实没有才保留，并在此表登记。
## 5. Samsung 官方文档依据（2026-12 补充）

| 取值 / 行为 | 出处 | 说明 |
| --- | --- | --- |
| 左右至少 24dp 边距（避开曲面屏边缘） | developer.samsung.com/one-ui/layout/grid.html | 文档中唯一的 dp 数值 → `minSafeSideMargin` |
| 横屏避开摄像头挖孔 | 同上（Cutout area） | `OneUIXScaffold` 内容区叠加 `displayCutout` 水平 inset |
| 顶部浏览区 / 下部交互区的分区思路 | developer.samsung.com/one-ui/layout/basic.html | 文字无数值；顶栏高度仍以截图校准的 39% 为准（[D]） |
| 焦点块三类、多卡片六型、列表分组四型 | 同上 | 仅有类型描述，数值在图片中，**未取得** |

`TipLinkPreference` 的 14sp 与强调色来自 `TextAppearance.Footer.Title.SettingsLib`（[R]），48dp 触控高度为 [D]。

## 6. 待 One UI 8.0 真机复核的 [D] 项

| 组件 | 待测内容 |
| --- | --- |
| `SegmentedButtonPreference` | 分段间距、选中/未选中配色、是否为整体胶囊而非独立按钮 |
| `SubHeaderPreference` | 上下内边距（现为 12/4dp）、字号与颜色 |
| `OneUIXBottomBar` | 外边距、按钮高度、是否带渐变遮罩 |
| 三列 `ActionButtonsPreference` | 三列时的列间距与文字换行 |
| `OneUIXDialog` | 竖屏手机是否贴底显示（SESL 在代码里设 gravity，资源里查不到） |
| 列表行回弹 | 行按下是否真的缩到 0.98（资源有 sesl_recoil_list_selector 与 RecyclerView 的 mIsViewHolderRecoilEffectEnabled，但未在真机确认设置行启用） |
| `OneUIXTabRow` | 胶囊滑动曲线与时长（现沿用 350ms recoil 曲线） |
| `OneUIXCheckbox` | 26 帧过渡的中间形态（现为外圈淡出 → 实心圆放大 → 勾号画出的近似） |
| `OneUIXTooltipBox` | 文字字号（现 14sp）与停留时长（现 1.5s） |

## 7. 动效与弹出层的解包依据（2026-12-10 补充）

以下数值都直接来自 Settings 16 解包的 `res/anim`、`res/animator`、`res/interpolator`、`values/integers.xml`、
`values/dimens.xml` 与 `values/colors.xml`，由 [D] 改为 [R]，集中在 `OneUIXMotion`：

| 项目 | 资源 | 取值 |
| --- | --- | --- |
| 按压高亮 | `SeslRecoilDrawable` + `sesl_ripple_color_light/dark` | #1A000000 / #33FFFFFF，平涂无涟漪 |
| 按压时长 | `sesl_recoil_pressed` / `_released`、`sesl_recoil_effect_*_duration` | 按下 100ms 线性；松开 350ms cubic(0.22,0.25,0,1) |
| 回弹缩放 | `sesl_recoil_list_selector` / `_card_` / `_button_` / `_dialog_button_selector` | 列表与卡片 0.98；按钮与对话框按钮 0.96 |
| 开关光晕 | `sesl_switch_recoil_background_*` | 半径 13.5dp，颜色同按压高亮 |
| 页面切换 | `sesl_fragment_open_*` / `_close_*` | 进入 450ms cubic(0.22,0.5,0,1)，旧页 -33.3% + 150ms 淡出；返回 400ms cubic(0.22,0.25,0,1) |
| 对话框 | `sesl_dialog_enter/exit`、`sesl_dialog_*` 尺寸 | 自下 100px 上移 300ms sine_out_80 + 淡入 150ms；退出淡出 100ms；圆角 26dp、内缩 10/16dp、宽 ≤380dp、按钮 18sp text1 |
| 弹出菜单 | `sesl_menu_popup_enter/exit`、`sesl_popup_menu_*` | 0.8→1 350ms + 淡入 200ms；收起 200ms sine_in_out_33；圆角 26dp、项高 44dp、文字 16sp、最小宽 168dp |
| 提示气泡 | `sesl_tooltip_enter/exit`、`sesl_config_tooltipAnimTime`、`sesl_tooltip_*` | 淡入淡出 150ms；内边距 16/6.5dp；触摸时上移 16dp |
| 勾选框 | `sesl_btn_check_to_on_000/026` | 未选 9dp 圈 1.5dp 描边；已选 10dp 主色实心圆 + 镂空勾号 |
| 子标签 | `sesl_tablayout_subtab_indicator_*`、`sesl_tab_text_size` | 胶囊高 40dp、圆角 20dp、gray_L6/D4；文字 15sp |
| 底部导航 | `sesl_bottom_navigation_*` | 文字模式 56dp/18sp；图标模式 60dp、图标 24dp、文字 12sp；背景 gray_L3/D1 |
| 徽标 | `sesl_badge_*`、`sesl_tab_badge_*` | #E65B17；圆点 6dp；数字高 17dp、11sp |
| 输入框 | `sesl_textfield_*_alpha.9.png`（xxhdpi 逐像素读取）、`sesl_edit_text_*` | 下划线 未聚焦 1dp / 聚焦 2dp；文字 17sp |
| 搜索框 | `sesl_textfield_search_*`、`sesl_search_plate_*` | 高 44dp、圆角 22dp、#0D000000 / #2BFAFAFF |
| 提示条 | `Widget.Design.Snackbar`、`sem_snackbar_frame_mtrl`、`sesl_design_snackbar_*` | #E647474A、圆角 22dp；文字 16sp 白；操作 18sp #598FFF；距底 55dp；fade 模式 |
| 底部面板 | `design_bottom_sheet_slide_in/out`、`bottom_sheet_slide_duration` | 自下 20% 位移 + 淡入，150ms fast_out_linear_in |
| 滚轮 | `sesl_number_picker_*`、`sesl_time_picker_spinner_text_size` | 宽 90dp、行高 56dp、文字 28sp、选中行 #0D000000 |
| 下拉刷新 | `sesl_swipe_refresh_background_*` | 圆形底板 #FAFAFF / #252528（直径与下移距离为 [D]） |
