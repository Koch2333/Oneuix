# 组件目录（One UI 8 实测 vs Oneuix 现状）

三类组件分开记：**A 已实现**、**B 设置页待实现**、**C SystemUI（本轮只取 token）**。
来源是解包后的类清单（JADX 只读查询）与布局/尺寸资源；类名是静态观察，不代表运行时一定被加载。

统计口径：`com.samsung.android.settings.widget.*` 命中 **46** 个顶层类；
`com.android.settingslib.widget.*` 命中 **62** 条（含 `R$styleable`、`FeatureFlags`、`$$ExternalSyntheticLambda` 等非 UI 条目）。

## A. 已实现的组件

| 组件 | 模块 | 实测依据 | 状态 |
| --- | --- | --- | --- |
| `OneuixTheme` / `oneuixLightColorScheme` / `oneuixDarkColorScheme` / `OneuixDimensions` / `OneuixExtraColors` / `Typography` | `oneuix` | `sesl_*` 颜色与尺寸、`sesl_list_primary_text_size` | 本轮对齐实测 |
| `OneuixButton` | `oneuix` | `sesl_button_corner_radius`(18dp)、`sesl_button_text_size`(15sp) | 圆角已改；按压态未做 |
| `OneuixCard` | `oneuix` | `homepage_preference_corner_radius`(28dp)、`sesl_rounded_corner_radius`(26dp) | 分组 28dp、面板 26dp |
| `OneuixSwitch` | `oneuix` | `sesl_switch_track_off.xml`(35x20dp)、`sesl_switch_thumb_on.xml`(20dp + 2dp 描边)、`sesl_switch_*` 颜色 | **已自绘**：35dp 轨道、`?colorPrimary` 打开态 |
| `OneuixScaffold` + `OneuixTopAppBar` | `oneuix` | `sesl_action_bar_default_height`(64dp)、`settingslib_toolbar_layout_height`(179dp)、`sesl_action_bar_top_padding`(8dp)、`sesl_action_bar_content_inset`(28dp) | **已实现**自绘折叠顶栏（34sp→22sp、副标题 15sp） |
| `PreferenceGroup` | `oneuix-preference` | 26dp 圆角容器 + 平铺列表（取舍） | 保留卡片模型 |
| `PreferenceHeader` | `oneuix-preference` | `sesl_list_subheader_*`（13sp / 13-5dp / 20dp / `#848487`） | **新增** |
| `Preference` | `oneuix-preference` | `sesl_preference.xml`（56dp 行、12/2dp、图标槽 56dp） | 几何本轮对齐 |
| `SwitchPreference` | `oneuix-preference` | `sesl_preference_switch.xml` | 几何本轮对齐 |
| `SliderPreference` | `oneuix-preference` | `preference_widget_seekbar_settings.xml` + `sesl_seekbar_*` + `sesl_preference_seekbar_value_width` | **新增**（按下 13dp 展开未实现） |
| `SwitchBarPreference` | `oneuix-preference` | `settingslib_main_switch_bar.xml` + `settingslib_switch*` | **新增** |
| `PreferenceDivider` | `oneuix-preference` | `sesl_list_divider_height`(1px) / `sesl_list_divider_inset`(10dp) | 内缩本轮对齐 |
| `BannerPreference` | `oneuix-preference` | `settingslib_banner_message.xml` + `settingslib_card_background`(28dp) + `Banner.*.SettingsLib` | **新增** |
| `FooterPreference` | `oneuix-preference` | `preference_footer.xml` + `sesl_list_preferred_item_height`(58.5dp) | **新增** |
| `RadioPreference` | `oneuix-preference` | `preference_widget_radiobutton.xml`(32dp) + `sesl_btn_radio_to_on_*` | **新增** |
| `ActionButtonsPreference` | `oneuix-preference` | `sec_two_action_buttons.xml` + `sec_widget_round_button_*` | **新增** |
| `OneuixRadioButton` | `oneuix` | `sesl_btn_radio_to_on_000/_026.xml`（18dp 圈 + 10dp 内点） | **新增** |

## B. 设置页待实现（按族归类）

优先级：P0 = 设置页高频且结构简单；P1 = 需要状态/交互；P2 = 展示型或装饰型。

