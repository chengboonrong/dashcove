# DashCove

**[Download Harbor Glass · Silver](https://github.com/chengboonrong/dashcove/releases/download/harbor-glass-v0.1.0/DashCove-Harbor-Glass.apk)** · [Build and controls](docs/HARBOR-GLASS.md)

Harbor Glass adds a map backdrop, six configurable shortcuts and a floating dock. It installs alongside Cockpit and Lite on Android 8+. Silver and Ativa are interchangeable artwork choices for the same app.

[Visit DashCove](https://chengboonrong.github.io/dashcove/) · [Watch the 24-second intro](https://chengboonrong.github.io/dashcove/media/dashcove.mp4)

Cockpit · [is.gd/dashcove](https://is.gd/dashcove)　 Lite · [is.gd/dashlite](https://is.gd/dashlite)

An offline Android launcher for car head units. Design your dashboard in a browser or with a coding agent, then build a small APK that runs without a network connection.

[Download source ZIP](https://github.com/chengboonrong/dashcove/archive/refs/heads/main.zip) · [Customize](docs/CUSTOMIZE.md) · [Build](#build-the-stock-variants)

English · [简体中文及上车检查清单](README.zh-CN.md)

## Install on a head unit

[Download the signed APKs from GitHub Releases](https://github.com/chengboonrong/dashcove/releases/latest). Choose **Cockpit** for the silver car or **Lite** for larger controls. Both use Simplified Chinese and require Android 8.0 or later. Install while parked and keep the factory Home selected during testing.

| Cockpit · 极简座舱 | Lite · 极简车载桌面 |
| --- | --- |
| ![Cockpit](docs/previews/Cockpit-1280x720-day.png) | ![Lite](docs/previews/Lite-1280x720-day.png) |

## Customize the dashboard

| Theme | Day | Night |
| --- | --- | --- |
| Harbor | ![Harbor day](docs/previews/harbor-day.png) | ![Harbor night](docs/previews/harbor-night.png) |
| Grove | ![Grove day](docs/previews/grove-day.png) | ![Grove night](docs/previews/grove-night.png) |
| Ember | ![Ember day](docs/previews/ember-day.png) | ![Ember night](docs/previews/ember-night.png) |

Captured on an Android 10 emulator at 1280 × 720. Automatic headlight switching depends on the head unit’s firmware.

**Open Studio.html** in an extracted copy to try three themes, move the shortcuts, change colors and labels, or add your own artwork. No Android tools are needed to preview.

**Using an AI coding agent?** Open this folder in the agent and paste this request.

> Read AGENTS.md and help me customize Cockpit. Ask about my screen, preferred style and artwork. Create a private profile and show me day and night previews before building.

[Step-by-step guide](docs/CUSTOMIZE.md) · [Agent instructions](AGENTS.md) · [Before publishing](docs/RELEASE.md)

The design is compiled into the APK. The launcher runs offline without AI. A new visual profile requires a rebuild. The two bundled layouts use Simplified Chinese menus and dates.

## Android launcher

A landscape launcher for Android head units, based on [CleanDash main at 31098ff](https://github.com/donnyyu/CleanDash/tree/31098ff1d9d3f15041b8857eef15279d10216c2d). Android 8.0 or newer, minSdk 26, targetSdk 34. Install either build alongside stock Home and upstream CleanDash.

| Build | Home screen | Application ID |
| --- | --- | --- |
| Cockpit · 极简座舱 | Illustrated streets, a mountain sunrise, a radio dial and a full-width dock | `io.github.chengboonrong.dashcove.cockpit` |
| Release · 极简车载桌面 | Oversized clock and utility keys on the left, flat tiles on the right | `io.github.chengboonrong.dashcove` |

## Controls

Tap CarPlay, 收音机 (radio), 音效 (EQ) or 设置 (settings) to open an installed app. If matching fails, select an app to save and launch it. Hold a tile to change the binding without opening the app. The selected radio button shows the saved choice. Choose 自动匹配 to clear that binding. 应用 opens the grid on demand. Tap an app to launch it or hold to open its system info. App names use their own Chinese translations when available.

The last key shows the target mode. Tap to switch day/night, hold to enter blackout, then tap anywhere to return. Blackout changes the screen contents only. Open 应用 → 桌面设置 or hold the clock for the default Home request, automatic headlight or system mode, manual themes and binding reset. Manual choices persist. Automatic mode is the initial default and depends on firmware support.

The roads and wave are static XML illustrations. The starter includes a vector landscape. CarPlay, navigation and radio functionality depend on existing apps and hardware. There is no location, media access, telemetry, network permission, notification listener or persistent service.

## USB test on a parked vehicle

1. Use the head unit's file manager to install one APK from USB. Open it as a normal app and check visibility with the OEM status bar. Keep the stock launcher installed.
2. Leave factory Home selected during the trial. Check that the hardware Home button returns there. If you later opt in, hold the clock and use 设为默认桌面. Restore the factory launcher under Android default apps.
3. With the vehicle secured and the brake held, check reverse camera takeover and return when leaving reverse.
4. Check CarPlay, radio, EQ, settings and the app grid. Test a manual binding.
5. Check manual and automatic themes, blackout and tap-to-wake. Verify time, bindings, Home and manual mode after ACC sleep and wake.

## Build a custom profile

With JDK 17 and Android SDK 34 available, run the following from this directory. Replace the example path with private/my.json for your saved design.

```sh
python3 tools/cockpit.py check profiles/grove.json
python3 tools/cockpit.py build profiles/grove.json
```

## Build the stock variants

Use JDK 17, Android SDK 34 and the included Gradle wrapper. Set `ANDROID_HOME` or specify `sdk.dir` in an untracked `local.properties`.

```sh
./gradlew testReleaseUnitTest lintRelease assembleRelease
./gradlew testCockpitUnitTest lintCockpit assembleCockpit
```

Both variants use release shrinking. Outputs are `app/build/outputs/apk/release/app-release.apk` and `app/build/outputs/apk/cockpit/app-cockpit.apk`. For local testing Gradle uses the local Android debug certificate for test installation. Updates need the same signing certificate.

See [release criteria and implementation choices](docs/TS7.md), [notices](NOTICE.md) and the [MIT license](LICENSE).
