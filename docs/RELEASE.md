# DashCove releases

The public Cockpit APK uses the Harbor colors with the Silver profile. Build it with `python3 tools/cockpit.py build profiles/silver.json`. Use `./gradlew testReleaseUnitTest lintRelease assembleRelease` for Lite. The stock Cockpit layout and Studio presets keep the landscape.

Local builds use a debug certificate. The maintainer signs both distributed APKs separately with the same private release key and verifies the sole signer with `apksigner verify --verbose --print-certs`. The certificate SHA-256 fingerprint for v0.1.0 is `527fad1de356e37d17ab0699ca6963c81939c3752504aeeb15289f6965cc7e86`. Check published APKs against SHA256SUMS.txt. Locally signed builds cannot update the GitHub APKs in place.

## Before making a public fork

- Start from the source-only starter. Preserve LICENSE, NOTICE.md, upstream credit and dependency notices. Review your changes and the rights to each image, font and brand before distribution. The included landscape has no vehicle badge. Avoid suggesting endorsement.
- Pick your own unique application ID before public distribution. Keep the Java namespace separate from the application ID. Increment the version code and replace the local test signing configuration with your own release signing process. Do not publish a debug-signed APK or commit secrets.
- Review stage contents and history for identifying paths, package lists, VINs, license plates, private photos, screenshots and signing data. An ignore file cannot remove something already tracked. Review issue templates and redact personal data in submissions.
- Run `python3 tools/cockpit.py studio` to regenerate Studio.html from public presets. Never rename a private preview to Studio.html. Check public presets and app resources manually. Run Python tests and both Gradle variants. Build one non-default profile and check the result on a clean emulator.
- Verify the Android manifest, permissions, APK signature, size, accessibility, memory growth, both resolutions, theme changes and rollback. The starter has its own package ID. Test findings for other editions do not transfer automatically. Label physical-device limitations clearly.
- Check the CI workflow and repository permissions before enabling it. Keep the local test key separate from distribution keys. Add maintainers, a support policy, screenshots with generic content and a changelog before the first release.
