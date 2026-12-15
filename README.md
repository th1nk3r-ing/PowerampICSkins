# Poweramp ICS Skins

Poweramp v3 皮肤 APK，一个 APK 内包含 5 个皮肤条目：ICS Blue / Purple / Green / Orange / White，还原旧版 Poweramp v2 ICS/Holo 深色风格并适配 Build 1039 的 v3 布局。

## 构建

```bash
export JAVA_HOME="/path/to/jdk17"
./gradlew app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

- 包名：`com.thinker.poweramp.v3.skins.ics`
- 编译时通过 `aapt2 -I reference/Poweramp-build-1039-resources.zip` 引用 Poweramp 资源，`stable-ids.txt` 在首次构建时生成并保持资源 ID 稳定。
- 要求 Android SDK 36（compileSdk 36 / targetSdk 35 / minSdk 21）。

## 安装与使用

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

1. 安装后桌面出现 “ICS Skins for Poweramp” 图标，打开可一键用指定皮肤启动 Poweramp。
2. 也可以在 Poweramp 设置 → 外观/皮肤 中直接选择 ICS Blue / ICS Purple / ICS Green / ICS Orange / ICS White。
3. 未做皮肤验证（`verification` 关闭），当前没有自定义选项页，5 个皮肤条目可直接切换。

## 目录

- `app/src/main/res/xml/skins.xml`：5 个 `<skin>` 条目（`targetBuild="1039"`、`allowNewPadding="true"`）
- `app/src/main/res/values/styles_ics.xml`：ICS 深色基线主题（继承 `com.maxmpz.audioplayer:style/ActivityTheme_Black`）及 5 个强调色主题
- `app/src/main/res/values/colors_ics.xml`：ICS/Holo 色板
- `app/src/main/res/color/ics_navbar_icons.xml`：导航栏图标状态色
- `app/src/main/java/com/thinker/poweramp/v3/skins/ics/SkinInfoActivity.java`：启动/切换皮肤的入口 Activity
- `reference/Poweramp-build-1039-resources.zip`：官方 Poweramp Skin SDK 资源包
- `docs/ics-palette.md`：旧皮肤色板与 v3 属性映射说明
- `scripts/extract_palette.py`：从旧 APK 提取配色的辅助脚本

## 后续真机验证

真机安装 Poweramp v3 后重点检查：主播放页配色与波形进度条、列表/分类页、导航栏高亮、菜单/设置/均衡器、5 个皮肤切换是否生效。
