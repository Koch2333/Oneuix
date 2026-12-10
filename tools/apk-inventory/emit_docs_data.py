#!/usr/bin/env python3
"""导出被代码引用的 token 到 docs/data/*.tsv，并把 @color 引用解析成 ARGB。

Usage: python emit_docs_data.py <dumps_root> <docs_data_dir>

注意：下面的资源清单就是 Oneuix 代码实际采用的 token，新增 token 时同步改这里和 docs/design-tokens.md。
"""
import csv
import os
import re
import sys
from collections import defaultdict

ROOT = sys.argv[1] if len(sys.argv) > 1 else r"apk-analysis\dumps"
OUT = sys.argv[2] if len(sys.argv) > 2 else r"docs\data"
os.makedirs(OUT, exist_ok=True)


def load(pkg, kind):
    path = os.path.join(ROOT, pkg, f"{kind}.tsv")
    table = defaultdict(dict)
    with open(path, encoding="utf-8") as f:
        for row in csv.DictReader(f, delimiter="\t"):
            table[row["name"]][row["config"]] = row["value"]
    return table


dimens, colors = {}, {}
for pkg in ("settings16", "systemui16"):
    if not os.path.isdir(os.path.join(ROOT, pkg)):
        continue
    for name, configs in load(pkg, "dimens").items():
        dimens.setdefault(name, {"configs": {}, "pkg": pkg})["configs"].update(configs)
    for name, configs in load(pkg, "colors").items():
        colors.setdefault(name, {}).update(configs)


def pick(configs):
    if configs.get("default"):
        return configs["default"], "default"
    for cfg, val in sorted(configs.items()):
        if val:
            return val, cfg
    return "", "?"


def resolve(value, depth=0):
    if depth > 6:
        return value
    m = re.match(r"^@(?:android:)?color/(.+)$", value)
    if m and m.group(1) in colors:
        resolved, _ = pick(colors[m.group(1)])
        return resolve(resolved, depth + 1)
    return value


DIMENS = [
    ("sesl_list_preferred_item_height", "列表项常规高度"),
    ("sesl_list_preferred_item_height_small", "设置项最小高度"),
    ("sesl_preference_item_padding_vertical", "设置项文本上下内边距"),
    ("sesl_preference_item_icon_size", "设置项图标最大边长"),
    ("sesl_preference_dot_frame_size", "标题徽标槽位"),
    ("sesl_list_item_padding_horizontal", "列表项左右内边距"),
    ("sesl_list_item_padding_end", "列表项尾部内边距"),
    ("sesl_list_image_end_padding", "图标槽尾部内边距"),
    ("sesl_list_widget_start_padding", "尾部控件左内边距"),
    ("sesl_list_widget_end_padding", "尾部控件右内边距"),
    ("sesl_list_divider_height", "分割线高度"),
    ("sesl_list_divider_inset", "分割线内缩"),
    ("sesl_list_subheader_text_size", "分组标题字号"),
    ("sesl_list_subheader_padding_top", "分组标题上内边距"),
    ("sesl_list_subheader_padding_bottom", "分组标题下内边距"),
    ("sesl_list_subheader_min_height", "分组标题最小高度"),
    ("sesl_list_primary_text_size", "列表主文字号"),
    ("sesl_list_secondary_text_size", "列表说明字号"),
    ("sesl_switch_width", "开关控件宽度"),
    ("sesl_switchbar_height", "开关条高度（SESL 旧版）"),
    ("sesl_seekbar_track_height", "滑杆轨道高度"),
    ("sesl_seekbar_track_height_expand", "滑杆按下时轨道高度"),
    ("sesl_seekbar_thumb_radius", "滑杆滑块半径"),
    ("sesl_seekbar_thumb_stroke", "滑杆滑块描边宽度"),
    ("sesl_seekbar_ripple_radius", "滑杆涟漪半径"),
    ("sesl_seekbar_padding_horizontal", "滑杆左右内边距"),
    ("sesl_preference_seekbar_value_width", "滑杆数值区宽度"),
    ("sesl_rounded_corner_radius", "面板/分组圆角"),
    ("sesl_button_corner_radius", "按钮圆角"),
    ("sesl_button_text_size", "按钮字号"),
    ("sesl_action_bar_default_height", "顶栏高度"),
    ("sesl_action_bar_top_padding", "顶栏顶部内边距"),
    ("sesl_action_bar_height_with_padding", "顶栏含内边距总高"),
    ("sesl_action_bar_content_inset", "顶栏标题起始内缩"),
    ("sesl_appbar_extended_title_text_size", "大标题字号"),
    ("sesl_appbar_extended_title_text_size_with_subtitle", "大标题含副标题字号"),
    ("sesl_appbar_extended_subtitle_text_size", "顶栏副标题字号"),
    ("sesl_appbar_extended_title_padding", "大标题内边距"),
    ("sesl_dialog_title_text_size", "对话框标题字号"),
    ("sesl_dialog_body_text_size", "对话框正文字号"),
    ("sesl_dialog_button_text_size", "对话框按钮字号"),
    ("sesl_dialog_background_corner_radius", "对话框圆角"),
    ("sesl_dialog_padding", "对话框内边距"),
    ("sesl_dialog_button_min_height", "对话框按钮最小高度"),
    ("settingslib_min_switch_bar_height", "页面开关条最小高度"),
    ("settingslib_switchbar_padding_left", "开关条左内边距"),
    ("settingslib_switchbar_padding_right", "开关条右内边距"),
    ("settingslib_switchbar_margin", "开关条上下外边距"),
    ("settingslib_switch_title_margin", "开关条标题与开关间距"),
    ("settingslib_switch_bar_radius", "开关条圆角"),
    ("qs_tile_height", "QS 磁贴高度"),
    ("qs_tile_margin_horizontal", "QS 磁贴横向间距"),
    ("qs_tile_padding", "QS 磁贴内边距"),
    ("qs_tile_text_size", "QS 磁贴文字字号"),
    ("qs_tile_touch_size", "QS 磁贴触控尺寸"),
    ("sec_qs_tile_height_no_label", "QS 无标签磁贴高度"),
    ("brightness_bar_height", "亮度条高度"),
    ("notification_min_height_before_s", "通知行最小高度"),
    ("sec_notification_shelf_height", "通知货架高度"),
    ("keyguard_indication_text_min_height", "锁屏提示最小高度"),
]