| 族 | Samsung 类（`com.samsung.android.settings.widget`） | SettingsLib / AOSP 类 | 布局来源 | 优先级 |
| --- | --- | --- | --- | --- |
| 主开关条 | `SecMainSwitchBar` | `MainSwitchBar`、`MainSwitchPreference`、`ActionBarShadowController` | `settingslib_main_switch_bar`、`settingslib_expressive_main_switch_*` | P0（已完成基础版） |
| 开关行 | `SecPrimarySwitchPreference`、`SecRestrictedSwitchPreference(+Screen)`、`SecDisabledAppearanceSwitchPreference(+Screen)` | `RestrictedSwitchPreference`（AOSP）、`AppSwitchPreference` | `sesl_preference_switch`、`preference_widget_primary_switch`、`settingslib_expressive_preference_switch` | P1 |
| 普通/受限行 | `SecRestrictedPreference`、`SecDisabledAppearancePreference`、`SecUnclickablePreference`、`SecGearPreference` | `TwoTargetPreference`、`AppPreference`、`LayoutPreference` | `preference_two_target`、`preference_widget_gear` | P1 |
| 单选组 | `SecRadioButtonPreference`、`SecRadioButtonGearPreference(+Controller/ControllersHandler)`、`SecHorizontalRadioPreference`、`SecHorizontalRadioViewContainer`、`RadioItemDataInfo` | `SelectorWithWidgetPreference`、`SettingsSpinnerPreference`、`SegmentedButtonPreference` | `preference_widget_radiobutton`、`preference_horizontal_radio*`、`settingslib_preference_segmentedbutton` | P1（基础单选项**已实现**，gear 走 `onDetailClick` 插槽；横向单选/分段按钮待做） |
| 动作按钮 | `SecActionButtonsPreference`、`SecButtonPreference`、`SecRoundButtonView`、`SecBottomBarButton` | `ActionButtonsPreference`、`ButtonPreference`、`SectionButtonPreference`、`NumberButtonPreference` | `settingslib_action_buttons`、`settingslib_expressive_button_*` | P1（双按钮行**已实现**；三列、图标按钮、底部条待做） |
| 说明与提示 | `SecSubHeaderPreference`、`SecTipLinkView`、`SecRelativeLinkView`、`SecClickableTextPreference`、`SecCopyableDescriptionPreference`、`SecClickableDescriptionPreference`、`SecTextSummaryPreference`、`SecMaxLinesDescriptionPreference`、`SecHelpAnimationLayoutPreference` | `FooterPreference`、`BannerMessagePreference(+Group)`、`IllustrationPreference`、`IntroPreference`、`TopIntroPreference`、`BulletPreference`、`CardPreference`、`StatusBannerPreference`、`ExpandablePreference`、`ZeroStatePreference`、`LinkableTextView`、`LinkTextView`、`LearnMoreSpan`、`CollapsableTextView` | `preference_footer`、`settingslib_banner_message*`、`settingslib_expressive_*` | P0（Footer/Banner **已实现**） |
| 数据展示 | `SecProgressPreference`、`SecurityDashboardStatusPreference` | `UsageProgressBarPreference`、`BarChartPreference`、`BarView` | `preference_usage_progress_bar`、`settingslib_*barchart*` | P2 |
| 装饰/结构 | `SecDividerPreference`、`SecDividerItemDecorator`、`SecCustomDividerItemDecorator`、`SecFillBottomItemDecorator`、`SecInsetCategoryPreference`、`SecNoItemView`、`SecFlexibleSpacingLayout`、`SecWrapContentHeightViewPager`、`SecRecyclerViewPreference`、`SecIconResizer`、`HomepagePreferenceHelper`、`PlayPauseLottieAnimationView`、`SecAIKeyDropDownPreference` | `GroupSectionDividerMixin`、`SettingsPreferenceGroupAdapter`、`SettingsThemeHelper` | `preference_*divider*`、`settingslib_preference_category_no_title` | P2 |

布局族实测数量（Settings）：`sec_*` 735、`preference_*` 87、`sesl_*` 107、`settingslib_*` 51、`sud_*` 136。
`glance_*` 552 个属于 `androidx.glance` 小组件实现，不计入设计语言。

## C. SystemUI 组件（不在当前库范围）

Android 16 的 QS 面板主体已迁移到 Compose；Samsung 覆盖层仍是 View。证据：类清单里的
`com.android.systemui.qs.composefragment.QSFragmentCompose`、`…qs.ui.composable.QuickSettingsScene`、
`…qs.compose.BorderOnFocusNode`，与 `SecQSPanel`、`SecTileLayout`、`SecTileChunkLayout`、`SecQSSwitch`、
`SecQSDetail`、`qs.bar.BarController`。

