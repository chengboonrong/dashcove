# DashCove

[Visit DashCove](https://chengboonrong.github.io/dashcove/) · [Watch the 24-second intro](https://chengboonrong.github.io/dashcove/media/dashcove.mp4?v=031)

An offline Android launcher for car head units. Compare three layouts, then download a signed APK or build your own.

[Source ZIP](https://github.com/chengboonrong/dashcove/archive/refs/tags/v0.3.1.zip) · [Customize Cockpit](docs/CUSTOMIZE.md) · [Build](#build-the-stock-variants)

English · [简体中文及上车检查清单](README.zh-CN.md)

## Install on a head unit

**English, Simplified Chinese and Traditional Chinese are built in.** The launcher follows Android by default. Hold the clock → **Language / 语言** → **English**, **简体中文** or **繁體中文**. Your choice stays on this device. DashCove Check has a Language button at the top.

Install while parked and keep the factory Home selected during testing. To keep your settings, install the matching APK over your current version. The links below always download the newest version. These three launchers support Android 8.0+.

| Download | Day | Night |
| --- | --- | --- |
| **[Harbor Glass APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Harbor-Glass.apk)**<br>[is.gd/dcglass](https://is.gd/dcglass) | ![Harbor Glass day](docs/previews/Glass-1280x720-day-en.png) | ![Harbor Glass night](docs/previews/Glass-1280x720-night-en.png) |
| **[Cockpit APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Cockpit.apk)**<br>[is.gd/dccockpit](https://is.gd/dccockpit) | ![Cockpit day](docs/previews/Cockpit-1280x720-day-en.png) | ![Cockpit night](docs/previews/Cockpit-1280x720-night-en.png) |
| **[Lite APK](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Lite.apk)**<br>[is.gd/dclite](https://is.gd/dclite) | ![Lite day](docs/previews/Lite-1280x720-day-en.png) | ![Lite night](docs/previews/Lite-1280x720-night-en.png) |

| More downloads | Short link | Android |
| --- | --- | --- |
| [Harbor Glass Ativa](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Harbor-Glass-Ativa.apk) | [is.gd/dcativa](https://is.gd/dcativa) | 8+ |
| [Portable Silver](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Cockpit-Portable.apk) | [is.gd/dcport](https://is.gd/dcport) | 9+ |
| [Portable Ativa](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Ativa-Portable.apk) | [is.gd/dcporta](https://is.gd/dcporta) | 9+ |
| [DashCove Check](https://github.com/chengboonrong/dashcove/releases/latest/download/DashCove-Check.apk) | [is.gd/dccheck](https://is.gd/dccheck) | 6+ |

Silver and Ativa share one package per layout. Installing one over the other changes the car and keeps your shortcuts. Portable (Android 9+) is for users of the earlier test-signed preview. Check (Android 6+) reports the head unit’s capabilities. [Release notes and checksums](https://github.com/chengboonrong/dashcove/releases/latest) · [Old releases](https://github.com/chengboonrong/dashcove/releases) (Chinese only before 0.3.0)

**Find it in the app list.** Look for Harbor Glass, DashCove Cockpit, DashCove Lite, DashCove Portable or DashCove Check. Android names apps in the head unit’s own language, so a unit set to Simplified Chinese shows Cockpit as DashCove 极简座舱, Lite as DashCove 极简桌面 and Check as DashCove 检测. In Traditional Chinese they are DashCove 極簡座艙, DashCove 極簡桌面 and DashCove 檢測.

**Updating from a version before 0.3.0?** Those were always in Chinese. Now the launcher follows Android, so a unit set to English changes to English. To get Chinese back, choose it under **Language / 语言**.

## CarPlay and Android Auto

The CarPlay card opens the CarPlay or Android Auto app that is already on your head unit, such as ZLink, TLink, Car Link, SpeedPlay or AutoKit. DashCove can’t add CarPlay or Android Auto to a unit that lacks it, and it doesn’t appear inside either one.

- If your unit has separate CarPlay and Android Auto icons, the first tap asks which one to open and remembers your answer. Hold the card to change it.
- Some units only mirror an Android phone. Check that yours supports Android Auto itself.
- Google says most Android Auto features won’t work outside its [supported countries](https://support.google.com/androidauto/answer/6348019?hl=en).

## Customize the dashboard

Studio edits **Cockpit** profiles. Harbor, Grove and Ember are Cockpit themes. Harbor Glass has its own [artwork and build guide](docs/HARBOR-GLASS.md).

| Theme | Day | Night |
| --- | --- | --- |
| Harbor | ![Harbor day](docs/previews/harbor-day-en.png) | ![Harbor night](docs/previews/harbor-night-en.png) |
| Grove | ![Grove day](docs/previews/grove-day-en.png) | ![Grove night](docs/previews/grove-night-en.png) |
| Ember | ![Ember day](docs/previews/ember-day-en.png) | ![Ember night](docs/previews/ember-night-en.png) |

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
| Cockpit · cockpit | Illustrated streets, a radio dial and a full-width dock | `io.github.chengboonrong.dashcove.cockpit` |
| Lite · release | Oversized clock and utility keys on the left, flat tiles on the right | `io.github.chengboonrong.dashcove` |

## Controls

Tap CarPlay, Radio, EQ or Settings to open an installed app. If nothing matches, choose an app from the list to save and launch it. Hold a tile to change its app without opening it. A filled circle marks the saved app. Tap **Choose for me** to clear it. Apps opens the grid on demand. Tap an app to launch it or hold to open its system info. The grid uses each app’s translation for your chosen language when available.

**Harbor Glass** adds Navigation and Music to the assignable shortcuts. Tap the car for CarPlay or Android Auto, or the dial for radio. The dock and cards share the same assignments.

Tap the day/night key to switch modes. Hold it, or tap **Dim** in Harbor Glass, to dim the screen. Everything turns black except a faint clock. Tap anywhere to return. The backlight stays on because the head unit controls it.

Hold the clock, or open Apps → Home settings, for Auto (headlights or system), Day, Night, Language / 语言, Set as Home and Reset shortcuts. Manual choices persist. Automatic mode is the initial default and depends on firmware support.

Roads, radio dials and waveforms are decorative. CarPlay, Android Auto, navigation and radio depend on existing apps and hardware. There is no location, media access, telemetry, network permission, notification listener or persistent service.

## USB test on a parked vehicle

1. Use the head unit's file manager to install one APK from USB. Open it as a normal app and check visibility with the OEM status bar. Keep the stock launcher installed.
2. Leave factory Home selected during the trial. Check that the hardware Home button returns there. If you later opt in, hold the clock and choose Set as Home. Restore the factory launcher under Android default apps.
3. With the vehicle secured and the brake held, check reverse camera takeover and return when leaving reverse.
4. Check CarPlay or Android Auto, radio, EQ, settings and the app grid. In Harbor Glass, also test navigation and music. Hold a tile and give it another app.
5. Check manual and automatic themes, dimming and tap-to-wake. Verify time, shortcuts, Home and manual mode after ACC sleep and wake.

## Build a custom profile

With JDK 17 and Android SDK 34 available, run the following from this directory. Replace the example path with private/my.json for your saved design.

```sh
python3 tools/cockpit.py check profiles/grove.json
python3 tools/cockpit.py build profiles/grove.json
```

## Build the stock variants

Use JDK 17, Android SDK 34 and the included Gradle wrapper. Set `ANDROID_HOME` or specify `sdk.dir` in an untracked `local.properties`.

### Lite & Cockpit

```sh
./gradlew :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease
./gradlew testCockpitUnitTest lintCockpit assembleCockpit
```

Both variants use release shrinking. Outputs are `app/build/outputs/apk/release/app-release.apk` and `app/build/outputs/apk/cockpit/app-cockpit.apk`. For local testing Gradle uses the local Android debug certificate for test installation. Updates need the same signing certificate.

### Harbor Glass, Portable and Check

Build from the same source folder. The illustrated builds default to the silver sedan. See the [artwork guide](docs/HARBOR-GLASS.md) to use a private WebP.

```sh
./gradlew testGlassUnitTest lintGlass assembleGlass
./gradlew testPortableUnitTest lintPortable assemblePortable
./gradlew :checker:testReleaseUnitTest :checker:lintRelease :checker:assembleRelease
```

Sign these three unsigned builds before installing. See [signing and update notes](docs/RELEASE.md).

See [release criteria and implementation choices](docs/TS7.md), [notices](NOTICE.md) and the [MIT license](LICENSE).
