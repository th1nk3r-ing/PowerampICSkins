# 现存问题清单

基于真机实测（Poweramp build-1039-bundle-play）与后续代码静态复核汇总。每条给出复核结论与当前状态。

## 一、真机实测阻塞问题

### 1. 主界面上一首 / 下一首按钮消失
- **复核更正**：更可能根因是 `skins.xml` 缺少 `more_buttons` 选项，导致 `TopWaveseekLayout_extraLayout` 未设置、侧边按钮未进入布局；此前“`?icsAccent` 解析失败导致透明/黑色图标”只是推测。
- **当前状态：代码已修，待真机确认**：
  - 已在 5 个 `<skin>` 中补充 `more_buttons` option（`overlapAttr="@com.maxmpz.audioplayer:attr/overlap_more_buttons"`、`checkedByDefault="true"`）。
  - `colorPlayButtonsTint` / `colorPlayButtonsStroke` 已改为纯白 `@color/ics_text_primary`，与旧皮肤白色图标 + 圆环一致；`colorPlayButtonsBg` 仍为纯黑。
  - `?icsAccent` 自定义 attr 静态复核理论可行（`ICS_Base` 定义、各皮肤覆盖、官方主题属性通过 `?icsAccent` 间接引用），但真机尚未确认 5 个皮肤强调色是否分别生效。

### 2. 设置 → 皮肤 → 第三方皮肤显示“没有找到第三方皮肤”
- **当前状态：旧设备曾复现，当前 Android 15 新设备已能正常显示；是否彻底修复需旧设备/真机复测确认**。
- 旧版 Android 设备：已用 uiautomator 抓取确认页面文案为“没有找到第三方皮肤”，列表为空。
- 当前 Android 15 设备（Poweramp `build-1039-bundle-play`）：安装本次构建 APK 后，第三方皮肤列表已正常显示 ICS Blue / Purple / Green 等 5 个条目及独立描述；“🚫 Unverified skin” 标记与 48h 说明仍存在。
- 通过 `SkinInfoActivity` 按钮直接启动 Poweramp 时日志显示 `SkinnableThemeManager: Loading skin=.../com.thinker.poweramp.v3.skins.ics/base.apk`，皮肤资源本身可加载。
- Poweramp 1039 皮肤扫描逻辑（反编译确认）：遍历 `PackageManager.getInstalledApplications(GET_META_DATA)`，读取 `com.maxmpz.PowerampSkins` meta-data，再用 resource id 解析 `res/xml/skins.xml`。旧设备扫描时无 `SkinDiscovery` 日志。
- **复核结论**：静态复核未找到配置阻断差异（`<queries>`、`SKIN_MAIN` intent-filter、meta-data、`--package-id 0x80`、`skins.xml` 结构均存在）。旧设备列表为空可能与此前缺少 `more_buttons` / 解析异常或设备差异有关；`?icsAccent` / 资源解析不是已证根因。
- **待确认/验证步骤**：
  - 在旧 旧版 Android 设备（或同类复现环境）安装本次构建 APK 复测，确认是否随 `more_buttons` 修复一并解决；
  - 若旧设备仍为空，与官方 sample APK 同机安装对比，抓 `SkinDiscovery` 相关 logcat；
  - `adb shell cmd package query-activities -a com.maxmpz.audioplayer.SKIN_MAIN`、`dumpsys package com.thinker.poweramp.v3.skins.ics` 核对 meta-data 与组件可见性；
  - `aapt2 dump xmltree --file res/xml/skins.xml <apk>` 与 `aapt2 dump xmltree --file AndroidManifest.xml <apk>` 核对资源 id；
  - 卸载重装后冷启动 Poweramp 再检查第三方皮肤页。
- **附带（未验证 / 48h 机制，复核更正）**：未在 Poweramp allowlist 的皮肤会显示 “🚫 Unverified skin” + 删除线；对应选项仅内存态、不持久化；用户对皮肤的选择本身会持久化；首次加载后 48 小时过期，回退内置黑主题。需以包名 + release 证书 SHA-256 提交 allowlist。

## 二、设计素材缺失

当前仍以“换色 + 纯黑底 + 方角”为主，尚未真正还原旧 ICS/Holo 视觉：

