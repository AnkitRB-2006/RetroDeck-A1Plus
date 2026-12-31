# Retro Deck: A vintage offline music player for Karbonn A1+

**Project report | Ankit Ranjan Bhoi | 31 December 2026 | Version 1.1**

## 1. Abstract
Retro Deck is a native Android application that converts an older Karbonn A1+ smartphone into a dedicated offline music player. It offers a full-screen vintage turntable visual with a rotating black vinyl record, a tonearm, and available local cover art. The application is implemented in Java against Android API 8, using a custom Canvas interface and the Android MediaPlayer framework. The project demonstrates practical legacy-device reuse, minimal-footprint software design, and reversible customization without replacing firmware. The signed app was installed and visually verified on the physical device. Final end-to-end playback and song artwork rendering require mounted audio files and were not independently confirmed in the final version.

## 2. Introduction and problem statement
The Karbonn A1+ has limited RAM and internal storage and runs a legacy Android build. New streaming applications and Google sign-in no longer support this environment. An offline, purpose-built interface reuses the device as a music deck while keeping its original system intact. Rather than forcing a risky firmware upgrade, the project adapts the software to the hardware it has.

## 3. Objectives and scope
- Repurpose a legacy phone as a dedicated local music player.
- Design a lightweight, tactile vintage vinyl interface.
- Provide basic media playback, seeking, local library browsing and artwork.
- Retain a reversible launcher choice and original phone access.
- Require no root, factory reset, Google account or internet for playback.

Out of scope: downloading or exporting protected streaming catalogues, native Bluetooth audio receiver mode, changing Android firmware, and testing contemporary apps on the legacy phone.

## 4. Hardware and software requirements
| Property | Tested configuration |
|---|---|
| Device | Karbonn A1+ |
| CPU/board | Spreadtrum SP6820A, ARMv7 |
| RAM | 256 MB nominal; approximately 207 MiB reported to Linux |
| Operating system | Android 2.3.6; reported API level 8 |
| Display | 320 x 480 |
| Storage | 8 GB microSD was observed; use a compatible mounted card |
| Development | Java, Android API 8, build-tools 28.0.3 and ADB |
| APK | Signed v1/JAR; approximately 25 KB; package com.ankit.retrodeck |

## 5. System architecture
```
[User / touch controls]
        |
[DeckActivity / Canvas] ------ [AlbumArt: local ID3 / MediaStore]
        |                          | 
        | command                  | cached image
        v                          v
[PlayerService / MediaPlayer] -- [Local microSD / MediaStore]
        |
[Android audio focus and speaker / headphones]
```
DeckActivity draws the interface and dispatches commands. PlayerService enumerates local audio and manages playback via MediaPlayer, audio focus, and a notification-based foreground service. AlbumArt reads an embedded picture or indexed album art and decodes a bounded, small bitmap asynchronously. There is no network permission or server dependency.

## 6. Interface and features
The original cassette design was converted into a black vinyl player in version 1.1. Disc geometry and concentric grooves are drawn using native Canvas primitives. The centre label and embedded artwork rotate at approximately 33 1/3 rpm while playback is active; the stylus moves inward as progress advances. The existing title display, track progress, transport controls, library and menu remain unchanged. The design uses warm wood tones, amber transport accents and a dark background to evoke a turntable.

[Actual screen capture](../screenshots/retro-deck-v1.1.png) shows the interface with no loaded audio because USB storage was active at the time of capture.

## 7. Implementation
- DeckActivity.java: touch handling, Canvas graphics, transport actions, menu, time and metadata display.
- PlayerService.java: local MediaStore query and Music folder scanning; MediaPlayer lifecycle, transport control and audio focus.
- AlbumArt.java: bounded ID3v2 PIC/APIC picture extraction, MediaStore album-art fallback, downsampled bitmap decoding and cached display.
- AndroidManifest.xml: API 8 min/target, launcher and Home categories, wake lock and external-storage read declarations.
- res/drawable/retro_icon.png: original local app launcher icon.

The Java source was compiled using JDK 23 targeting Java 8 bytecode against the Android API 8 JAR; dx produced classes.dex; aapt packaged manifest/resources; zipalign aligned the APK; apksigner signed and verified the v1 signature. The package was installed over ADB and the final UI was inspected using the legacy framebuffer protocol. See BUILD.md for a reproducible script.

## 8. Installation and user workflow
Use the signed APK and Google's official ADB tools. Enable USB debugging on the intended A1+, connect the USB cable, verify the device with `adb devices`, install the APK with `adb install --no-streaming RetroDeckVinyl.apk`, and open Retro Deck. Copy local MP3s into the microSD Music folder. Safely eject USB storage, open Library, rescan and choose a track. To adopt Retro Deck as the Home launcher, press Home and select it as the default. Restore the original home using menu or clear defaults in Android settings. Refer to INSTALL.md for the full instructions.

## 9. Validation and results
| Test | Result |
|---|---|
| Compile against official API 8 | Passed |
| APK v1 signature verification | Passed |
| Original APK install and launch on A1+ | Passed |
| In-place vinyl update install and launch | Passed |
| 320 x 480 UI screenshot and control positions | Passed |
| Home chooser lists Retro Deck | Observed in v1; setting default not independently confirmed |
| Original playback service unchanged during vinyl update | Verified using unchanged source SHA-256 |
| End-to-end playback and actual embedded picture | Pending mounted local audio; not independently verified on final build |
| Bluetooth speaker receive mode | Not available on tested pairing; alternative not implemented |
| Google sign-in | Unsupported on this Android version |

## 10. Constraints, ethics and security
The old device has limited resources and an outdated Android security model. The app sidesteps (not circumvents) compatibility limits by playing only local files and not requiring credentials. USB debugging should be disabled after setup. Keep the original Android firmware and avoid unverified ROMs. A2DP playback to a speaker is not the same as receiving live audio; the iQOO pairing did not expose Media audio for the A1+. Google device sign-in for Android 2.3.7 and below is retired, and current YouTube Music requires Android 8+. Only user-owned or authorized local music should be loaded. A signing key is private and excluded from repository contents.

## 11. Future scope
Potential improvements include testing additional codecs and album-art formats, adding a persistent queue and favorites, more visual themes, a battery-conscious screen-off mode, and a local-network transfer feature for authorized audio files. These are proposed enhancements, not implemented functionality.

## 12. Conclusion
Retro Deck demonstrates how native, lightweight development can extend the usefulness of legacy hardware. An in-place, signed Android app delivers a bespoke vinyl experience while preserving the stock operating system and original launcher. The result is a compact offline player rather than an unsupported modern streaming terminal.

## References
1. [Android Debug Bridge documentation](https://developer.android.com/tools/adb)
2. [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools)
3. [Android MediaPlayer API](https://developer.android.com/reference/android/media/MediaPlayer)
4. [Android Canvas API](https://developer.android.com/reference/android/graphics/Canvas)
5. [APK signing tools](https://developer.android.com/tools/apksigner)
6. [Google account sign-in on Android 2.3.7 or lower](https://support.google.com/android/answer/10313246)
7. [YouTube Music system requirements](https://support.google.com/youtubemusic/answer/6313540)
8. On-device observations from the A1+ through ADB and the actual Retro Deck source.
