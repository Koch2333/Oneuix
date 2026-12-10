# 架构与设计基线

## 参考来源

### 1. 截图、官方布局与 APK 资源

当前视觉覆盖规格见 [screenshot-alignment.md](screenshot-alignment.md)。截图决定实际布局，官方文档决定结构与行为，APK 资源用于辅助，不再作为唯一数值来源。以下历史资源列表不是运行效果的证明。

- 样本：One UI 8 / Android 16 系统应用 `com.android.settings` 16 (36)、`com.android.systemui` 16 (36)
- 提取方式与统计见 [apk-baseline.md](apk-baseline.md)，token 表见 [design-tokens.md](design-tokens.md)，
  组件清单见 [component-catalog.md](component-catalog.md)
- 数值来源是 `sesl_*`（Samsung Experience System Library）、`settingslib_*`（AOSP SettingsLib）与场景 token
  （`qs_*`、`notification_*`、`status_bar_*`）
- 解包工作区 `apk-analysis/` 不入库；`docs/data/*.tsv` 只保留被代码引用的条目

### 2. 上游分层参考

- 上游：https://github.com/miuix-kotlin-multiplatform/miuix
- 调研日期：2026-12-01
- 调研时远端 HEAD：`593e74a4aecad2ab64754a2be5507d7f0426b193`
- 实际阅读范围：仓库 README、根目录 `settings.gradle.kts`。未完成内部组件实现审计；不能把本工程描述为移植版。
- 上游标注 Apache-2.0。当前仅参考分层思想，没有复制上游源码或素材。若后续引入代码，必须核对对应版本许可证并保留所需声明。

miuix 当前按 core、ui、preference、材质效果、导航及各平台示例划分多个模块。Oneuix 第一阶段仅保留与 Android 基础库直接相关的 UI、preference、sample 三层。不照搬跨平台及效果模块，避免空壳架构。

## 依赖方向

```text
sample → oneuix-preference → oneuix → Compose Foundation / Material 3
```

库不依赖 Activity、Context、资源图片或示例模块。平台窗口与系统栏处理放在 sample。版本统一由 `gradle/libs.versions.toml` 管理。

## 视觉规则（括号内为实测资源）

- 布局：左对齐；设置项最小 56dp（`sesl_list_preferred_item_height_small`）、行内边距 12dp/2dp
  （`sesl_list_item_padding_horizontal` / `sesl_list_item_padding_end`）、图标 36dp + 图标槽 56dp、
  文本上下各 14dp（`sesl_preference_item_padding_vertical`）、明显分组间距、圆角表面。
- 分组标题：13sp 半粗（`sesl_list_subheader_text_size`），起点 12dp，上 13dp / 下 5dp，最小高 20dp，
  颜色 `#848487`（浅）/ `#99999E`（深）。浅色对 `#F2F2F2` 约 3.3:1，未达 AA；需要 AA 时用 `onSurfaceVariant`。
- 分割线：1dp（`sesl_list_divider_height`），左右内缩 10dp（`sesl_list_divider_inset`），颜色 `#E4E4E7`/`#3A3A3D`。
- 页面底色：浅色 `#F2F2F2`，暗色 `#000000`（**刻意偏离**实测 `#FCFCFF`/`#17171A`，因为分组卡片需要可见层次）。
- 分组表面：浅色 `#FFFFFF`，暗色 `#17171A`。
- 正文：浅色 `#010102`（`sesl_text1_light`），暗色 `#FAFAFF`（`sesl_text1_dark`）；说明文字 `#636368` / `#B7B7BB`（`sesl_text4_*`）。
- 蓝色：实测强调色 `#387AFF`（`sesl_blue_color_light`），白字对比度约 3.9:1 不达 AA；
  本库沿用 `#0065CB`（白字约 5.6:1），暗色 `#81B9FF`。
- 字体：系统 SansSerif，不捆绑 SamsungOne。正文 17sp / 24sp 行高（实测 17sp，行高为推算），说明与分组标题 13sp / 18sp 行高。
- 形状：分组卡片 28dp（`homepage_preference_corner_radius`），面板/对话框 26dp（`sesl_rounded_corner_radius`），按钮 18dp（`sesl_button_corner_radius`），
  页面开关条 28dp（`settingslib_switch_bar_radius`）；不使用全局阴影或装饰渐变。
- 页面开关条：最小高 72dp（`settingslib_min_switch_bar_height`）、左右 20dp、上下外边距 16dp、标题间距 24dp、
  背景取 `primaryContainer`（`settingslib_state_on/off_color`）。
- 滑杆：轨道 3dp（`sesl_seekbar_track_height`）、滑块 13dp（半径 6.5dp）+2dp 描边、左右 16dp、数值区 36dp。
- 按钮最小高 48dp（触控下限；对话框内实测为 36dp）。

用户提供的首页和连接页均采用圆角分组，并非平铺列表。此前“真实设置页是平铺列表”的结论错误；现按截图实现窄外边距、卡片内边距和分组留白，覆盖旧版数值见 screenshot-alignment.md。

## API 原则

- `OneuixTheme` 同时提供颜色、字体、形状、尺寸及附加语义色（`extras`），桥接 MaterialTheme，使现有 Material 组件能自然嵌入。
- 状态提升，组件不读写业务设置，不私自持久化。
- 保留 Modifier 与内容插槽，允许业务扩展；不在基础阶段设计全能的配置对象。
- 优先复用成熟的滚动、触摸及语义实现，再逐步替换需要差异化的绘制和动效。
- 设置分组接受 ColumnScope；大量设置应按组放入 LazyColumn，不能把数百项塞进单个非惰性分组。

## 尚待验证

- 静态解包不等于视觉验收：3.3:1 的分组标题、56dp 行高、13sp 说明字号都需真机截图比对。
- 大字体、TalkBack、RTL、横屏/平板、深色系统栏、滚动过渡仍需设备验证。
- 解包样本是 API 36，本库 compile/target SDK 35；新平台行为差异未验证。
- 已知未对齐项：开关形态（35dp）、滑杆按下展开、顶栏 64dp/34sp→22sp 折起、对话框与 QS 磁贴。
- 发布前还需 API 稳定性检查和制品签名配置；当前不包含发布配置。