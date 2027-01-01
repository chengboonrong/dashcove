# Working on the TS7 fork

[简体中文](CONTRIBUTING.zh-CN.md)

Use the [build, installation and recovery steps](README.md) and [release budgets](docs/TS7.md) for every build. Preserve the stock launcher, the explicit Home choice and compatibility with API 26. Keep Java, Android platform views, local XML resources and zero requested permissions.

- `Tiles.java` defines launch priority. Check changes against the installed head unit packages and the visibility queries in the manifest. Keep word matching tests in `KeywordsTest.java`.
- `MainActivity`, `HomeTheme`, `NightMode` and `ClockText` manage a single active layout, manual choice, light signals and minute updates. The clock uses the current timezone. The date follows the chosen language.
- The base layout is `app/src/main/res/layout/home.xml`. Cockpit replaces resources in `app/src/cockpit/res/`. Its tile backgrounds reserve space for their illustrations through `illustration_width`.
- Add new text to `values`, `values-zh` and `values-zh-rTW`. Then run `python3 -m unittest discover -s tests` from the project folder. It reports anything missing.
- `AppList`, `AppAdapter` and `AppDrawer` query apps and load visible icons on demand. Verify that leaving the grid releases its adapter and queued work.

For a visual change check 1024×600 and 1280×720, both themes, English, Simplified and Traditional Chinese, larger fonts and blackout. Check cold and repeated interactions in signed builds. Specify which results came from emulators and which came from the car.

Preserve the [MIT license](LICENSE) and update [notices](NOTICE.md) if adding licensed material.
