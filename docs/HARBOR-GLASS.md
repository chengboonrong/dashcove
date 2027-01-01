# Harbor Glass

Harbor Glass is a separate Android 8+ launcher in Java with platform Views. The application ID is `io.github.chengboonrong.dashcove.glass`. Lite and Cockpit keep their own settings, app IDs and artwork.

The stock build uses a fictional silver sedan. Silver and Ativa share the same application ID, so installing one over the other switches the artwork in place. Keep the installed app and its data when changing artwork.

## Build

Use the same JDK 17 and Android SDK 34 as the main project. Build with stock silver artwork using `./gradlew testGlassUnitTest lintGlass assembleGlass`. For a local custom build, put a transparent 2:1 WebP in the ignored private folder, e.g. `private/mycar.webp`. Use a filename containing only letters, numbers, underscores and hyphens before the extension. Aim for 512 × 256 and less than 100 kB. The name silver selects the stock image.

```sh
./gradlew -PglassArt=mycar testGlassUnitTest lintGlass assembleGlass
```

The output is `app/build/outputs/apk/glass/app-glass-unsigned.apk`. Sign the aligned APK with the Android SDK apksigner tool and keep the same key for updates. Your build has the same application ID as the released Harbor Glass but a different signature, so Android refuses to install it over the released one, and the other way round. To switch, uninstall the Harbor Glass on the unit yourself first. That erases its saved shortcuts, theme and language. If it was your Home, choose Set as Home again. Verify the final APK signature and file size. Never include signing credentials in the project. The Cockpit Studio profile editor applies only to Cockpit.

## Using the dashboard

- The clock uses the Android time zone. Long-press it and choose **Language / 语言** to follow Android or select English, Simplified Chinese or Traditional Chinese. The same menu lets you choose automatic, day or night mode, opt into Home, or reset shortcut choices.
- The map and radio dial are decorative. Use the navigation button to launch a map app and the dial to launch radio. The car opens the head unit’s CarPlay or Android Auto app. The music strip opens a player.
- Hold navigation, CarPlay, radio, music, EQ or settings to choose an installed app. The dock shares its bindings with the cards. A manual assignment saves without launching. An unresolved tap opens the chooser and launches the selection.
- Tap the theme key to override the current mode. Long-press it or tap **Dim** to dim the screen to a faint clock. Tap to wake.
- The dashboard background is drawn locally. It requires no map service, phone status, weather, station metadata, telemetry or new permissions.

## Verification

Check both dimensions, simulated light broadcasts, automatic mode, blackout and wake, all six assignments and the Home prompt. Follow the storage and PSS limits in TS7.md. Keep the stock launcher installed and selected while testing. Check OEM controls, reverse camera, radio audio, real headlights and ACC wake on a parked head unit before opting into Home.
