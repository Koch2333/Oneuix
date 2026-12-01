# 架构与设计基线

## 参考来源

- 上游：https://github.com/miuix-kotlin-multiplatform/miuix
- 调研日期：2026-12-01
- 调研时远端 HEAD：`593e74a4aecad2ab64754a2be5507d7f0426b193`
- 实际阅读范围：仓库 README、根目录 `settings.gradle.kts`。未完成内部组件实现审计；不能把本工程描述为移植版。
- 上游标注 Apache-2.0。当前仅参考分层思想，没有复制上游源码或素材。若后续引入代码，必须核对对应版本许可证并保留所需声明。

miuix 当前按 core、ui、preference、材质效果、导航及各平台示例划分多个模块。OneUIX 第一阶段仅保留与 Android 基础库直接相关的 UI、preference、sample 三层。不照搬跨平台及效果模块，避免空壳架构。

## 依赖方向

```text
sample → oneuix-preference → oneuix → Compose Foundation / Material 3
```

库不依赖 Activity、Context、资源图片或示例模块。平台窗口与系统栏处理放在 sample。版本统一由 `gradle/libs.versions.toml` 管理。

## 视觉规则

- 布局：左对齐；大标题、明显分组间距、圆角表面，操作尽量位于可触达区域。
- 页面底色：浅色 `#F2F2F2`，暗色 `#000000`。
- 分组表面：浅色 `#FFFFFF`，暗色 `#171717`。
- 正文：浅色 `#151515`，暗色 `#F5F5F5`。
- 蓝色：初始意向为 `#0381FE`；实际浅色主题使用更深的 `#0065CB`，保证白色按钮文字达到 4.5:1；暗色主题使用 `#81B9FF`。
- 字体：系统 SansSerif，不捆绑 SamsungOne。正文 16sp / 24sp 行高，说明 14sp / 20sp 行高。
- 形状：分组 26dp，普通面板 20dp，按钮胶囊；不使用全局阴影或装饰渐变。
- 尺寸：页面边距 24dp，组间距 24dp，设置项最小高度 64dp，按钮最小高度 48dp。

这套设计有意保留 One UI 的设置页语言，而非通用网页卡片或 MIUI 的材质效果。当前没有指定准确的 One UI 版本，因此不能承诺像素级一致。

## API 原则

- `OneUIXTheme` 同时提供颜色、字体、形状及尺寸，桥接 MaterialTheme，使现有 Material 组件能自然嵌入。
- 状态提升，组件不读写业务设置，不私自持久化。
- 保留 Modifier 与内容插槽，允许业务扩展；不在基础阶段设计全能的配置对象。
- 优先复用成熟的滚动、触摸及语义实现，再逐步替换需要差异化的绘制和动效。
- 设置分组接受 ColumnScope；大量设置应按组放入 LazyColumn，不能把数百项塞进单个非惰性分组。

## 尚待验证

编译与 JVM 对比度测试不等于视觉验收。大字体、TalkBack、RTL、横屏/平板、深色系统栏、滚动过渡仍需设备验证。发布前还需 API 稳定性检查和制品签名配置；当前不包含发布配置。
