# Poweramp ICS Skins 旧皮肤色板与视觉映射

旧 Poweramp v2 时代的 Holo ICS 深色皮肤（`com.thinker.poweramp.v3.skins.ics` 前身）保留了 5 个 APK 作为配色与视觉参考，全部位于 `reference/apks`。

## 1. 旧皮肤 APK 清单

| APK 文件 | 包名 | 版本 | 应用标签 | Accent | 备注 |
|---|---|---|---|---|---|
| `PowerampSkin-ICS-Blue-1.4.5.apk` | `com.ikorolkov.poweramp.skins.ics` | 1.4.5 (26) | Poweramp KK/JB/ICS Skin | `#33B5E5` | 2.4 MB；最完整，含 364 个 drawable，覆盖 ICS/KK 布局 |
| `PowerampSkin-ICS-Purple-1.3.1.apk` | `com.ikorolkov.poweramp.skins.icsp` | 1.3.1 (6) | Poweramp ICS/JB/KK Purple Skin | `#AA66CC` | 2.0 MB；与 Blue 同代资源结构 |
| `PowerampSkin-ICS-Green-1.0.apk` | `com.ikorolkov.poweramp.skins.icsg` | 1.0 (1) | PowerAMP ICS Green Skin | `#99CC00` | 687 KB；早期精简版（约 242 个 drawable） |
| `PowerampSkin-ICS-Orange-1.0.apk` | `com.ikorolkov.poweramp.skins.icso` | 1.0 (1) | PowerAMP ICS Orange Skin | `#FFBB33` | 686 KB；早期精简版 |
| `PowerampSkin-ICS-White-1.0.apk` | `com.ikorolkov.poweramp.skins.icsw` | 1.0 (2) | PowerAMP ICS White Skin | `#FFFFFF` | 686 KB；早期精简版 |

五套皮肤共享同一套 Holo 深色基础结构，只替换强调色 `color/matte_text_color_2`。

## 2. 提取的强调色（Accent）

| 皮肤 | 强调色 | 旧资源名 |
|---|---|---|
| Blue | `#33B5E5` | `color/matte_text_color_2` |
| Purple | `#AA66CC` | `color/matte_text_color_2` |
| Green | `#99CC00` | `color/matte_text_color_2` |
| Orange | `#FFBB33` | `color/matte_text_color_2` |
| White | `#FFFFFF` | `color/matte_text_color_2` |

## 3. 旧 Holo ICS 基础色板

| 用途 | 颜色 | 旧资源 / 说明 |
|---|---|---|
| 主文本 | `#FFFFFF` | `color/matte_text_color_1` |
| 次级文本 / 副标题 | `#999999` | `color/kk_text_color_2`（早期版本的 `matte_list_item2` 默认态为 `#BBBBBB`） |
| 背景 | `#000000` | 窗口/列表纯黑底 |
| 面板 | `#0F0F0F` | 均衡器、弹出面板、对话框深灰底 |
| 按下覆盖 | `#33FFFFFF` | `color/kk_button_pressed`（20% 白） |
| 聚焦覆盖 | `#4CFFFFFF` | `color/kk_button_focused`（30% 白） |
| 分隔 / 禁用辅助 | `#333333` | `color/matte_text_color_3` |
| 当前播放 / 选中强调 | 各皮肤 Accent | `matte_now_playing_item1` 恒为强调色 |

旧 `res/color/*.xml` 选择器补充：
- `matte_list_item2`：按下/选中/聚焦时 `#333333`，默认 `#BBBBBB`。
- `matte_list_item3`：按下/选中/聚焦时 Accent，默认 `#555555`。
- `Classic_ToastText1` 文字色直接使用 Accent（如 Blue 为 `#FF33B5E5`）。

## 4. 映射到 Poweramp v3 主题属性

以下属性名来自 Poweramp Skin SDK `reference_resources/values/attrs-*.xml`。

