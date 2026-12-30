# DashCove

**[下载 Harbor Glass 银色轿车版](https://github.com/chengboonrong/dashcove/releases/download/harbor-glass-v0.1.0/DashCove-Harbor-Glass.apk)** · [构建与操作说明](docs/HARBOR-GLASS.md)

Harbor Glass 支持 Android 8 及以上，可与 Cockpit 和 Lite 共存。银色轿车版与 Ativa 版共用包名和设置，可直接覆盖安装。

[项目主页](https://chengboonrong.github.io/dashcove/) · [观看介绍视频](https://chengboonrong.github.io/dashcove/media/dashcove.mp4)

Cockpit · [is.gd/dashcove](https://is.gd/dashcove)　 Lite · [is.gd/dashlite](https://is.gd/dashlite)

轻量、离线的 Android 车机桌面。用浏览器或编程助手设计自己的日间与夜间界面。

[下载源码 ZIP](https://github.com/chengboonrong/dashcove/archive/refs/heads/main.zip) · [定制指南](docs/CUSTOMIZE.md)

[English](README.md) · 简体中文

## 下载安装

[从 GitHub 下载签名 APK](https://github.com/chengboonrong/dashcove/releases/latest)。支持 Android 8.0 及以上。推荐 Cockpit（极简座舱），使用银色无品牌轿车。Lite（极简车载桌面）提供更简洁的布局。停车后安装，先保留原车默认桌面。

| Cockpit · 极简座舱 | Lite · 极简车载桌面 |
| --- | --- |
| ![Cockpit](docs/previews/Cockpit-1280x720-day.png) | ![Lite](docs/previews/Lite-1280x720-day.png) |

## 自定义主题

| 主题 | 日间 | 夜间 |
| --- | --- | --- |
| Harbor | ![Harbor day](docs/previews/harbor-day.png) | ![Harbor night](docs/previews/harbor-night.png) |
| Grove | ![Grove day](docs/previews/grove-day.png) | ![Grove night](docs/previews/grove-night.png) |
| Ember | ![Ember day](docs/previews/ember-day.png) | ![Ember night](docs/previews/ember-night.png) |

Android 10 模拟器截图。车灯联动取决于车机固件。

**先预览**　解压后用浏览器打开 Studio.html，选择配色、左右布局、文字和本地图片。保存 my.json，放入项目的 private 文件夹，图片放在同一目录。预览无需安装 Android SDK。

**用 AI 助手定制**　让编程助手打开本项目，直接发送以下内容。

> 请先阅读 AGENTS.md，用中文一次问清我的屏幕尺寸、喜欢的风格、快捷键位置和车型图片。帮我创建 private/my.json，展示白天和夜间预览，等我确认后再编译。

使用 JDK 17、Android SDK 34 和 Python 3.9 以上版本，运行 `python3 tools/cockpit.py build private/my.json` 即可构建个人版。界面修改需要重新构建 APK。车机上无需 AI，也不需要联网。详见[定制指南](docs/CUSTOMIZE.md)。

面向横屏车机的 [CleanDash](https://github.com/donnyyu/CleanDash/tree/31098ff1d9d3f15041b8857eef15279d10216c2d) 独立版本。建议先试 **极简座舱**。两个安装包共享功能，包名不同，可以与原版 CleanDash 和车机自带桌面共存。只需安装喜欢的一个。

| 安装包 | 主界面 | 包名 |
| --- | --- | --- |
| 极简座舱 · cockpit | 静态路网、山景插画、收音机刻度、全宽底栏 | `io.github.chengboonrong.dashcove.cockpit` |
| 极简车载桌面 · release | 左侧大时钟与工具栏，右侧两块纯色按键，夜间带橙色标记 | `io.github.chengboonrong.dashcove` |

## 使用

- 轻触 **CarPlay**、**收音机**、**音效**、**设置** 打开车机已安装的应用。自动匹配失败时会列出候选项，点选即可绑定并打开。长按这四个入口中的任意一个可以单独改绑，例如选择 TLink 或 SpeedPlay。选 **自动匹配** 可撤销该入口的改绑。
- 点 **应用** 才会加载应用网格与图标。点图标打开应用，长按进入系统应用信息页。第三方名称优先采用应用提供的简体中文，品牌和缺少翻译的名称可能保留原文。
- 最后一格显示切换的目标。点 **夜间** 或 **日间** 即可切换，长按进入暗屏。暗屏保留微光时钟，轻触屏幕任意处恢复。暗屏只改变显示内容，背光由车机控制。
- 进入 **应用 → 桌面设置** 或长按时钟可选择 **自动（跟随车灯或系统）**、日间、夜间、设为默认桌面或重置应用关联。首次使用为自动。车灯联动依赖固件，手动选择会保存。
- 路网、车和波形均为静态装饰，无导航、车况或音频含义。桌面负责打开已有应用，CarPlay 协议、地图和调频功能由相应应用及车机提供。

## USB 上车验收

停车并确保车辆不会移动后再操作。先保留车机原桌面和现有 CleanDash。

1. 把选定的 APK 拷入 U 盘，在车机文件管理器安装。从应用列表启动，确认界面完整，顶栏常驻时文字和按键可见。
2. 试用时保留原厂默认桌面。日后如需改为默认桌面，长按时钟，点 **设为默认桌面**，在系统界面选择要试的版本。测试电容 Home 键。要恢复时，在系统设置的默认应用中选回原桌面。固件锁定时保留普通应用方式。
3. 在安全停车条件下踩住制动，测试挂 R 挡后原车倒车画面能否接管，退出 R 挡后能否正常回到桌面。
4. 逐项检查 CarPlay、收音机、音效、设置、应用。长按测试改绑并确认返回正常。
5. 测试日夜切换、自动跟灯、长按暗屏和轻触恢复。ACC 休眠再唤醒，检查时间、手动主题、应用关联和 Home 选择。

## 构建与验收

使用 JDK 17、Android SDK 34 和项目内的 Gradle wrapper。设置 `ANDROID_HOME`，或在本地 `local.properties` 中指定 `sdk.dir`。

```sh
./gradlew testReleaseUnitTest lintRelease assembleRelease
./gradlew testCockpitUnitTest lintCockpit assembleCockpit
```

产物位于 `app/build/outputs/apk/release/app-release.apk` 和 `app/build/outputs/apk/cockpit/app-cockpit.apk`。两个构建均启用 R8 和资源压缩。使用本机 Android 调试证书签署，仅用于本地试装。覆盖安装需要相同签名。

最低 Android 8.0（API 26），目标 API 34。仅使用 Java、平台 View 和 XML。无第三方运行库、联网权限、通知读取、常驻服务或轮询时钟。详见[性能预算与选型](docs/TS7.md)、[版权说明](NOTICE.md)及 [MIT 许可](LICENSE)。