- 工程当前仍无旧 drawable 资源；旧 v2 资源与 v3 不直接兼容，不建议整包搬入。
- 已解压/可复用素材：`xxxhdpi` 目前仅应用图标 `app_icon`；Blue 皮肤素材已临时解压 274 个文件；Purple 仍未解压，Green/Orange/White 仅保留 APK。
- v3 新增 UI 元素适配现状：
  - 圆角规格 `corners_*` 已统一设为 `0dp`（方角）；
  - 已删除自定义 `ics_navbar_icons.xml`，改为继承官方 selector；
  - 播放按钮背景/描边、seekbar/waveseek 两段波形、列表高亮/按压背景、搜索框、弹窗/菜单、EQ 旋钮/FRS 等仍主要靠主题色值，未做专门 drawable；
  - 迷你播放器通过 `corners_miniplayer_aa` 等 corners 已部分适配；
  - 通知栏、锁屏、Widget 不由 v3 皮肤主题覆盖，不属于本皮肤可改范围。
- 结论：后续素材深度还原应只提取确认兼容的旧资源，按 v3 新元素补 drawable/styles，而非整包搬入。

## 三、主题样式 Review 发现

1. `colorFrsSelectionBgPressed`：**已修复** — 改为 `#33FFFFFF` 半透明白，不再用不透明强调色作按压底色。
2. `colorWaveseekTint`：**已修复** — 改为 `@null`，保留已播放/未播放层次。
3. `colorPlayButtonsTint/Stroke`：**已修复** — 改为纯白 `@color/ics_text_primary`。
4. `colorBgLight` / `colorBgCheckedLight`：**已修复** — 提升为 `#FF333333` / `#FF444444`。
5. `colorBgNavbar` / `statusBarBg`：**已修复** — 均改为纯黑 `@color/ics_black`。
6. `colorItemPlayingMark`：**部分修复** — 强调色 ripple 已调为 30%（`#4D` alpha）；整行背景语义已更正，当前播放高亮仍依赖官方语义，观感待真机确认。
7. `res/color/ics_navbar_icons.xml`：**已修复** — 删除自定义 selector，直接继承官方 `navbar_icons_selector`（通过 `?colorPrimary` 取强调色）。
8. `colorKnobHilite*Disabled`：**已修复** — 保留 RGB 分量（各皮肤 `#00` + 对应强调色 RGB）。
9. `ICS_MilkEffectList/Lyrics` 的 `aaBlurIntensity`：**已修复** — 改为 `0.01` 正值。
10. 分隔线/面板色：**部分修复** — `colorSeparator` / `colorStroke` 已统一为 `#333333`；`ics_surface_light=#111111` 等部分面板色值仍偏暗。
11. `?icsAccent` 自定义主题属性：**待真机确认** — 静态复核理论可行，真机尚未确认 5 个皮肤强调色分别生效；若失效需改成 5 套主题各自显式写色值。
12. `skins.xml` 皮肤描述：**已修复** — 5 个皮肤已有独立描述（`skin_description_blue` 等）。

## 四、工程、构建与文档问题

1. **`app/stable-ids.txt` 稳定性**：**已修复**。已新增 `sync<Variant>StableIds` 任务，在 `process<Variant>Resources` 后把 AGP 8.13 生成的 `build/intermediates/stable_resource_ids_file/.../stableIds.txt` 排序同步回 `app/stable-ids.txt`，并已生成纳入版本管理；clean 构建确认资源 ID 稳定。
2. **签名与验证**：**未解决**。当前仍仅有 debug 签名，无 release keystore；未 allowlist 的皮肤显示 “🚫 Unverified skin” + 删除线，选项仅内存不持久化，首次加载 48 小时后回退内置黑主题。长期使用需 release keystore 并以包名 + release 证书 SHA-256 提交 allowlist。README 已更正相关说明。
3. **`SkinInfoActivity`**：**已修复**。
   - Activity 使用 `Theme.Material.NoActionBar`，避免与自绘标题重复；
   - 已处理 WindowInsets（systemBars，兼容 API 30 以下旧 API）；
   - 按钮改为 `StateListDrawable` + `RippleDrawable`，有聚焦/按压反馈；
   - 打开主题设置使用上次记住的皮肤（`SharedPreferences`）；
   - Poweramp 包查找改为 `resolveService(API_COMMAND)`（原判断“API_COMMAND 在 service/Receiver 上”不成立，API_COMMAND 实际也在 Activity 上，但仍按清理方案改为 `resolveService`）。
