# DashCove

[Visit DashCove](https://chengboonrong.github.io/dashcove/) · [Watch the 24-second intro](https://chengboonrong.github.io/dashcove/media/dashcove.mp4?v=glass1)

An offline Android launcher for car head units. Compare three layouts, then download a signed APK or build your own.

[Cockpit & Lite source](https://github.com/chengboonrong/dashcove/archive/refs/heads/main.zip) · [Harbor Glass source](https://github.com/chengboonrong/dashcove/archive/refs/tags/harbor-glass-v0.1.0.zip) · [Customize Cockpit](docs/CUSTOMIZE.md) · [Build](#build-the-stock-variants)

English · [简体中文及上车检查清单](README.zh-CN.md)

## Install on a head unit

Choose an APK below or type the short link into your head unit’s browser. All three layouts use Simplified Chinese and require Android 8.0 or later. Install while parked and keep the factory Home selected during testing.

| Download | Day | Night |
| --- | --- | --- |
| **[Harbor Glass APK](https://github.com/chengboonrong/dashcove/releases/download/harbor-glass-v0.1.0/DashCove-Harbor-Glass.apk)**<br>Prerelease<br>[is.gd/dashglass](https://is.gd/dashglass) | ![Harbor Glass day](docs/previews/Glass-1280x720-day.png) | ![Harbor Glass night](docs/previews/Glass-1280x720-night.png) |
| **[Cockpit APK](https://github.com/chengboonrong/dashcove/releases/download/v0.1.0/DashCove-Cockpit-0.1.0.apk)**<br>[is.gd/dashcove](https://is.gd/dashcove) | ![Cockpit day](docs/previews/Cockpit-1280x720-day.png) | ![Cockpit night](docs/previews/Cockpit-1280x720-night.png) |
| **[Lite APK](https://github.com/chengboonrong/dashcove/releases/download/v0.1.0/DashCove-Lite-0.1.0.apk)**<br>[is.gd/dashlite](https://is.gd/dashlite) | ![Lite day](docs/previews/Lite-1280x720-day.png) | ![Lite night](docs/previews/Lite-1280x720-night.png) |

[Harbor Glass Silver](https://github.com/chengboonrong/dashcove/releases/tag/harbor-glass-v0.1.0) is a prerelease with a floating dock, a silver sedan and six app shortcuts. It installs alongside [Cockpit and Lite](https://github.com/chengboonrong/dashcove/releases/tag/v0.1.0), the stable editions. Choose Cockpit for a customizable dashboard or Lite for larger controls.

Already using [Harbor Glass Ativa](https://github.com/chengboonrong/dashcove/releases/tag/harbor-glass-ativa-v0.1.0)? Install Silver over it to switch the car artwork and keep your shortcuts. Both use the same app ID.

## Customize the dashboard

Studio edits **Cockpit** profiles. Harbor, Grove and Ember are Cockpit themes. Harbor Glass has its own [artwork and build guide](https://github.com/chengboonrong/dashcove/blob/harbor-glass-v0.1.0/docs/HARBOR-GLASS.md).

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

The design is compiled into the APK. The launcher runs offline without AI. A new visual profile requires a rebuild.

## Android launcher

A landscape launcher for Android head units, based on [CleanDash main at 31098ff](https://github.com/donnyyu/CleanDash/tree/31098ff1d9d3f15041b8857eef15279d10216c2d). Android 8.0 or newer, minSdk 26, targetSdk 34. Each layout keeps its own settings and can coexist with stock Home and upstream CleanDash.

| Build | Home screen | Application ID |
| --- | --- | --- |
| Harbor Glass · glass | Illustrated streets, a silver sedan, an FM dial and a floating dock | `io.github.chengboonrong.dashcove.glass` |
| Cockpit · 极简座舱 | Illustrated streets, a radio dial and a full-width dock | `io.github.chengboonrong.dashcove.cockpit` |
| Lite · 极简车载桌面 · release | Oversized clock and utility keys on the left, flat tiles on the right | `io.github.chengboonrong.dashcove` |

## Controls

Tap CarPlay, 收音机 (radio), 音效 (EQ) or 设置 (settings) to open an installed app. If matching fails, select an app to save and launch it. Hold a tile to change the binding without opening the app. The selected radio button shows the saved choice. Choose 自动匹配 to clear that binding. 应用 opens the grid on demand. Tap an app to launch it or hold to open its system info. App names use their own Chinese translations when available.

**Harbor Glass** adds 导航 (navigation) and 音乐 (music) to the assignable shortcuts. Tap the car for CarPlay or the dial for radio. The dock and cards share the same assignments.

Tap the day/night key to switch modes. Hold it for blackout or tap 息屏 in Harbor Glass. Tap anywhere to return. Blackout changes the screen contents only. Open 应用 → 桌面设置 or hold the clock for the default Home request, automatic headlight or system mode, manual themes and binding reset. Manual choices persist. Automatic mode is the initial default and depends on firmware support.

Roads, radio dials and waveforms are decorative. CarPlay, navigation and radio functionality depend on existing apps and hardware. There is no location, media access, telemetry, network permission, notification listener or persistent service.

## USB test on a parked vehicle

1. Use the head unit's file manager to install one APK from USB. Open it as a normal app and check visibility with the OEM status bar. Keep the stock launcher installed.
2. Leave factory Home selected during the trial. Check that the hardware Home button returns there. If you later opt in, hold the clock and use 设为默认桌面. Restore the factory launcher under Android default apps.
3. With the vehicle secured and the brake held, check reverse camera takeover and return when leaving reverse.
4. Check CarPlay, radio, EQ, settings and the app grid. In Harbor Glass, also test navigation and music. Test a manual binding.
5. Check manual and automatic themes, blackout and tap-to-wake. Verify time, bindings, Home and manual mode after ACC sleep and wake.

## Build a custom profile

With JDK 17 and Android SDK 34 available, run the following from this directory. Replace the example path with private/my.json for your saved design.

```sh
python3 tools/cockpit.py check profiles/grove.json
python3 tools/cockpit.py build profiles/grove.json
```

## Build the stock variants

Use JDK 17, Android SDK 34 and the included Gradle wrapper. Set `ANDROID_HOME` or specify `sdk.dir` in an untracked `local.properties`.

### Lite & Cockpit (`main`)

```sh
./gradlew testReleaseUnitTest lintRelease assembleRelease
./gradlew testCockpitUnitTest lintCockpit assembleCockpit
```

Both variants use release shrinking. Outputs are `app/build/outputs/apk/release/app-release.apk` and `app/build/outputs/apk/cockpit/app-cockpit.apk`. For local testing Gradle uses the local Android debug certificate for test installation. Updates need the same signing certificate.

### Harbor Glass Silver

Download and extract the [Harbor Glass source ZIP](https://github.com/chengboonrong/dashcove/archive/refs/tags/harbor-glass-v0.1.0.zip). Run this command from the extracted folder with the same JDK and SDK.

```sh
./gradlew testGlassUnitTest lintGlass assembleGlass
```

Sign `app/build/outputs/apk/glass/app-glass-unsigned.apk` before installing. See the [Harbor Glass guide](https://github.com/chengboonrong/dashcove/blob/harbor-glass-v0.1.0/docs/HARBOR-GLASS.md) for signing and custom artwork.

See [release criteria and implementation choices](docs/TS7.md), [notices](NOTICE.md) and the [MIT license](LICENSE).
