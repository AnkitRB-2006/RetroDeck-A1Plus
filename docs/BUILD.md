# Build Retro Deck v1.1

The original build used the official API 8 Android platform JAR, Android SDK build-tools 28.0.3 (Windows), a Java 23 compiler with `--release 8`, and a Java 8 runtime for the legacy DEX and APK signing tools.

- [Android SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools)
- [Google SDK repository index](https://dl.google.com/android/repository/repository2-1.xml)
- [API 8 platform archive](https://dl.google.com/android/repository/android-2.2_r03.zip)
- [Build-tools 28.0.3 for Windows](https://dl.google.com/android/repository/build-tools_r28.0.3-windows.zip)

Download from the official sources, compare archive hashes with the SDK index, and extract the platform and build-tools archives to dedicated folders. The Android API 8 platform archive contains `android.jar` in a nested folder. The 28.0.3 build-tools archive may extract into a folder named `android-9`; locate `aapt.exe`, `zipalign.exe`, `lib/dx.jar` and `lib/apksigner.jar` rather than relying on its name.

Create your own local signing key (do not publish it or its password):
```powershell
keytool -genkeypair -keystore retrodeck-local.jks -storetype JKS -alias retrodeck -keyalg RSA -keysize 2048 -validity 10000
```
Run from the repository root, replacing paths with your paths. Signing prompts for the keystore password if needed.
```powershell
.\scripts\build.ps1 `
  -AndroidJar 'C:\Android\platforms\android-8\android.jar' `
  -BuildTools 'C:\Android\build-tools\28.0.3' `
  -JdkBin 'C:\Program Files\Java\jdk-23\bin' `
  -LegacyJava 'C:\Program Files\Java\jre1.8.0_431\bin\java.exe' `
  -KeyStore 'C:\Keys\retrodeck-local.jks' `
  -KeyAlias retrodeck
```
Outputs are placed in a dated subfolder under `build/`, excluded from version control. The script compiles Java, converts to DEX, packages the manifest/resources, adds classes.dex, aligns the APK, signs with v1/JAR signature for API 8, and verifies that signature.

**Signing key compatibility:** A build signed with a different key cannot update the already-installed build in place. Use the supplied release APK to install the tested build. If you build for yourself with a new key, uninstalling the existing app before installing your own version clears that app's local data, but not the microSD music. Do not publish any keys, credentials or signing passwords.