| 族 | 代表类 | 实测量 | 说明 |
| --- | --- | --- | --- |
| QS 容器/分页 | `QSPanel`、`SecQSPanel`、`PagedTileLayout`、`TileLayout`、`SecTileLayout`、`SecTileChunkLayout`、`QSContainerImpl`/`SecQSContainerImpl`、`QSFooterView`、`PageIndicator`/`SecPageIndicator` | `qs_tile_height` 80dp、`qs_tile_margin_horizontal` 8dp、`qs_tile_padding` 12dp、`qs_tile_text_size` 14sp、`qs_tile_touch_size` 50dp、`sec_qs_tile_height_no_label` 42dp | 磁贴几何可直接作为 Compose 磁贴组件的基线 |
| Bar 家族 | `qs.bar.BarController`、`BrightnessBar`、`VolumeBar`、`VolumeToggleSeekBar`、`MediaDevicesBar`、`LargeTileBar`/`TopLargeTileBar`/`BottomLargeTileBar`、`QSMediaPlayerBar`、`SecurityFooterBar`、`DataUsageBar`、`MultiSIMPreferredSlotBar`、`VideoCallMicModeBar` | `brightness_bar_height` 146dp、`qs_tile_page_layout_height` 141dp | One UI 8 的"可变高度磁贴条"结构，最复杂的一族 |
| 磁贴实现 | `WifiTile`、`MobileDataTile`、`FlashlightTile`、`ScreenRecordTile`、`Bluetooth*Tile`、`ModesTile`、`NotesTile`、`QRCodeScannerTile`、`QuickAccessWalletTile`、`ReduceBrightColorsTile`、`MicrophoneToggleTile`、`SensorPrivacyToggleTile`、`OneHandedModeTile`、`UiModeNightTile`、`MediaOutputTile`、`LocationTile`、`FgsManagerController*` | `qs_tile_*` | 每个磁贴都是"状态模型 + mapper"，可作为 Compose 磁贴的 API 参考 |
| 自定义界面 | `QSCustomizer(+Controller)`、`CustomizerTileLayout`、`view.QSCMainView`、`QSLayoutEditViewController`、`SecQSCustomizer*` | `qs_edit` 族 55 条尺寸 | 拖拽排序与分页 |
| 通知与状态栏 | `notification` 相关布局 30 个、`subscreen_*` 84 个、`keyguard_*` 89 个、`lb_*` 60 个 | `notification_min_height_before_s` 106dp、`sec_notification_shelf_height` 60dp、`keyguard_indication_text_min_height` 48dp | 本轮只入 token 表，不做组件 |

## D. 下一批实现建议（按收益排序）

已完成：`BannerPreference`、`FooterPreference`、`RadioPreference` + `OneuixRadioButton`、`ActionButtonsPreference`、
`OneuixTopAppBar`（顶栏几何）、35dp 自绘 `OneuixSwitch`。

剩余（`SubHeaderPreference`、`SegmentedButtonPreference`、三列 `ActionButtonsPreference`、`OneuixBottomBar` 已有 [D] 取值的初版，待真机复核，见下）：

1. ~~大标题展开区的搜索入口~~ 已由 `OneuixScaffold(headerAction=)` 提供；`SliderPreference(thick = true)` 与 `ThemeSelectPreference` 已按真机实测落地。
2. ~~`SecTipLinkView`~~ 已实现为 `TipLinkPreference`；~~`SecSubHeaderPreference`~~ 已实现为 `SubHeaderPreference`。
3. ~~开关的拖动交互~~ 已实现（拖动跟手、松手按 0.5 吸附）；按下光晕已有 [D] 初版（约 27dp，前景色 10%）。
4. ~~三列动作按钮与 `SecBottomBarButton`~~ 已实现（`ActionButtonsPreference(buttons)`、`OneuixBottomBar`）；图标按钮仍待做。
5. ~~分段按钮~~ 已实现为 `SegmentedButtonPreference`；横向单选（`SecHorizontalRadioPreference`）仍待做。
7. ~~对话框~~ 已按 `sesl_dialog_*` 与 `sesl_dialog_enter/exit` 实现（`OneuixDialog`，支持 1–3 个按钮与红色破坏性按钮）。
8. 按压态统一为 SeslRecoil：平的高亮 + 回弹缩放，见 `Press.kt` 与 `OneuixMotion`。
9. 对齐 miuix 已有组件：`OneuixCheckbox` + `CheckboxPreference`、`OneuixBadge`、`OneuixTabRow`、`OneuixBottomNavigation`、`OneuixPopupMenu` + `DropdownPreference`、`OneuixTextField`、`OneuixSearchField`、`OneuixTooltipBox`、`OneuixTransitions`（页面切换）。
10. 第二批对齐 miuix：`OneuixSnackbarHost`（sem_snackbar_frame_mtrl）、`OneuixBottomSheet`（design_bottom_sheet_slide_*）、`OneuixNumberPicker`（sesl_number_picker_*）、`OneuixPullToRefresh`（sesl_swipe_refresh_background_*）。
11. miuix 有、本库刻意不做：FAB 与 NavigationRail（One UI 不用）、Glass 系列（毛玻璃是 HyperOS 风格）、BreadcrumbBar（One UI 用 SubHeader 代替）。ColorPicker 后来按 SESL 颜色选择器补上了；完整对照见文末「与 miuix 组件的逐项对照」。
6. ~~QS 磁贴~~ 已决定不做（SystemUI 才用得到，见 device-measurements.md 的说明）。
## 与 miuix 组件的逐项对照

