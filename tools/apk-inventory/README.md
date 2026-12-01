# APK 提取脚本

`docs/apk-baseline.md` 里描述的提取流程的可复现版本。脚本只读 apktool 的解码目录，不会执行 APK 内容。

## 前置

```powershell
# Apktool 2.11.x + JDK 11/17/21；aapt2 只在交叉校验时用到
java -jar apktool_2.11.1.jar d -s -f -o apk-analysis/settings16/decoded 设置_16.apk
java -jar apktool_2.11.1.jar d -s -f -o apk-analysis/systemui16/decoded 系统UI_16.apk
```

`-s` 表示不反编译 dex（保留 `classes*.dex` 原文件）：组件与视觉结论只依赖资源与 Manifest，
代码问题按需用 JADX 查，避免生成几万个 smali 文件。

## 流程

```powershell
python tools/apk-inventory/inventory.py    apk-analysis/settings16/decoded apk-analysis/dumps/settings16
python tools/apk-inventory/inventory.py    apk-analysis/systemui16/decoded apk-analysis/dumps/systemui16
python tools/apk-inventory/merge_tokens.py apk-analysis/dumps
python tools/apk-inventory/emit_docs_data.py apk-analysis/dumps docs/data
```

| 步骤 | 产出 | 用途 |
| --- | --- | --- |
| `inventory.py` | `files/dimens/colors/styles/integers/bools/fractions/strings/layouts.tsv`、`summary.json` | 资源总量、限定符分布、按名查询 token |
| `merge_tokens.py` | `dimens-merged.tsv`、`colors-merged.tsv` | `default` 与 `night` 两列并排，便于判断浅/深色 |
| `emit_docs_data.py` | `docs/data/sesl-dimens.tsv`、`docs/data/sesl-colors.tsv` | 只导出代码真正引用的条目，并把 `@color/…` 解析成 ARGB |

## 约定

- 脚本里的资源清单（`DIMENS` / `COLORS`）就是 OneUIX 代码采用的 token；新增 token 时同步修改
  `docs/design-tokens.md` 与 `oneuix/src/test/.../MetricTest.kt`。
- 输出目录（`apk-analysis/`）已在 `.gitignore` 中；只有 `docs/data/*.tsv` 入库。
- `emit_docs_data.py` 遇到查不到的资源名会写 `missing`，不会静默跳过。