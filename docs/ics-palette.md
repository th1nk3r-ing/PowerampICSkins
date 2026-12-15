# Poweramp ICS Skins 旧皮肤色板与视觉映射

旧 Poweramp v2 时代的 Holo ICS 深色皮肤（`com.thinker.poweramp.v3.skins.ics` 前身）保留了 5 个 APK 作为配色与视觉参考，全部位于 `reference/apks`。

## 1. 旧皮肤 APK 清单

| APK 文件 | 包名 | 版本 | 应用标签 | Accent | 备注 |
|---|---|---|---|---|---|
| `PowerampSkin-ICS-Blue-1.4.5.apk` | `com.ikorolkov.poweramp.skins.ics` | 1.4.5 (26) | Poweramp KK/JB/ICS Skin | `#33B5E5` | 2.4 MB；最完整，含 364 个 drawable，覆盖 ICS/KK 布局 |
| `PowerampSkin-ICS-Purple-1.3.1.apk` | `com.ikorolkov.poweramp.skins.icsp` | 1.3.1 (6) | Poweramp ICS/JB/KK Purple Skin | `#AA66CC` | 2.0 MB；与 Blue 同代资源结构，另有 All Purple ICS/JB/KK 变体 |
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

以下属性名来自 Poweramp Skin SDK `reference_resources/values/attrs-*.xml`。下表第三列为当前 `app/src/main/res/values/styles_ics.xml` 与 `colors_ics.xml` 的最终实现值，不是建议值；`?icsAccent` / `?icsAccentPressed` / `?icsAccentRipple` 自定义属性机制仍保留在 `ICS_Base` 与 5 套主题中，是否在 5 个皮肤上分别正确解析待真机确认。

`colors_ics.xml` 中的强调色派生值：
- Blue：`icsAccent=#FF33B5E5`、`icsAccentPressed=#FF66C7F0`、`icsAccentRipple=#4D33B5E5`
- Purple：`#FFAA66CC` / `#FFC08AD8` / `#4DAA66CC`
- Green：`#FF99CC00` / `#FFB2DC33` / `#4D99CC00`
- Orange：`#FFFFBB33` / `#FFFFCC66` / `#4DFFBB33`
- White：`#FFFFFFFF` / `#FFFFFFFF` / `#4DFFFFFF`

基础色：`ics_black=#FF000000`、`ics_surface=#FF0F0F0F`（定义保留，当前样式未引用）、`ics_surface_light=#FF111111`、`ics_surface_checked=#FF222222`、`ics_stroke=ics_separator=#FF333333`、`ics_text_primary=#FFFFFFFF`、`ics_text_secondary=#FF999999`、`ics_text_tertiary=#FF777777`、`ics_text_disabled=#FF555555`。