4. **应用图标**：**已修复**。已补 mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi 各密度图标、`roundIcon` 及 `mipmap-anydpi-v26` 自适应图标（含前景/背景 drawable-xxxhdpi）。
5. **文档与脚本**：**已修复**。`docs/ics-palette.md` 与 `README.md` 已同步；`scripts/extract_palette.py` 已重构（支持传入 APK/glob、`--apk-dir`、`AAPT2`/SDK 自动查找、版本去重逻辑修正）。遗留小项：README 目录仍提及已删除的 `res/color/ics_navbar_icons.xml`，且“没有自定义选项页”表述需与新增 `more_buttons` 同步。

## 五、剩余工作与建议顺序

1. 真机验证：`more_buttons` 选项是否恢复首页上一首/下一首按钮；确认 `?icsAccent` 5 皮肤强调色分别生效（含播放按钮纯白显示）。
2. 旧设备/真机复测第三方皮肤列表：当前 Android 15 新设备已正常显示 5 个条目，需在旧 旧版 Android 设备确认是否仍为空；若复现，按第一.2 步骤用官方 sample 对比、抓 `SkinDiscovery` 日志。
3. 准备 release 签名 keystore，计算证书 SHA-256，向 Poweramp 提交包名 + 证书 allowlist。
4. 素材深度还原：按 v3 新元素提取兼容旧素材并补 drawable/styles（圆角、按钮、波形、导航、EQ、列表、弹窗等），逐页面真机截图调整。

## 六、环境与参考文件

### 仓库与构建
- 构建命令：
  ```bash
  export JAVA_HOME=/path/to/jdk17
  ./gradlew app:assembleDebug
  ```
- 产物：`app/build/outputs/apk/debug/app-debug.apk`（debug 签名）
- 包名：`com.thinker.poweramp.v3.skins.ics`
- 官方 Poweramp 资源包：`reference/Poweramp-build-1039-resources.zip`（仓库内）
- 稳定资源 ID：`app/stable-ids.txt`（57 行，已生成）

### 参考 APK（仓库内 `reference/apks/`）
- 已规范化命名的 5 个旧皮肤 APK：
  - `reference/apks/PowerampSkin-ICS-Blue-1.4.5.apk`
  - `reference/apks/PowerampSkin-ICS-Purple-1.3.1.apk`
  - `reference/apks/PowerampSkin-ICS-Green-1.0.apk`
  - `reference/apks/PowerampSkin-ICS-Orange-1.0.apk`
  - `reference/apks/PowerampSkin-ICS-White-1.0.apk`
- APKMirror bundle 分片（用于 `adb install-multiple`）：`reference/apks/poweramp_bundle/base.apk`、`split_config.arm64_v8a.apk`、`split_config.armeabi_v7a.apk`
- Poweramp 主 APK：`reference/apks/poweramp_base.apk`
  - 大小 19,432,203 字节（19 MB）
  - SHA-256：`93f1fc8a1ee6d736456dec96ca5ebee6cc85dea32e438d0e4a6f4f8482032525`
  - 版本：`build-1039-bundle-play`（versionCode 1039009，minSdk 21，targetSdk 36）

### 真机信息（实测结论）
- 旧版 Android 设备（Poweramp `build-1039-bundle-play`）：
  - 打开皮肤 App 点 `ICS Blue` 启动 Poweramp 可加载皮肤（logcat：`SkinnableThemeManager: Loading skin=.../base.apk`）
  - 主播放页上一首/下一首按钮消失（已针对 `more_buttons` 修复，待真机复验）
  - Poweramp 设置 → 皮肤 → 第三方皮肤页面显示“没有找到第三方皮肤”（uiautomator 文本确认）
- 当前 Android 15 设备（Poweramp `build-1039-bundle-play`）：安装本次构建 APK 后第三方皮肤列表正常显示 5 个条目及独立描述（仍有 unverified 标记与 48h 说明）。
- 皮肤扫描相关反编译定位：`com/maxmpz/audioplayer/preference/ThirdPartySkinsPreferenceCategory.java`、`BaseSkinsPreferenceCategory.java`、`p000/r0.java`（`k()`、`m2370()`、`C()`）、`com/maxmpz/audioplayer/plugin/SkinInfo.java`。
