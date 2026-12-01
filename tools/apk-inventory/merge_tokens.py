#!/usr/bin/env python3
"""把 inventory.py 的 dimens/colors 按资源名合并成 default/night 两列。

Usage: python merge_tokens.py <dumps_root>
  对 dumps_root 下每个含 dimens.tsv 的子目录各生成 dimens-merged.tsv / colors-merged.tsv。
"""
import csv
import os
import sys
from collections import OrderedDict

root = sys.argv[1]

for pkg in sorted(os.listdir(root)):
    d = os.path.join(root, pkg)
    if not os.path.isdir(d) or not os.path.exists(os.path.join(d, "dimens.tsv")):
        continue
    for kind in ("dimens", "colors"):
        rows = list(csv.DictReader(open(os.path.join(d, kind + ".tsv"), encoding="utf-8"), delimiter="\t"))
        merged = OrderedDict()
        for r in rows:
            entry = merged.setdefault(r["name"], {"default": "", "night": "", "other": set()})
            if r["config"] == "default":
                entry["default"] = r["value"]
            elif r["config"] == "night":
                entry["night"] = r["value"]
            else:
                entry["other"].add(r["config"])
        out = os.path.join(d, kind + "-merged.tsv")
        with open(out, "w", encoding="utf-8", newline="") as f:
            f.write("name\tdefault\tnight\tother_configs\n")
            for name, v in merged.items():
                f.write(f"{name}\t{v['default']}\t{v['night']}\t{','.join(sorted(v['other']))}\n")
        print(f"{pkg} {kind}: {len(merged)} unique -> {out}")