| 视觉元素 | 旧 Holo ICS 表现 | 当前 v3 主题实现（`styles_ics.xml` / `colors_ics.xml`） |
|---|---|---|
| 应用/列表主背景 | 纯黑 `#000000` | `colorBgPrimary`、`colorAABgColor`、`colorBgInverse`、`TopMilk` 的 `bgColor` = `@color/ics_black`（`#FF000000`）；`colorBgPrimaryAlpha`、`colorBgPrimaryStrictAlpha`、`colorBgPlayerButton` = `#CC000000`；`colorBgLessAlpha` = `#CC111111`；`colorDraggedBg` = `#AA000000`；`colorShade`、`colorTextBgAlpha` = `#CC000000`；`TopMilk` 另设 `aaBgColor=?colorAABgColor`、`aaBlurIntensityMult=0`；`ICS_MilkEffectList` / `ICS_MilkEffectLyrics` 的 `aaBlurIntensity` 为正小值 `0.01`（原 `0` 不会覆盖用户模糊设置） |
| 面板 / 菜单 / 对话框底 / 帮助 | `#0F0F0F` 深灰面板 | `colorBgLight` = `#FF333333`；`colorBgCheckedLight` = `#FF444444`；`colorBgInverseChecked` = `@color/ics_surface_checked`（`#FF222222`）；`colorBgHelp` = `#FF333333`；`colorBgHelpEnd` = `#FF383838`；`colorStrokeHelp` = `#FFCCCCCC`；`colorBgPositive` = `#FF555555`；`colorKnobBg`、`colorPreampBg`、`colorScrollPopupBg`、`colorAZBg` = `@color/ics_surface_light`（`#FF111111`）；`colorBgInverse` = `@color/ics_black`（`#FF000000`） |
| 主文本 | `#FFFFFF` | `android:textColorPrimary`、`android:textColorPrimaryInverse`、`colorInverse`、`colorOnAABg`、`colorAltTitle`、`colorAltMenu` = `@color/ics_text_primary`（`#FFFFFFFF`） |
| 次级文本 / 元信息 | `#999999` | `android:textColorSecondary`、`colorMetaInfo`、`colorTrackMeta`、`colorTrackNum`、`colorOnAABgLessContrast`、`colorLessContrast`、`colorIconLessContrast`、`colorNavbarIconsLessContrast`、`colorFastScroller`、`colorEqKnobsLines1` = `@color/ics_text_secondary`（`#FF999999`）；`android:textColorTertiary`、`colorFrsBackline` = `@color/ics_text_tertiary`（`#FF777777`） |
| 强调色 / 可交互高亮 | 各皮肤 Accent | `colorPrimary`、`colorAccent`、`colorControlActivated`、`colorSeekbarProgress`、`colorSeekbarThumb`、`colorRating`、`colorFrs`、`colorFrsTone`、`colorKnobIndicator`、`colorKnobHolePressed`、`colorKnobHiliteEnd`、`colorKnobHiliteStartPressed`、`colorKnobHiliteEndPressed`、`colorLimiterActive`、`colorFastScrollerPressed`、`colorAZPressed` = `?icsAccent`；按下态 `colorKnobPressed`、`colorKnobIndicatorPressed` = `?icsAccentPressed`；波纹/半透明强调色 `colorControlHighlight`、`colorItemPlayingMark`、`colorLessContrastRipple`、`colorPlaybackRipple`、`colorFrsToneFill`、`colorFrsSelectionBgRipple`、`colorKnobRipple`、`colorKnobHiliteStart` = `?icsAccentRipple` |
| 主图标 | 白色 | `colorIconPrimary`、`colorIconPrimaryForced`、`colorIconInverse`、`colorIconInverseForced`、`colorIconCC`、`colorControlNormal` = `@color/ics_text_primary`（`#FFFFFFFF`）；`colorIconDisabled` = `@color/ics_text_disabled`（`#FF555555`） |
| 导航栏图标 | 白色/选中 Accent | 未覆盖 `colorNavbarIcons`，继承官方 `ActivityTheme_Black` 的官方 navbar selector（经 `?colorPrimary` 使用强调色）；仅覆盖 `colorNavbarIconsLessContrast` = `@color/ics_text_secondary`（`#FF999999`）。原 `res/color/ics_navbar_icons.xml` 已删除 |
| 禁用态 | 灰 `#555555` ~ `#666666` | `colorTextDisabled` = `@color/ics_text_disabled`（`#FF555555`）；`colorTextDisabledSecondary` = `#FF666666`；`colorIconDisabled` = `#FF555555`；`colorKnobDisabled`、`colorKnobIndicatorDisabled`、`colorKnobHoleDisabled` = `#FF333333` |
| 分隔线 / 描边 | `#333333` | `colorSeparator`、`colorSeparatorLight`、`colorPlaceholder`、`colorStroke`、`colorKnob`、`colorKnobHole`、`colorEqKnobsLines2`、`colorAZSeparator` = `@color/ics_separator` / `@color/ics_stroke`（均为 `#FF333333`） |
| 按下 / 选中覆盖 | `#33FFFFFF` 按下、`#4CFFFFFF` 聚焦 | `colorControlHighlight`、`colorPlaybackRipple` = `?icsAccentRipple`（各皮肤 30% 强调色，如 Blue `#4D33B5E5`）；`colorFrsSelectionBg` = `#1FFFFFFF`（选中）；`colorFrsSelectionBgPressed` = `#33FFFFFF`（按下）；`colorSeekbarBg`、`colorBgSeekbarLine` = `#33FFFFFF` |
| 进度条 / 波形 | 半透明白或 `#333333` | `colorSeekbarBg`、`colorBgSeekbarLine` = `#33FFFFFF`；`colorSeekbarProgress`、`colorSeekbarThumb` = `?icsAccent`；`colorWaveseekTint` = `@null`（不使用单色 tint，保留波形自身层次） |
| 当前播放条目 | Accent | `colorItemPlayingMark` = `?icsAccentRipple`；`colorAltTitle`、`colorAltMenu` = `@color/ics_text_primary`（`#FFFFFFFF`） |
| 播放按钮（圆钮） | 白色图标 + 不透明白色圆环 | `colorPlayButtonsBg` = `@color/ics_black`（`#FF000000`）；`colorPlayButtonsTint`、`colorPlayButtonsStroke` = `@color/ics_text_primary`（`#FFFFFFFF`，白色图标/白色描边） |
| 均衡器 / FRS | Holo 蓝滑块、深色面板 | `colorFrs`、`colorFrsTone` = `?icsAccent`；`colorFrsToneFill` = `?icsAccentRipple`；`colorFrsToneAlpha`、`colorFrsToneFillAlpha`、`colorFrsSelectionTint` = `@null`；`colorFrsBackline` = `@color/ics_text_tertiary`（`#FF777777`）；`colorFrsSelectionBg` = `#1FFFFFFF`；`colorFrsSelectionBgPressed` = `#33FFFFFF`；`colorFrsSelectionBgRipple` = `?icsAccentRipple`；`colorEqKnobsLines1` = `#FF999999`；`colorEqKnobsLines2` = `#FF333333` |
| 旋钮 | Holo 风格强调色旋钮、深色圆底 | `colorKnob`、`colorKnobHole` = `@color/ics_stroke`（`#FF333333`）；`colorKnobBg` = `@color/ics_surface_light`（`#FF111111`）；`colorKnobDisabled`、`colorKnobIndicatorDisabled`、`colorKnobHoleDisabled` = `#FF333333`；`colorKnobPressed`、`colorKnobIndicatorPressed` = `?icsAccentPressed`；`colorKnobIndicator`、`colorKnobHolePressed` = `?icsAccent`；`colorKnobRipple`、`colorKnobHiliteStart` = `?icsAccentRipple`；`colorKnobHiliteEnd`、`colorKnobHiliteStartPressed`、`colorKnobHiliteEndPressed` = `?icsAccent`；`colorKnobHiliteStartDisabled`、`colorKnobHiliteEndDisabled` 保留 accent RGB（alpha 00）：基础 `#0033B5E5`，Purple `#00AA66CC`，Green `#0099CC00`，Orange `#00FFBB33`，White `#00FFFFFF`；`colorLimiterActive` = `?icsAccent`，`colorLimiterActiveBg` = `#FF332222` |
| 状态栏 / 导航栏 | 黑色 | `colorBgNavbar` = `@color/ics_black`（`#FF000000`）；`colorBgTransparentNavbar` = `#CC000000`；`statusBarBg` = `@color/ics_black`（`#FF000000`）；`colorNavbarIconsLessContrast` = `#FF999999` |
| 圆角 / 面板形状 | 旧 ICS 方角 | 所有 `corners_*`（含 `corners_popup`、`corners_navbar`、`corners_searchbar`、`corners_medium/large/small`、AA 系列、`corners_equ_frs`、`corners_toast`、`corners_miniplayer_aa`、`OptionRoundedScreenCorners_corners_header` 等）统一设为 `0dp` |

