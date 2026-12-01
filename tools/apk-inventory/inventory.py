#!/usr/bin/env python3
"""Inventory apktool-decoded resources into TSV + summary JSON.

Usage: python inventory.py <decoded_dir> <out_dir>
  decoded_dir: apktool d -s 的输出目录（含 res/）
  out_dir:    输出目录，得到 files/dimens/colors/styles/integers/bools/fractions/strings/layouts.tsv + summary.json
"""
import json
import os
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict

decoded = sys.argv[1]
outdir = sys.argv[2]
res = os.path.join(decoded, "res")
os.makedirs(outdir, exist_ok=True)


def cfg_of(dirname: str) -> str:
    if dirname.startswith("values"):
        return dirname[len("values"):].lstrip("-") or "default"
    return dirname


def parse_values(dirname, wanted, sink):
    path = os.path.join(res, dirname)
    if not os.path.isdir(path):
        return
    for fn in sorted(os.listdir(path)):
        if not fn.endswith(".xml") or fn not in wanted:
            continue
        try:
            tree = ET.parse(os.path.join(path, fn))
        except ET.ParseError:
            continue
        config = cfg_of(dirname)
        for el in tree.getroot():
            tag = el.tag
            name = el.get("name")
            if tag == "style":
                sink["style"].append((config, name, el.get("parent") or "", str(len(list(el)))))
            elif tag in ("dimen", "color", "integer", "bool", "fraction"):
                sink[tag].append((config, name, (el.text or "").strip()))
            elif tag == "string":
                sink["string"].append((config, name, (el.text or "").strip()))


sink = defaultdict(list)
files = []
type_counts = Counter()
layout_variants = defaultdict(list)

for entry in sorted(os.listdir(res)):
    p = os.path.join(res, entry)
    if not os.path.isdir(p):
        continue
    rtype = entry.split("-")[0]
    for fn in sorted(os.listdir(p)):
        fp = os.path.join(p, fn)
        if not os.path.isfile(fp):
            continue
        files.append((rtype, cfg_of(entry), fn, str(os.path.getsize(fp))))
        type_counts[rtype] += 1
        if rtype == "layout":
            layout_variants[fn[:-4]].append(cfg_of(entry))

value_files = {"dimens.xml", "colors.xml", "styles.xml", "integers.xml", "bools.xml",
               "strings.xml", "fractions.xml"}
for entry in sorted(os.listdir(res)):
    if entry.startswith("values"):
        wanted = set(value_files)
        # 只取默认与中文/夜间配置的字符串，避免几万条本地化文本
        if entry.startswith("values-") and not entry.startswith(("values-zh", "values-night")):
            wanted.discard("strings.xml")
        parse_values(entry, wanted, sink)

with open(os.path.join(outdir, "files.tsv"), "w", encoding="utf-8", newline="") as f:
    f.write("type\tconfig\tfile\tbytes\n")
    for row in files:
        f.write("\t".join(row) + "\n")

for tag in ("dimen", "color", "integer", "bool", "fraction", "style", "string"):
    rows = sink[tag]
    if not rows:
        continue
    header = "config\tname\tvalue" if tag != "style" else "config\tname\tparent\titem_count"
    with open(os.path.join(outdir, f"{tag}s.tsv"), "w", encoding="utf-8", newline="") as f:
        f.write(header + "\n")
        for row in rows:
            f.write("\t".join(row) + "\n")

with open(os.path.join(outdir, "layouts.tsv"), "w", encoding="utf-8", newline="") as f:
    f.write("layout\tvariants\tconfigs\n")
    for name, cfgs in sorted(layout_variants.items()):
        f.write(f"{name}\t{len(cfgs)}\t{','.join(sorted(cfgs))}\n")

summary = {
    "decoded": decoded,
    "resource_files": len(files),
    "type_counts": dict(sorted(type_counts.items())),
    "value_entries": {k: len(v) for k, v in sink.items()},
    "unique_layouts": len(layout_variants),
    "configs": len({c for _, c, _, _ in files}),
}
with open(os.path.join(outdir, "summary.json"), "w", encoding="utf-8") as f:
    json.dump(summary, f, indent=2, ensure_ascii=False)
print(json.dumps(summary, indent=2, ensure_ascii=False))