| 视觉元素 | 旧 Holo ICS 表现 | Poweramp v3 主题属性建议值 |
|---|---|---|
| 应用/列表主背景 | 纯黑 `#000000` | `colorBgPrimary` = `#FF000000`；`colorAABgColor` = `#FF000000`；`colorBgPrimaryAlpha` = 黑底带透明度 |
| 面板 / 菜单 / 对话框底 | `#0F0F0F` | `colorBgLight` / `colorBgCheckedLight` / `colorBgInverseChecked` 取 `#0F0F0F` 层级；`colorBgInverse` = `#FF000000` |
| 主文本 | `#FFFFFF` | `android:textColorPrimary`、`colorOnAABg`、`colorFrs` = `#FFFFFFFF` |
| 次级文本 / 元信息 | `#999999` | `android:textColorSecondary`、`colorMetaInfo`、`colorOnAABgLessContrast`、`colorLessContrast`、`colorIconLessContrast` |
| 强调色 / 可交互高亮 | 各皮肤 Accent | `colorPrimary` / `colorAccent`；`colorFrs`、`colorFrsTone`、`colorPlayButtonsTint`、`colorSeekbarProgress`、`colorSeekbarThumb`、`colorRating` 等取 Accent |
| 主图标 | 白色 | `colorIconPrimary`、`colorIconPrimaryForced`、`colorNavbarIcons` = `#FFFFFFFF` |
| 禁用态 | 灰 `#555555` ~ `#666666` | `colorTextDisabled` = `#FF555555`，`colorTextDisabledSecondary` = `#FF666666`，`colorIconDisabled` 取次级灰 |
| 分隔线 / 描边 | `#333333` | `colorSeparator`、`colorSeparatorLight`、`colorStroke` = `#FF333333` |
| 按下覆盖 | `#33FFFFFF` | `colorControlHighlight`、`colorPlaybackRipple`、`colorFrsSelectionBgPressed`、`colorBgLessAlpha` 取 `#33FFFFFF` 系 |
| 聚焦 / 选中覆盖 | `#4CFFFFFF` | 选中背景/列表项高亮取 `#4CFFFFFF` 系；`colorItemPlayingMark` 可用 Accent 或 `#FFFFFFFF` 低透明 |
| 进度条轨道 | 半透明白或 `#333333` | `colorSeekbarBg` = `#33FFFFFF`，`colorBgSeekbarLine` = `#33FFFFFF` |
| 当前播放条目 | Accent | `colorItemPlayingMark`、`colorAltTitle`、`colorAltMenu` 可按皮肤用 Accent |
| 播放按钮（圆钮） | 深色圆底 + 白色/Accent 图标 | `colorPlayButtonsBg` = `#FF0F0F0F`；`colorPlayButtonsTint` = Accent（或白）；`colorPlayButtonsStroke` = Accent 或 `#33FFFFFF` |
| 均衡器 / 旋钮 | Holo 蓝滑块、深色面板 | `colorFrs`/`colorFrsTone` = Accent；`colorKnob`、`colorKnobIndicator` = Accent；`colorKnobBg` = `#FF0F0F0F`；`colorFrsBackline` = `#FF333333` |
| 状态栏 / 导航栏 | 黑色 | `statusBarBg`、`navigationBarBg` = `#FF000000`；`android:statusBarColor` / `android:navigationBarColor` = `#FF000000` |

## 5. 界面与视觉说明

- **主界面 / 曲库列表**（旧布局 `kk_play_list`、`list_rest`，`matte_*`/`kk_*` 资源）：纯黑背景；标题白色 `#FFFFFF`，副标题/计数 `#999999`；当前播放项用 Accent；按下/聚焦用 `#33FFFFFF` / `#4CFFFFFF` 半透明白覆盖；分隔线 `#333333`。v3 对应 `colorBgPrimary` + `textColorPrimary/Secondary` + `colorControlHighlight` + `colorItemPlayingMark`。
- **播放界面 PlayerUI**（`activity_player_ui`、`deck_controls`、`deck_now_playing`）：专辑封面区域黑色兜底（`colorAABgColor #000000`），曲名白、歌手/专辑 `#999999`；大号圆形按钮为深色圆底 + 白色/Accent 图标；进度条 Accent 进度 + 半透明白轨道。v3 对应 `colorPlayButtons*`、`colorSeekbar*`、`colorOnAABg*`。
- **均衡器与面板**（`activity_eq`、`aaa_panels`、`buttons_panel`）：`#0F0F0F` 深灰面板，Holo 风格滑块/旋钮/选中框使用 Accent，刻度与文字白色/灰色。v3 对应 `colorFrs*`、`colorKnob*`、`colorBgLight`。
- **设置 / 菜单 / 对话框 / Toast**（`activity_info`、`skin_button`、`Classic_*` 样式）：深色面板 + 白/灰文字，列表项按下/聚焦用半透明白覆盖；Toast 文字与强调按钮使用 Accent（`Classic_ToastText1`）。
- **锁屏与状态栏**（`activity_lock_screen`、`kk_statusbar_*`）：状态栏/导航栏纯黑，控件白字 + Accent 高亮；v3 对应 `statusBarBg`、`navigationBarBg`、`colorBgTransparentNavbar` / `colorBgNavbar`。

## 6. 新应用图标

`app/src/main/res/mipmap-xxxhdpi/app_icon.png`：432×432 PNG，Holo ICS 深色风格——深灰到纯黑渐变圆角方形底（`#232323` → `#000000`），中央 ICS 蓝 `#33B5E5` 圆环与播放三角形。

## 7. 复现提取

```bash
python3 scripts/extract_palette.py
```

脚本通过 `~/Library/Android/sdk/build-tools/36.0.0/aapt2` 读取 `reference/apks/PowerampSkin-ICS-*.apk` 的 `color/*` 资源并汇总各皮肤 Accent；也可传入 APK 路径作为参数。早期 Green/Orange/White 1.0 仅含 7 个 color 资源，Blue/Purple 新版含 11 个（其中 5 个为 XML 选择器）。