依据 miuix 仓库 `main` 分支的 basic / extra / preference 组件文件（2026-12 拉取），共 50 余项。
「—」表示有意不做，并说明原因。

| miuix | Oneuix | 说明 |
| --- | --- | --- |
| Scaffold | `OneuixScaffold` | |
| TopAppBar / SmallTopAppBar | `OneuixTopAppBar` | 居中大标题，下拉展开 / 上滑收起；`collapsedByDefault` 对应小标题栏 |
| NavigationBar | `OneuixBottomNavigation`、`OneuixFloatingNavigationBar` | 后者为悬浮胶囊导航栏（半透明，或用 `OneuixBackdrop` 磨砂） |
| FloatingToolbar | `OneuixBottomBar` | One UI 用底部操作栏代替浮动工具栏 |
| NavigationRail | — | 用户明确不要；One UI 手机上无此形态 |
| FloatingActionButton | — | 用户明确不要；One UI 系统应用基本不用 FAB |
| TabRow | `OneuixTabRow` | |
| Button | `OneuixButton` | |
| IconButton | `OneuixIconButton` | |
| Card | `OneuixCard`、`PreferenceGroup` | |
| Surface | — | 由主题颜色 + `Modifier.background` 承担，不单独封装 |
| Text / Icon | — | 直接用 Compose / Material 3 的 `Text`、`Icon` |
| Divider | `PreferenceDivider` | One UI 只有列表内缩分割线这一种 |
| SmallTitle | `PreferenceHeader`、`SubHeaderPreference` | 分组标题 / 分组内小标题 |
| Badge | `OneuixBadge` | |
| Tooltip | `OneuixTooltipBox` | |
| Switch | `OneuixSwitch` | 可拖动 |
| Checkbox | `OneuixCheckbox` | |
| RadioButton | `OneuixRadioButton` | |
| Slider | `OneuixSlider` | |
| ProgressIndicator | `OneuixCircularProgressIndicator`、`OneuixLinearProgressIndicator` | |
| PullToRefresh | `OneuixPullToRefresh` | |
| ScrollBar | `Modifier.oneuixScrollbar` | |
| NumberPicker | `OneuixNumberPicker` | |
| ColorPicker | `OneuixColorPicker`、`OneuixColorPickerDialog` | |
| ColorPalette | `OneuixColorPicker` 的「色板」页 | One UI 的色板是颜色选择器的一页，不单独成组件 |
| TextField | `OneuixTextField` | |
| SearchBar | `OneuixSearchBar`、`OneuixSearchField` | 工具栏搜索模式 / 页面内搜索框 |
| SearchClearButton | `OneuixSearchField` 内置清除键 | |
| ListPopup | `OneuixPopupMenu` | |
| Dropdown | `OneuixPopupMenu` + `DropdownPreference` | |
| Snackbar | `OneuixSnackbarHost` | |
| (Super)Dialog | `OneuixDialog` | |
| (Super)BottomSheet | `OneuixBottomSheet` | |
| BasicComponent | `Preference` | |
| ArrowPreference | `Preference(onClick = …)` | One UI 设置行不画箭头，可点击行即是 |
| SwitchPreference | `SwitchPreference`、`SwitchBarPreference` | 含「带二级页的开关」 |
| CheckboxPreference | `CheckboxPreference` | |
| RadioButtonPreference | `RadioPreference` | |
| SliderPreference | `SliderPreference` | |
| OverlayDropdownPreference | `DropdownPreference` | 弹出菜单形式 |
| OverlaySpinnerPreference | `SpinnerPreference` | 选项带图标与说明 |
| WindowDropdownPreference / WindowSpinnerPreference | `ListPreference` | One UI 的“窗口式”选择即对话框单选 |
| BreadcrumbBar | — | 解包的 One UI 资源中没有对应控件 |
| CaptionButton（Close / Maximize / Minimize） | — | 桌面窗口标题栏按钮，手机上没有 |
| —（miuix 无） | `OneuixAboutPage`、`OneuixAboutLink` | One UI 应用的"关于"页：版本、更新状态、底部链接按钮 |
| —（miuix 无） | `OpenSourceLicensesPage` | 开源许可列表 + 许可文本对话框 |
