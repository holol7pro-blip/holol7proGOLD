# Android Virtual Browser — starter scaffold

This is a Kotlin Android Studio app-shell scaffold, not a finished Chromium fork and not yet a working virtual camera.

Chosen settings: one persistent profile (to be supplied by Chromium), portrait-only activity, silent video source, 1200x1600 target at 30 fps, Fit/Crop modes, and a local video URI with persistable permission.

## Important boundary

A normal Android WebView cannot replace Chromium's physical camera capture source with an arbitrary MP4. This starter deliberately does not pretend to provide a working camera or browser. `BrowserEngineAdapter` is the integration seam. The next stage is to embed/modify Chromium and implement a capture device in Chromium's media-capture pipeline.

## Requirements

- Android Studio current stable
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3 / Gradle 8.9
- Android 10+ device or emulator

## Open and build

1. Open this folder in Android Studio.
2. Allow Gradle sync.
3. Run the `app` configuration.
4. Tap Choose video and select an MP4.
5. Choose Fit or Crop. Settings are persisted locally.

The selected video is NOT transmitted to websites in this starter.

## Chromium build environment

Chromium Android is built with Chromium's own `depot_tools`, GN and Siso/Ninja toolchain, not as a regular Android Studio Gradle dependency. Use a 64-bit Linux build host.

Official guide:
https://chromium.googlesource.com/chromium/src/+/main/docs/android_build_instructions.md

Typical checkout (Linux, path without spaces):

```bash
mkdir -p ~/chromium && cd ~/chromium
git clone https://chromium.googlesource.com/chromium/tools/depot_tools.git
export PATH="$PATH:$HOME/chromium/depot_tools"
fetch --nohooks android
cd src
build/install-build-deps.sh
gclient runhooks
```

Configure an ARM64 build:

```bash
gn gen out/VirtualBrowser --args='target_os="android" target_cpu="arm64" is_debug=true'
autoninja -C out/VirtualBrowser chrome_public_apk
```

Check the current official guide for exact current targets and flags.

## Chromium integration plan

Do not override `getUserMedia()` in page JavaScript. That is fragile and does not integrate with browser camera permission/device lifecycle.

1. Pin a Chromium revision and keep it fixed.
2. Start from the Android Chrome/Chromium embedder, not Android WebView.
3. Add a native virtual video source owned by the browser process.
4. Decode MP4 frames using Android MediaCodec or Chromium's media pipeline.
5. Convert frames into Chromium's native video-frame format.
6. Register the source through that revision's media-capture device enumeration/factory.
7. Route capture requests to it only after a user-visible permission decision.
8. Keep the physical camera as an optional separate source.
9. Advertise only formats actually supported.
10. Test getUserMedia, track stop/release, rotation, backgrounding, timestamps, and permission denial.

Chromium media-capture internals are revision-sensitive. Inspect the exact pinned revision's `media/capture` interfaces before implementing C++. A generic class with guessed signatures will not compile.

## Privacy

Ask for camera permission per origin and show a camera-active indicator. Never silently grant access. Do not use this feature to impersonate someone or bypass identity/liveness checks. The virtual source is video-only and must not synthesize microphone audio.

## Build a debug APK with GitHub Actions

This repository includes `.github/workflows/android-debug-apk.yml`. Push the project to a GitHub repository on the `main` branch, or open **Actions → Build Android debug APK → Run workflow**. When the run finishes, download the `AndroidVirtualBrowser-debug-apk` artifact. This produces the starter app shell only; it does not add Chromium or virtual-camera capture.