COLORS = [
    ("sesl_background_color_light", "页面底色（浅色）"),
    ("sesl_background_color_dark", "页面底色（深色）"),
    ("sesl_round_and_bgcolor_light", "圆角面板底色（浅色）"),
    ("sesl_round_and_bgcolor_dark", "圆角面板底色（深色）"),
    ("sesl_background_floating_light", "浮层底色（浅色）"),
    ("sesl_background_floating_dark", "浮层底色（深色）"),
    ("sesl_white", "SESL 白"),
    ("sesl_black", "SESL 黑"),
    ("sesl_text1_light", "主文字（浅色）"),
    ("sesl_text1_dark", "主文字（深色）"),
    ("sesl_text2_light", "次主文字（浅色）"),
    ("sesl_text2_dark", "次主文字（深色）"),
    ("sesl_text4_light", "次要文字（浅色）"),
    ("sesl_text4_dark", "次要文字（深色）"),
    ("sesl_text6_light", "弱化文字（浅色）"),
    ("sesl_text6_dark", "弱化文字（深色）"),
    ("sesl_list_divider_color_light", "分割线（浅色）"),
    ("sesl_list_divider_color_dark", "分割线（深色）"),
    ("sesl_list_subheader_text_color", "分组标题（浅色）"),
    ("sesl_list_subheader_text_color_dark", "分组标题（深色）"),
    ("sesl_blue_color_light", "强调蓝（浅色）"),
    ("sesl_blue_color_dark", "强调蓝（深色）"),
    ("sesl_blue_dark_color_light", "加深强调蓝（浅色）"),
    ("sesl_control_activated_color", "控件激活色"),
    ("sesl_switch_track_off_color", "开关轨道·关（浅色）"),
    ("sesl_switch_track_off_color_dark", "开关轨道·关（深色）"),
    ("sesl_switch_thumb_off_stroke_color", "开关滑块描边·关（浅色）"),
    ("sesl_switch_thumb_off_stroke_color_dark", "开关滑块描边·关（深色）"),
    ("sesl_switch_thumb_on_color", "开关滑块·开（浅色）"),
    ("sesl_seekbar_control_color_default", "滑杆未激活轨道（浅色）"),
    ("sesl_seekbar_control_color_default_dark", "滑杆未激活轨道（深色）"),
    ("sesl_seekbar_control_color_activated", "滑杆激活轨道"),
    ("sesl_ripple_color_light", "涟漪（浅色）"),
    ("sesl_ripple_color_dark", "涟漪（深色）"),
    ("sesl_gray_L1", "灰阶 L1"),
    ("sesl_gray_L2", "灰阶 L2"),
    ("sesl_gray_L3", "灰阶 L3"),
    ("sesl_gray_L4", "灰阶 L4"),
    ("sesl_gray_L5", "灰阶 L5"),
    ("sesl_gray_L8", "灰阶 L8"),
    ("sesl_gray_D1", "灰阶 D1"),
    ("sesl_gray_D3", "灰阶 D3"),
    ("sesl_gray_D4", "灰阶 D4"),
    ("sesl_gray_D6", "灰阶 D6"),
    ("sesl_functional_red_light", "功能红"),
    ("sesl_functional_green_light", "功能绿"),
    ("sesl_functional_orange_light", "功能橙"),
]

with open(os.path.join(OUT, "sesl-dimens.tsv"), "w", encoding="utf-8", newline="") as f:
    f.write("name\tvalue\tconfig\tmeaning\n")
    for name, meaning in DIMENS:
        entry = dimens.get(name)
        if entry is None:
            f.write(f"{name}\t\tmissing\t{meaning}\n")
            continue
        value, config = pick(entry["configs"])
        f.write(f"{name}\t{value}\t{config}\t{meaning}\n")

with open(os.path.join(OUT, "sesl-colors.tsv"), "w", encoding="utf-8", newline="") as f:
    f.write("name\tvalue\tconfig\tmeaning\n")
    for name, meaning in COLORS:
        entry = colors.get(name)
        if entry is None:
            f.write(f"{name}\t\tmissing\t{meaning}\n")
            continue
        value, config = pick(entry)
        f.write(f"{name}\t{resolve(value)}\t{config}\t{meaning}\n")

print("wrote", os.path.join(OUT, "sesl-dimens.tsv"), "and", os.path.join(OUT, "sesl-colors.tsv"))