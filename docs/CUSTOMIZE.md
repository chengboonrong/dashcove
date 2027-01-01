# Design your own Cockpit

You can sketch a dashboard without an Android SDK, cloud service or account. The editor is a single local file. An AI coding assistant with folder access can do the same work by editing a profile.

## Start with an agent

Open this project in a coding assistant and paste the following.

> Read AGENTS.md and help me design my dashboard. Ask me about my screen, favorite colors and artwork in one message. Suggest a starting look. Save my choices in a private profile and show me a preview before building.

Or be specific.

> My screen is 1024 × 600. Start with Grove. Keep the cards on the right, use a mint accent at night, set the dock to 76 dp and call the top shortcut TLink, with the subtitle Phone link. Keep the landscape until I give you my car image. Show me both themes.

To revise a design, say “Keep my current profile. Make a second version with the cards on the left and sharper corners. Show me both.” For an existing APK, ask for its source profile and matching artwork. The installed APK cannot import a JSON file.

## Start visually

Open **Studio.html** from the extracted folder in a modern browser. On GitHub, download the project first. Choose Harbor, Grove or Ember. Switch the preview size and day/night mode, then adjust controls. The left/right switch moves the shortcut column. The dock order stays fixed. The labels panel changes the app name and Home labels only. Studio shows the stock labels in Simplified Chinese. Unchanged labels follow the launcher language. Custom labels stay as entered in every language. If you rename the main tile, change its subtitle too, because the stock one, 或 Android Auto, means “or Android Auto”. Profiles saved before 0.3.1 may still contain 极简座舱 and 手机互联, the stock labels of that time. Those count as unchanged too. The clock uses a sample time.

Save before choosing a different preset. **Save profile** downloads my.json. Put it in a folder named private inside this project. Keep your image beside it. The JSON stores a filename only. Opening an exported JSON in the browser requires selecting the image again. The agent can read both from disk. The preview contains embedded artwork when generated from a personal file. Treat it as private too.

## Commands for an agent or developer

From the starter directory, use Python 3.9 or later. On Windows use `py -3` in place of `python3`. No pip packages are required.

```sh
python3 tools/cockpit.py init
python3 tools/cockpit.py check private/my.json
python3 tools/cockpit.py preview private/my.json
```

Skip init when using an exported file. Open the printed HTML path. The browser sketch uses the Android vector paths and approximate type sizes. Android chooses the final font, wrapping and insets. Edits in the browser need to be saved to JSON before building. For a named alternative use `python3 tools/cockpit.py init private/second.json` or copy an existing profile.

| Field | Accepted input | Result |
| --- | --- | --- |
| version | 1 | Profile format |
| cards | left or right | Primary shortcut position |
| clockWidth | 40–48 | Clock and street panel width in percent |
| dockHeight | 60–84 | Bottom row height in dp |
| cornerRadius | 0–32 | Raised shortcut corners in dp |
| day, night | Six #RRGGBB colors each | accent, floor, card, radio, dock and decorative route |
| labels | See profiles/harbor.json | App name, main label, subtitle, radio, sound, settings, apps, day and night |
| artwork | null or local filename | Default landscape or a PNG or WebP beside the JSON |

Use short letters, numbers, spaces and simple punctuation. All fields are required. Validation checks known foreground colors against backgrounds in both modes, with 4.5 for primary text and 3 for accents. The checks cannot predict glare, OEM bars or every font. Use a short simple filename such as car.webp with no directories. The image must be at most 180,000 bytes and 1024 × 512 pixels. A transparent 512 × 256 asset is a good starting point. The tool reads image dimensions. Android performs the final decode. Avoid private photos with location metadata. A browser preview never uploads your image.

## Build the chosen design

Use JDK 17, Android platform 34 and build tools 34.0.0. Set ANDROID_HOME or use an untracked local.properties. Gradle downloads its normal dependencies on the first build.

```sh
python3 tools/cockpit.py doctor
python3 tools/cockpit.py build private/my.json
```

The build stages resources under .studio, runs the Cockpit unit tests and lint, then produces a locally signed, optimized APK. Use the exact path printed by the command. Each design gets a separate output directory. The package is `io.github.chengboonrong.dashcove.cockpit`, the same as the released Cockpit, but signed with your own local key. Android therefore refuses to install it over the released Cockpit, and the other way round. To switch, uninstall the Cockpit on the unit yourself first. That erases its saved shortcuts, theme and language. If it was your Home, choose Set as Home again. Installing another profile updates your own build when the signing key matches. Back up profiles and artwork together. To revert a design, build the earlier JSON with the same key. The original project templates stay intact.

The launcher remains a standalone Android app. An agent is optional at design time. No AI service is added to the car. The default Home and all OEM functions stay under the owner's control. Check the [parked trial guide](../README.md) before using the APK.
