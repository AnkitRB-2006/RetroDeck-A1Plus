# Installation guide - Retro Deck v1.1

## Requirements

- Karbonn A1+ (the tested variant reports Android 2.3.6 / API 8).
- Windows PC, micro-USB data cable and a compatible microSD card.
- Android SDK [Platform-Tools](https://developer.android.com/tools/releases/platform-tools).
- The signed `release/RetroDeckVinyl.apk` from this project.

No rooting, bootloader unlocking, factory reset, Google account or network access is required on the phone. Back up irreplaceable media before working with an old storage card.

## Method A - ADB (recommended)

1. Extract Google's official Windows Platform-Tools and open PowerShell in the extracted `platform-tools` folder.
2. On the phone, open **Settings > Applications > Development > USB debugging** and enable it. The path is for this old Android version.
3. Connect the A1+ with a micro-USB data cable. Check for a connected device:
   ```powershell
   .\adb.exe devices -l
   ```
   The intended device must show `device`, not offline or unauthorized. If more than one Android device is connected, specify the intended device with `-s <device-id>`; never guess the ID.
4. Copy the supplied APK into the Platform-Tools folder, or provide its full path:
   ```powershell
   .\adb.exe install --no-streaming .\RetroDeckVinyl.apk
   ```
   For an upgrade of this same signed app only:
   ```powershell
   .\adb.exe install -r --no-streaming .\RetroDeckVinyl.apk
   ```
5. Confirm the output is `Success`. Open the Retro Deck icon, or run:
   ```powershell
   .\adb.exe shell am start -n com.ankit.retrodeck/.DeckActivity
   ```
6. Press Home and choose **Retro Deck**. Tick the default checkbox only if you want it as your main home screen.

## Method B - install from the microSD card

If you prefer not to use ADB, copy the signed APK to your microSD, safely eject it from the PC, disable USB mass storage on the phone, then open the APK using a compatible installed file manager. On Android 2.3, enabling **Settings > Applications > Unknown sources** may be required. Turn that setting off again afterwards. Do not install APKs from untrusted sources.

## Add and play local songs

1. Enable USB mass storage, or use a microSD card reader.
2. Create a folder named `Music` at the card's root and copy your legally obtained MP3 files into it. MP3 is recommended; other formats depend on the device's codecs.
3. Safely eject the removable drive in Windows. Turn off USB mass storage on the phone so Android can mount the card.
4. Open Retro Deck > **LIBRARY** > **Rescan**, then select a track.
5. The record rotates while playback is active. The centre shows the embedded picture (ID3 APIC/PIC) or indexed album art when available, otherwise a vintage fallback label.
6. Use the transport buttons: previous, -10 seconds, play/pause, +10 seconds, next. Tap the progress bar to seek. Physical volume keys adjust music volume.

## Restore the normal home screen

Use **MENU > Open original home** to access the stock launcher. For permanent restoration, open Android Settings > Applications > Manage applications > Retro Deck > Clear defaults, then press Home and choose the original launcher.

To uninstall only this app:
```powershell
adb uninstall com.ankit.retrodeck
```
The existing operating system and microSD songs are not deleted by uninstalling Retro Deck. Uninstalling the app clears its app-specific data. Once setup is finished, disable USB debugging if you no longer need it.

## Troubleshooting

| Symptom | Action |
|---|---|
| ADB shows no device | Use a data cable, turn on USB debugging and check the USB interface in Device Manager. The validated A1+ exposed a Spreadtrum WinUSB interface. Do not install random signed/unsigned driver packages. |
| APK install fails | Confirm the device and API level, available internal space, and signing-key compatibility. Use the supplied verified APK. |
| No tapes loaded / 0 tracks | Ensure the card is mounted in Android, not shared with Windows. Copy audio files into Music and rescan. |
| Cannot play | Try an ordinary MP3 supported by the old Android media stack. Verify the file plays in the stock player, and the card is mounted. |
| Artwork not visible | Check for an embedded ID3 picture or album artwork. The generic label is expected otherwise. |
| No Media audio on a paired device | The tested A1+ did not present stereo audio receiver mode to the paired modern phone. Pairing is not the same as Bluetooth streaming. |
| Google login fails | Google no longer permits device account sign-in on Android 2.3.7 or below. This offline app does not require a login. See [Google's support notice](https://support.google.com/android/answer/10313246). |

