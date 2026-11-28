# Quest 2 Launcher

Small, standalone Android HOME launcher for Quest-family headsets. The intro is an original geometric animation and generated two-note synthesized tone; it does not include Meta/Oculus copyrighted logo or audio. This is a conventional Android launcher, not an OpenXR runtime or replacement for Meta's system environment.

## Build
Requires JDK 17 and Android SDK platform 35/build tools, with Gradle 8.9+ (Android Gradle Plugin 8.7.3). From this directory:

```sh
gradle assembleDebug
````
APK: `app/build/outputs/apk/debug/app-debug.apk`. Android Gradle automatically debug-signs it. Or generate a wrapper in a Gradle-installed environment with `gradle wrapper --gradle-version 8.9`, then use `./gradlew assembleDebug`.

## Sideload / setup
1. Enable Developer Mode for the Meta account/headset, enable USB debugging in-headset, connect USB, and authorize the computer. Developer Mode is required for ADB installation; no root, unlock, or wipe is used.
2. Build then install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`. Alternatively install that APK with SideQuest after connecting/authorizing.
3. On headset, open Settings > Apps > Default apps and choose **Quest 2 Launcher** as Home if the firmware offers third-party home selection. Alternatively press Home and choose it if Android presents a resolver.
4. To revert, set Meta's system launcher as default in the same setting (or clear this app's defaults / choose the system home), then uninstall: `adb uninstall com.example.quest2launcher` or uninstall in the headset app settings.

## Firmware / behavior limitations
Quest firmware is customized Android and may hide/ignore third-party HOME apps, restrict default-home selection, or restore Meta Home after reboot/update. This app cannot override those system policies; if selection is unavailable, it cannot be made default without unsupported system changes. It only displays apps exposed as Android launcher activities. `QUERY_ALL_PACKAGES` visibility is requested; OEM restrictions can still affect results. A listed app may not actually launch in VR. OpenXR apps remain subject to the installed Meta runtime; this project does not implement OpenXR.

## Verification
Source and manifest are provided. This environment had no Java/Android SDK/Gradle installed, so no compiled APK was produced and neither build nor on-device Quest behavior is verified. Build commands above are the exact reproducible path in a configured Android environment.
