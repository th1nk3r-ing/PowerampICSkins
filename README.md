# Poweramp ICS Skins

Poweramp v3 皮肤 APK，一个 APK 内包含 5 个皮肤条目：ICS Blue / Purple / Green / Orange / White，参考旧版 Poweramp v2 ICS/Holo 深色调色板并适配 Build 1039 的 v3 布局。当前处于配色与样式适配阶段，尚未完整移植旧皮肤素材（drawable、布局等），也尚未适配所有 v3 新增元素。

## 构建

```bash
export JAVA_HOME=/path/to/jdk17
./gradlew app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

- 包名：`com.thinker.poweramp.v3.skins.ics`
- 编译时通过 `aapt2 --package-id 0x80 -I reference/Poweramp-build-1039-resources.zip` 引用 Poweramp 资源。
- 资源 ID 稳定性：`app/stable-ids.txt` 由仓库管理；`app/build.gradle` 注册了 `sync<Variant>StableIds`（如 `syncDebugStableIds`），在 `process<Variant>Resources` 结束后自动把 aapt2 生成的 stable IDs 排序同步回 `app/stable-ids.txt`。资源处理任务在文件存在时通过 `--stable-ids` 传入该文件，因此 clean 构建也保持资源映射稳定；文件首次生成的内容即当前映射。
- 要求 Android SDK 36（compileSdk 36 / targetSdk 35 / minSdk 21）。

## 安装与使用

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

1. 安装后桌面出现 “ICS Skins for Poweramp” 图标，打开可一键用指定皮肤启动 Poweramp。
2. 5 个皮肤按钮会记住上次选择（保存在 `SharedPreferences`）；“Open Poweramp Theme Settings” 会使用上次选中的皮肤打开 Poweramp 的主题设置（首次尚未选择时默认 ICS Blue）。
3. 皮肤条目为 ICS Blue / ICS Purple / ICS Green / ICS Orange / ICS White，带独立描述，并包含默认勾选的 `more_buttons`（Pro Buttons，显示上一/下一分类与 ±10s 按钮）选项。
4. 第三方皮肤列表：旧版 Android 设备曾复现 Poweramp 设置 → 皮肤显示“没有找到第三方皮肤”；当前 Android 15 设备安装本次构建 APK 后，第三方皮肤列表已正常显示 5 个条目及独立描述（未验证标记仍存在）。旧设备待复测。
5. 签名与验证：当前为 debug 签名且未 allowlist，皮肤会显示 🚫 Unverified skin；未验证状态下皮肤选项不会持久化，首次选中 48 小时后会自动回退到内置黑主题。未启用 `verification` 握手不代表皮肤已通过验证；长期使用需准备 release keystore，并携带包名与签名证书 SHA-256 向 Poweramp 申请 allowlist。

## 目录

- `app/src/main/AndroidManifest.xml`：声明 launcher 与 `SKIN_MAIN` 入口、`API_COMMAND` queries、`com.maxmpz.PowerampSkins` meta-data（指向 `@xml/skins`）以及 `app_icon` / `app_icon_round`。
- `app/src/main/res/xml/skins.xml`：5 个 `<skin>` 条目（`targetBuild="1039"`、`allowNewPadding="true"`），引用 `strings.xml` 中的独立名称/描述，并带 `more_buttons` 选项（`overlapAttr="@com.maxmpz.audioplayer:attr/overlap_more_buttons"`，`checkedByDefault="true"`）。
- `app/src/main/res/values/styles_ics.xml`：ICS 深色基线主题 `ICS_Base`（继承 `com.maxmpz.audioplayer:style/ActivityTheme_Black`）、5 套强调色主题、自定义属性 `icsAccent` / `icsAccentPressed` / `icsAccentRipple`，以及平铺黑色 Milk 背景和 0dp 方角设置。
- `app/src/main/res/values/colors_ics.xml`：ICS/Holo 色板及 5 套 accent/pressed/ripple 颜色。
- `app/src/main/res/values/strings.xml`：应用名、作者、5 个皮肤名称与独立描述、Pro Buttons 选项文案。
- `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/`：各密度 `app_icon.png` 与 `app_icon_round.png`。
- `app/src/main/res/mipmap-anydpi-v26/`：`app_icon.xml`、`app_icon_round.xml` 自适应图标。
- `app/src/main/res/drawable-xxxhdpi/`：自适应图标前景 `app_icon_foreground.png` 与背景 `app_icon_background.png`。
- `app/src/main/java/com/thinker/poweramp/v3/skins/ics/SkinInfoActivity.java`：启动/切换皮肤与打开主题设置的入口 Activity，保存上次选择并处理系统栏 Insets。
- `app/build.gradle`：Poweramp 资源包引用、`--package-id 0x80`、`--stable-ids` 与 `sync<Variant>StableIds` 同步任务。
- `app/stable-ids.txt`：仓库管理的稳定资源 ID 映射，由构建任务自动同步回 `app/`。
- `reference/Poweramp-build-1039-resources.zip`：官方 Poweramp Skin SDK 资源包。
- `reference/apks/`：归档的 5 个旧皮肤 APK、Poweramp `build-1039-bundle-play` 主 APK（`poweramp_base.apk`）以及 APKMirror bundle 分片（`poweramp_bundle/`，可用 `adb install-multiple` 安装）。这些第三方 APK 仅作本地研究与兼容性参考，版权归原作者所有。
- `docs/ics-palette.md`：旧皮肤色板、最终 v3 属性映射与提取脚本说明。
- `docs/issues.md`：真机实测现象、问题清单与排查上下文记录。
- `scripts/extract_palette.py`：从旧皮肤 APK 提取配色的辅助脚本（依赖 Python 3 标准库与 Android SDK 的 `aapt2`，可用 `--apk-dir` / `--aapt2` 指定路径）。

## 真机验证现状

已测现象（旧版 Android 设备，Poweramp build-1039-bundle-play，debug APK）：
- 在皮肤 App 中点击 ICS Blue 可启动 Poweramp 并加载皮肤（logcat：`SkinnableThemeManager: Loading skin=.../base.apk`）。
- 主播放页上一首/下一首按钮消失。
- Poweramp 设置 → 皮肤 → 第三方皮肤页面显示“没有找到第三方皮肤”。
- 未 allowlist 时显示 🚫 Unverified skin，选项不持久化。

当前状态：
- 当前 Android 15 设备（Poweramp build-1039-bundle-play）安装本次构建 APK 后，第三方皮肤列表已正常显示 5 个条目及独立描述（未验证标记仍存在）；旧版 Android 设备待复测。

修复后待真机确认：
- 播放按钮改为白图标 + 白描边 + 黑底后，主播放页上一首/下一首按钮是否恢复。
- `more_buttons`（Pro Buttons）选项在皮肤设置中的显示与行为。
- `?icsAccent` 自定义属性机制在 5 套主题上是否分别正确生效（强调色随皮肤切换）。
- 旧版 Android 设备上的第三方皮肤扫描复测，以及主播放页配色与波形进度条、列表/分类页、导航栏高亮、菜单/设置/均衡器、5 个皮肤切换是否生效。
