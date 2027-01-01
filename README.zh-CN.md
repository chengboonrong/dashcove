# DashCove

[项目主页](https://chengboonrong.github.io/dashcove/)（英文） · [观看介绍视频](https://chengboonrong.github.io/dashcove/media/dashcove.mp4?v=031)（英文界面）

轻量、离线的 Android 车机桌面。对比三种布局，直接下载签名 APK，或自行构建。

[下载源码](https://github.com/chengboonrong/dashcove/archive/refs/tags/v0.3.1.zip) · [定制 Cockpit](docs/CUSTOMIZE.md)（英文） · [构建](#构建与验收)

[English](README.md) · 简体中文

## 下载安装

**内置简体中文、繁体中文和英语，默认跟随系统。** 长按时钟 → **语言 / Language** → 选择 **简体中文**、**繁體中文** 或 **English**。重启后保留选择。检测工具请点顶部语言按钮。

请停车后安装，试用时保留原厂默认桌面。升级时选择对应的 APK 直接覆盖安装，即可保留已有设置。下方链接始终下载最新版本。这三个桌面版本支持 Android 8.0 及以上。

| 下载 | 日间 | 夜间 |
| --- | --- | --- |
| **[Harbor Glass APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Harbor-Glass.apk)**<br>[is.gd/dcglass](https://is.gd/dcglass) | ![Harbor Glass 日间](docs/previews/Glass-1280x720-day.png) | ![Harbor Glass 夜间](docs/previews/Glass-1280x720-night.png) |
| **[Cockpit APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Cockpit.apk)**<br>[is.gd/dccockpit](https://is.gd/dccockpit) | ![Cockpit 日间](docs/previews/Cockpit-1280x720-day.png) | ![Cockpit 夜间](docs/previews/Cockpit-1280x720-night.png) |
| **[Lite APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Lite.apk)**<br>[is.gd/dclite](https://is.gd/dclite) | ![Lite 日间](docs/previews/Lite-1280x720-day.png) | ![Lite 夜间](docs/previews/Lite-1280x720-night.png) |

| 其他下载 | 车机短网址 | Android |
| --- | --- | --- |
| [Harbor Glass Ativa 版](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Harbor-Glass-Ativa.apk) | [is.gd/dcativa](https://is.gd/dcativa) | 8+ |
| [Portable 银色轿车版](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Cockpit-Portable.apk) | [is.gd/dcport](https://is.gd/dcport) | 9+ |
| [Portable Ativa 版](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Ativa-Portable.apk) | [is.gd/dcporta](https://is.gd/dcporta) | 9+ |
| [DashCove 检测工具](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Check.apk) | [is.gd/dccheck](https://is.gd/dccheck) | 6+ |

同一布局的银色轿车版和 Ativa 版共用包名，直接覆盖安装会更换车辆图片，并保留快捷键。Portable（Android 9 及以上）沿用旧预览版测试签名，供原用户升级。检测工具支持 Android 6 及以上。[版本说明与校验值](https://github.com/chengboonrong/dashcove/releases/latest) · [旧版下载](https://github.com/chengboonrong/dashcove/releases)（0.3.0 之前的版本只有中文）

**在应用列表中查找**　应用名称跟随车机系统语言。系统为简体中文时，请找 **Harbor Glass**、**DashCove 极简座舱**（Cockpit）、**DashCove 极简桌面**（Lite）、**DashCove Portable** 或 **DashCove 检测**。系统为繁体中文时，Cockpit、Lite 和检测工具分别显示为 **DashCove 極簡座艙**、**DashCove 極簡桌面** 和 **DashCove 檢測**。系统为英文时，Cockpit、Lite 和检测工具分别显示为 **DashCove Cockpit**、**DashCove Lite** 和 **DashCove Check**。

**从 0.3.0 之前的版本升级？** 旧版固定显示中文，新版默认跟随系统，因此系统为英文的车机会变成英文界面。在 **Language / 语言** 中选择 **简体中文** 即可改回。

## CarPlay 与 Android Auto

CarPlay 卡片会打开车机上已有的手机互联应用，例如 ZLink、TLink、Car Link、SpeedPlay 或 AutoKit。DashCove 无法为不支持的车机添加 CarPlay 或 Android Auto，也不会出现在它们的界面里。

- 如果车机把 CarPlay 和 Android Auto 分成两个图标，第一次点按时会询问要打开哪一个，并记住你的选择。长按卡片可以更改。
- 有些车机只能投屏 Android 手机，请先确认车机本身支持 Android Auto。
- Google 说明，在[支持的国家和地区](https://support.google.com/androidauto/answer/6348019?hl=en)（英文）以外，Android Auto 的大部分功能无法使用。

## 自定义主题

Studio 用于定制 **Cockpit**，下方的 Harbor、Grove 和 Ember 都是 Cockpit 主题。Harbor Glass 是独立版本，另有[车辆图片与构建指南](docs/HARBOR-GLASS.md)（英文）。

| 主题 | 日间 | 夜间 |
| --- | --- | --- |
| Harbor | ![Harbor day](docs/previews/harbor-day.png) | ![Harbor night](docs/previews/harbor-night.png) |
| Grove | ![Grove day](docs/previews/grove-day.png) | ![Grove night](docs/previews/grove-night.png) |
| Ember | ![Ember day](docs/previews/ember-day.png) | ![Ember night](docs/previews/ember-night.png) |

Android 10 模拟器截图。车灯联动取决于车机固件。

**先预览**　解压后用浏览器打开 Studio.html，选择配色、左右布局、文字和本地图片。保存 my.json，放入项目的 private 文件夹，图片放在同一目录。预览无需安装 Android SDK。

**用 AI 助手定制**　让编程助手打开本项目，直接发送以下内容。

> 请先阅读 AGENTS.md，用中文一次问清我的屏幕尺寸、喜欢的风格、快捷键位置和车型图片。帮我创建 private/my.json，展示白天和夜间预览，等我确认后再编译。

使用 JDK 17、Android SDK 34 和 Python 3.9 以上版本，运行 `python3 tools/cockpit.py build private/my.json` 即可构建个人版。界面修改需要重新构建 APK。车机上无需 AI，也不需要联网。详见[定制指南](docs/CUSTOMIZE.md)（英文）。

## 版本对比

DashCove 基于 [CleanDash](https://github.com/donnyyu/CleanDash/tree/31098ff1d9d3f15041b8857eef15279d10216c2d)，适用于横屏车机。三种布局各自保存设置，均可与原版 CleanDash 和车机自带桌面共存。

| 安装包 | 主界面 | 包名 |
| --- | --- | --- |
| Harbor Glass · glass | 静态路网、银色轿车、收音机表盘和悬浮底栏 | `io.github.chengboonrong.dashcove.glass` |
| Cockpit · cockpit | 静态路网、收音机刻度、全宽底栏 | `io.github.chengboonrong.dashcove.cockpit` |
| Lite · release | 左侧大时钟与工具栏，右侧两块纯色按键，夜间带橙色标记 | `io.github.chengboonrong.dashcove` |

## 使用

- 轻触 **CarPlay**、**收音机**、**音效**、**设置** 打开车机已安装的应用。自动匹配失败时会列出候选项，点选即可绑定并打开。长按任意入口可以单独改绑，例如换成另一款收音机应用。选 **自动匹配** 可撤销该入口的改绑。
- **Harbor Glass** 还可绑定 **导航** 和 **音乐**。点车辆打开 CarPlay 或 Android Auto，点表盘打开收音机。底栏与卡片共用应用绑定。
- 点 **应用** 才会加载应用网格与图标。点图标打开应用，长按进入系统应用信息页。第三方应用名称优先采用与桌面语言匹配的翻译，品牌和缺少翻译的名称可能保留原文。
- 点 **夜间** 或 **日间** 即可切换，长按进入暗屏。Harbor Glass 也可以点 **暗屏**。暗屏保留微光时钟，轻触屏幕任意处恢复。暗屏只改变显示内容，背光由车机控制。
- 进入 **应用 → 桌面设置** 或长按时钟可选择 **自动（跟随车灯或系统）**、日间、夜间、语言、设为默认桌面或重置快捷键。首次使用为自动。车灯联动依赖固件，手动选择会保存。
- 路网、车和波形均为静态装饰，无导航、车况或音频含义。桌面负责打开已有应用，CarPlay、Android Auto、地图和调频功能由相应应用及车机提供。

## USB 上车验收

停车并确保车辆不会移动后再操作。先保留车机原桌面和现有 CleanDash。

1. 把选定的 APK 拷入 U 盘，在车机文件管理器安装。从应用列表启动，确认界面完整，顶栏常驻时文字和按键可见。
2. 试用时保留原厂默认桌面，按车机的 Home 键应回到原厂桌面。日后如需改为默认桌面，长按时钟，点 **设为默认桌面**，在系统界面选择要试的版本，再按 Home 键确认会回到 DashCove。要恢复时，在系统设置的默认应用中选回原桌面。如果固件不允许更换默认桌面，就继续把它当普通应用使用。
3. 在安全停车条件下踩住制动，测试挂 R 挡后原车倒车画面能否接管，退出 R 挡后能否正常回到桌面。
4. 逐项检查 CarPlay 或 Android Auto、收音机、音效、设置、应用。Harbor Glass 还需测试导航和音乐。长按测试改绑并确认返回正常。
5. 测试日夜切换、自动跟灯、长按暗屏和轻触恢复。ACC 休眠再唤醒，检查时间、手动主题、快捷键和默认桌面。

## 构建与验收

使用 JDK 17、Android SDK 34 和项目内的 Gradle wrapper。设置 `ANDROID_HOME`，或在本地 `local.properties` 中指定 `sdk.dir`。

### Lite & Cockpit

```sh
./gradlew :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease
./gradlew testCockpitUnitTest lintCockpit assembleCockpit
```

产物位于 `app/build/outputs/apk/release/app-release.apk` 和 `app/build/outputs/apk/cockpit/app-cockpit.apk`。两个构建均启用 R8 和资源压缩。使用本机 Android 调试证书签署，仅用于本地试装。覆盖安装需要相同签名。

### Harbor Glass、Portable 和检测工具

在相同源码目录下运行以下命令。车辆图片默认为银色轿车，也可按[图片指南](docs/HARBOR-GLASS.md)（英文）替换成本地 WebP。

```sh
./gradlew testGlassUnitTest lintGlass assembleGlass
./gradlew testPortableUnitTest lintPortable assemblePortable
./gradlew :checker:testReleaseUnitTest :checker:lintRelease :checker:assembleRelease
```

这三个构建产物需要签名后才能安装，详见[签名与更新说明](docs/RELEASE.md)（英文）。

目标 API 34。仅使用 Java、平台 View 和 XML。无第三方运行库、联网权限、通知读取、常驻服务或轮询时钟。详见[性能预算与选型](docs/TS7.md)、[版权说明](NOTICE.md)及 [MIT 许可](LICENSE)，均为英文。