## 5. 界面与视觉说明

- **主界面 / 曲库列表**（旧布局 `kk_play_list`、`list_rest`，`matte_*`/`kk_*` 资源）：纯黑背景；标题白色 `#FFFFFF`，副标题/计数 `#999999`；当前播放项用 Accent；按下/聚焦用 `#33FFFFFF` / `#4CFFFFFF` 半透明白覆盖；分隔线 `#333333`。v3 对应 `colorBgPrimary` + `textColorPrimary/Secondary` + `colorControlHighlight` + `colorItemPlayingMark`。
- **播放界面 PlayerUI**（`activity_player_ui`、`deck_controls`、`deck_now_playing`）：专辑封面区域黑色兜底（`colorAABgColor #000000`），曲名白、歌手/专辑 `#999999`；进度条 Accent 进度 + 半透明白轨道，`colorWaveseekTint=@null` 避免单色染色整条波形。大号圆形播放按钮在旧 Blue 1.4.5 默认皮肤中是**白色图标 + 不透明白色圆环**（`ics_big_round_button.png` 为 `#FFFFFF` 实心圆环，不是半透明白环）；Purple 1.3.1 另有 All Purple 变体（同 APK 内提供 All Purple ICS/JB/KK 主题，播放控件使用紫色按钮）。v3 当前主题已改为白色图标 + 白色描边 + 黑色底（`colorPlayButtonsTint/Stroke=@color/ics_text_primary`、`colorPlayButtonsBg=@color/ics_black`）；此前把 tint/stroke 指向 `?icsAccent` 时真机出现主播放页上一首/下一首按钮消失，现已改回白色，待真机确认。v3 对应 `colorPlayButtons*`、`colorSeekbar*`、`colorOnAABg*`。
- **均衡器与面板**（`activity_eq`、`aaa_panels`、`buttons_panel`）：旧皮肤为 `#0F0F0F` 深灰面板，Holo 风格滑块/旋钮/选中框使用 Accent，刻度与文字白色/灰色。v3 对应 `colorFrs*`、`colorKnob*`、`colorBgLight`（当前 `#FF333333`）等；FRS 选中/按下底色为 `#1FFFFFFF` / `#33FFFFFF`，旋钮禁用高亮保留各皮肤 accent RGB。
- **设置 / 菜单 / 对话框 / Toast**（`activity_info`、`skin_button`、`Classic_*` 样式）：深色面板 + 白/灰文字，列表项按下/聚焦用半透明白覆盖；Toast 文字与强调按钮使用 Accent（`Classic_ToastText1`）。
- **锁屏与状态栏**（`activity_lock_screen`、`kk_statusbar_*`）：状态栏/导航栏纯黑，控件白字 + Accent 高亮；v3 对应 `statusBarBg`、`colorBgNavbar`、`colorBgTransparentNavbar`（`#CC000000`），导航栏图标继承官方 navbar selector。

