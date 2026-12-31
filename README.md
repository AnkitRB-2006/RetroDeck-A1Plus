# Retro Deck - Karbonn A1+ Vinyl Music Player

> An offline, vintage turntable-style Android music player for a 2012-era smartphone.

![Retro Deck v1.1 running on the Karbonn A1+](screenshots/retro-deck-v1.1.png)

**Project by Ankit Ranjan Bhoi** | Version 1.1 | December 2026

Retro Deck repurposes the Karbonn A1+ as a dedicated music player without rooting, flashing or replacing its firmware. A handcrafted Android Canvas interface renders a rotating vinyl record, metallic tonearm and embedded song cover when available. Music is played from local device files; no Google account, streaming service or internet connection is required.

## Highlights

- Full-screen vintage record player with rotating vinyl artwork during playback.
- Album art from ID3 picture tags or the Android media database, with an illustrated fallback label.
- Play/pause, previous/next, 10-second rewind/forward and tap-to-seek progress.
- Music library and rescan, track title/artist, elapsed time and duration.
- Foreground playback service, audio focus and headphone-disconnect pause.
- Optional Home launcher, with access to the original launcher and Android settings retained.
- Native Java and Android API 8 compatibility; small, signed APK (approximately 25 KB).
- No network permission, account login, root or factory reset.

## Download and install

Download [RetroDeckVinyl.apk](release/RetroDeckVinyl.apk). Then follow the [installation guide](docs/INSTALL.md). This APK is the same signed build installed on the tested A1+.

1. On the phone: Settings > Applications > Development > USB debugging.
2. Connect the phone with a data-capable micro-USB cable.
3. Install Google's [Android Platform-Tools](https://developer.android.com/tools/releases/platform-tools) on your computer and run:
   ```powershell
   adb devices
   adb install --no-streaming RetroDeckVinyl.apk
   ```
   For an existing Retro Deck signed with the same key, use `adb install -r --no-streaming RetroDeckVinyl.apk`.
4. Open **Retro Deck**, copy your legally obtained music files to the microSD `Music` folder, turn off USB storage and rescan.
5. To make it a dedicated home screen, press Home and select **Retro Deck** as the default. You can restore the stock home from the menu or clear defaults in Android Settings.

The app intentionally targets the legacy phone. Modern Android versions may reject installation of apps targeting old SDK levels.

## Repository structure

```text
AndroidManifest.xml
src/com/ankit/retrodeck/
  DeckActivity.java     # Canvas interface, artwork, library and controls
  PlayerService.java    # Local music discovery and playback lifecycle
  AlbumArt.java          # Bounded local cover-art extraction and decoding
res/drawable/retro_icon.png
release/RetroDeckVinyl.apk
screenshots/retro-deck-v1.1.png
docs/INSTALL.md
docs/PROJECT_REPORT.md
docs/Retro_Deck_Project_Report.pdf
scripts/build.ps1
```

## Build from source

See [build instructions](docs/BUILD.md). A verified original Android API 8 platform, Android build-tools 28.0.3, a Java compiler and a Java 8 runtime are needed. The provided PowerShell script compiles, packages, aligns and signs the app. The original private signing key is deliberately not included.

## Verified device and limitations

The installed phone reports **Karbonn A1+, Spreadtrum SP6820A, Android 2.3.6, API 8, ARMv7 and 320 x 480 display**. The actual device accepted both the original and vinyl update, and the displayed turntable and home chooser were inspected. Playback and embedded cover art with actual files were not independently exercised in the final vinyl build because the microSD was exposed to the computer in USB storage mode. The app is designed for local audio, not live Bluetooth reception or YouTube Music.

No copyrighted tracks, user account details, personal files, device serial numbers, firmware backups, SDK binaries or private signing keys are included in this repository.

## Documentation

- [Project report (PDF)](docs/Retro_Deck_Project_Report.pdf)
- [Project report (Markdown)](docs/PROJECT_REPORT.md)
- [Installation and troubleshooting](docs/INSTALL.md)
- [Building from source](docs/BUILD.md)

