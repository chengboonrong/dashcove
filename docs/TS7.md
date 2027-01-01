# TS7 release criteria

The base is [CleanDash main at 31098ff](https://github.com/donnyyu/CleanDash/commit/31098ff1d9d3f15041b8857eef15279d10216c2d). This is newer than the upstream v0.2.0 tag. An unmodified local release build of that commit is 432,124 bytes. No particular upstream binary or firmware version is assumed to be installed in the car.

## Plan and limits set before implementation

Keep Gradle 8.9, AGP 8.5.2, Java 17, SDK levels 26/34 (28/34 for Portable), release shrinking and signing fallback, the keyword tests, vendor launch order, Home opt-in and Topway light signals. Change the application ID, manifest, activities, app list, home XML, themes and Chinese strings. Drop the notification service, player, old layouts, car pictures, fonts and unused graphics. Use the written geometry and four controls where the two illustrations differ.

| Whole launcher, release build | Limit | Check |
| --- | ---: | --- |
| Signed APK with all resources | < 300,000 bytes | File length, including signing blocks |
| Installed footprint | ≤ 2 MiB | Code, compiled artifacts, assets, private data and cache |
| Settled Home | ≤ 40 MiB PSS | Foreground and idle, including after repeated use |
| Peak across activities | ≤ 64 MiB PSS | Sample cold launch, picker, drawer, scrolling, theme switches and blackout |
| Retained growth | ≤ 3 MiB | Compare median settled Home PSS over the first and last five cycles after warm-up, inspect the trend for sustained growth |

The storage allowance covers Android's compiled code and filesystem overhead for a sub-300 kB app. The PSS budgets reserve at most about 4% of a possible 1 GiB device at rest and 6.25% during interaction. Run at least 20 cycles after warm-up, without a forced collection. Do not retain an app list on Home. The drawer has one icon worker, a queue of at most 48 pending loads and no process-wide icon cache. Cancel outstanding loads on close. Report observed sample maxima separately from guarantees about unseen spikes. Do not increase a budget to fit a measurement.

Check English, Simplified Chinese and Traditional Chinese at 1024×600 and 1280×720. Verify the language switch and persistence, a 24-hour minute clock, day/night geometry that stays fixed, a tap to exit blackout, working long-press choices and HOME opt-in. Check for zero requested permissions, services, network access, runtime dependencies, unexpected packaged bitmaps and polling timers. The Silver profile includes a single WebP car image. Run release unit tests, lint, signing checks and side-by-side install. Keep emulator evidence separate from TS7-only checks.

## Optional cockpit build

The later dashboard reference is an alternative interface. Apply every budget above separately to each package. The cockpit reuses the same Java code, signing, shrinking and Android integrations. A resource overlay supplies the static streets, illustrated car, radio and full-width dock. No route guidance, location, playback metadata, weather or car telemetry is inferred from artwork. No map engine, dynamic blur, polling, permissions or dependencies are added.

## Why keep Java and XML Views

[CleanDash 31098ff](https://github.com/donnyyu/CleanDash/blob/31098ff1d9d3f15041b8857eef15279d10216c2d/app/build.gradle) uses Java 17, minSdk 26, compile/target SDK 34, release shrinking and only a test dependency on JUnit. [Android XML Views](https://developer.android.com/develop/ui/views/layout/declaring-layout) let this fork reuse the [vendor app resolver](https://github.com/donnyyu/CleanDash/blob/31098ff1d9d3f15041b8857eef15279d10216c2d/app/src/main/java/io/github/donnyyu/cleandash/Tiles.java) without shipping an additional UI toolkit or native library.

[Rust supports Android ARMv7](https://doc.rust-lang.org/rustc/platform-support/android.html). Moving this launcher to Rust would add an NDK build, [ABI-specific binaries](https://developer.android.com/ndk/guides/abis) and a [JNI boundary](https://developer.android.com/ndk/guides/jni-tips) for Android UI and package calls. The workload offers no identified compute bottleneck to offset that maintenance. Kotlin with Views could reuse Java, but [Kotlin Gradle adds the standard library by default](https://kotlinlang.org/docs/gradle-configure-project.html#dependency-on-the-standard-library). [Compose adds AndroidX dependencies](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler). Both choices conflict with the Java-only brief.

No comparative memory saving is assumed. Measure the signed APK separately from [installed app and data bytes](https://developer.android.com/reference/android/app/usage/StorageStats) including cache once. Track [total proportional set size](https://developer.android.com/tools/dumpsys#meminfo) across all launcher processes at idle, during app selection and after repeated returns home.