## 6. 新应用图标

- **多密度传统图标**：`res/mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi/` 下各有 `app_icon.png`（圆角方形）和 `app_icon_round.png`（圆形），尺寸分别为 48/72/96/144/192 px；Holo ICS 深色风格——深灰 `#232323` 到纯黑 `#000000` 渐变底，中央 ICS 蓝 `#33B5E5` 圆环与播放三角形，圆角/圆形外透明。
- **自适应图标**：`res/mipmap-anydpi-v26/app_icon.xml` 与 `app_icon_round.xml` 均为 `<adaptive-icon>`，`background` 引用 `@drawable/app_icon_background`，`foreground` 引用 `@drawable/app_icon_foreground`。
- **自适应前景/背景**：`res/drawable-xxxhdpi/app_icon_background.png` 为 432×432 深灰 `#232323` → `#000000` 渐变；`app_icon_foreground.png` 为 432×432 透明底上的 ICS 蓝 `#33B5E5` 圆环与播放三角形。
- `AndroidManifest.xml` 通过 `android:icon="@mipmap/app_icon"`、`android:roundIcon="@mipmap/app_icon_round"` 引用。

## 7. 复现提取

```bash
python3 scripts/extract_palette.py --apk-dir reference/apks
```

脚本使用 `argparse` 提供以下用法：
- 位置参数 `apks`：显式 APK 路径或 glob（由脚本展开）；不传时按 `--apk-dir` → 环境变量 `POWERAMP_SKIN_APK_DIR` → 当前目录 → `reference/apks`（fallback）顺序查找 `PowerampSkin-ICS-*.apk`。
- `--apk-dir DIR`：指定旧皮肤 APK 目录；不再硬编码 `reference/apks` 为唯一来源，它仅作为最后的 fallback。
- `--aapt2 PATH`：显式指定 `aapt2`；查找顺序为 `--aapt2` → 环境变量 `AAPT2` → `PATH` 中的 `aapt2` → `ANDROID_HOME` / `ANDROID_SDK_ROOT` / `~/Library/Android/sdk` / `~/Android/Sdk` 下的 `build-tools/*/aapt2`。多个 SDK 版本按目录版本号做数值排序（例如 `36.0.0` 优先于 `9.0.0`），不再硬编码 `36.0.0` 路径。
- `--all-versions`：处理同一包名的所有 APK；默认按 `aapt2 dump badging` 读取包名与 `versionCode`，同一包名只保留 `versionCode` 最高者，跳过较低或重复版本并在 stderr 打印说明。

示例（显式传入 APK 与 aapt2）：

```bash
python3 scripts/extract_palette.py --aapt2 ~/Library/Android/sdk/build-tools/36.0.0/aapt2 reference/apks/PowerampSkin-ICS-*.apk
```

脚本仅依赖 Python 3 标准库与可执行的 `aapt2`（Android SDK build-tools）。它通过 `aapt2` 读取旧 APK 的 `color/*` 默认配置内联颜色并汇总各皮肤 `matte_text_color_2` Accent；旧 APK 不随仓库分发，需自备并通过路径、`--apk-dir` 或 `POWERAMP_SKIN_APK_DIR` 提供。早期 Green/Orange/White 1.0 仅含 7 个 color 资源，Blue/Purple 新版含 11 个（其中 5 个为 XML 选择器，不在内联颜色输出中）。
