# DashCove releases

The public Cockpit APK uses the Harbor colors with the Silver profile. Build it with `python3 tools/cockpit.py build profiles/silver.json`. Use `./gradlew testReleaseUnitTest lintRelease assembleRelease` for Lite. The stock Cockpit layout and Studio presets keep the landscape.

Local Cockpit and Lite builds use a debug certificate. The maintainer signs the distributed Cockpit, Lite, Harbor Glass and checker APKs separately with the same private release key and verifies the sole signer with `apksigner verify --verbose --print-certs`. The certificate SHA-256 fingerprint, unchanged since v0.1.0, is `527fad1de356e37d17ab0699ca6963c81939c3752504aeeb15289f6965cc7e86`. Check published APKs against SHA256SUMS.txt. Locally signed builds cannot update the GitHub APKs in place.

## Harbor Glass, Portable and Check

Build the additional launchers with `./gradlew assembleGlass assemblePortable`. These use the included Silver artwork. For personal artwork, supply `-PglassArt=mycar` with a local `private/mycar.webp`. This property applies to both layouts. Build the compatibility checker with `./gradlew :checker:assembleRelease`. All three targets produce unsigned APKs.

The two legacy Portable updates retain the original test certificate for in-place updates. Its SHA-256 fingerprint is `ef0de1f5433952727080dd48514f8420f88cdb1bdd337b51f70e954a4180bbbc`. Keep these separate from the release-key editions. The APKs are shrunk and non-debuggable. For a new install, prefer Cockpit, Lite or Harbor Glass.

## Languages

Every label comes in English, Simplified Chinese (`values-zh`) and Traditional Chinese (`values-zh-rTW`). `python3 -m unittest discover -s tests` fails if one is missing. The factory app list and the Home chooser use the system language, whatever is chosen inside DashCove, so keep “DashCove” or “Harbor Glass” in every translated app name.

## Publishing an update

1. Raise `versionCode` and `versionName` in `app/build.gradle` and `checker/build.gradle`.
2. Upload `SHA256SUMS.txt` and all seven APKs under the same file names every time. The READMEs and website link to `releases/latest/download/…`, so a missing or renamed file breaks its download link.
   - `DashCove-Harbor-Glass.apk` and `DashCove-Harbor-Glass-Ativa.apk`
   - `DashCove-Cockpit.apk` and `DashCove-Lite.apk`
   - `DashCove-Cockpit-Portable.apk` and `DashCove-Ativa-Portable.apk`
   - `DashCove-Check.apk`
3. Update the version and file sizes on the website and the Source ZIP link in both READMEs. Retake the previews and the film if the screens changed. Then raise the `?v=` numbers on the website and in both READMEs, and the film versions in `NOTICE.md`. An is.gd link cannot be changed later, so create each one once for `releases/latest/download/…` and replace any that point to a fixed version.
4. After publishing, open every download link and compare each file with `SHA256SUMS.txt`.

## Before making a public fork

- Start from the source-only starter. Preserve LICENSE, NOTICE.md, upstream credit and dependency notices. Review your changes and the rights to each image, font and brand before distribution. The included landscape has no vehicle badge. Avoid suggesting endorsement.
- Pick your own unique application ID before public distribution. Keep the Java namespace separate from the application ID. Increment the version code and replace the local test signing configuration with your own release signing process. Do not publish a debug-signed APK or commit secrets.
- Review stage contents and history for identifying paths, package lists, VINs, license plates, private photos, screenshots and signing data. An ignore file cannot remove something already tracked. Review issue templates and redact personal data in submissions.
- Run `python3 tools/cockpit.py studio` to regenerate Studio.html from public presets. Never rename a private preview to Studio.html. Check public presets and app resources manually. Run the Python tests and every Gradle variant. Build one non-default profile and check the result on a clean emulator.
- Verify the Android manifest, permissions, APK signature, size, accessibility, memory growth, both resolutions, theme changes and rollback. This source uses DashCove’s released package IDs, so confirm that yours are different. Test findings for other editions do not transfer automatically. Label physical-device limitations clearly.
- Check the CI workflow and repository permissions before enabling it. Keep the local test key separate from distribution keys. Add maintainers, a support policy, screenshots with generic content and a changelog before the first release.
