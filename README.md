# 902BSdkDemo - Android 14 Compatibility Project

This project is a demonstration of the Nox902B SDK integration, updated for compatibility with Android 14 (API 34). It includes modern permission handling for Bluetooth and a Gradle-based build system.

## Prerequisites
To build and run this project, ensure you have the following installed:
- **JDK 17** or higher.
- **Android SDK** with Platform API 34 and Build Tools 34.0.0.
- **Android Studio** (recommended for development).
- **Gradle** (managed by the wrapper or installed locally).
- **ADB** (Android Debug Bridge) for device interaction.

## Bluetooth Compatibility (Android 12+)
The app has been updated to support the new Bluetooth permissions introduced in Android 12 (API 31) and enforced in later versions:
- `BLUETOOTH_SCAN`: Required to discover nearby devices.
- `BLUETOOTH_CONNECT`: Required to connect and interact with discovered devices.
- **Note**: The app correctly handles these permissions at runtime to avoid `SecurityException` crashes.

## How to Build the APK
Since the project has been migrated to Gradle, you can build a new APK using any of the following methods:

### Method 1: Android Studio Menu (Easiest)
1. Go to the top menu: **Build** > **Build Bundle(s) / APK(s)**.
2. Select **Build APK(s)**.
3. Once the build is complete, a notification will appear in the bottom-right corner. Click **"locate"** to find the `902BSdkDemo-debug.apk`.

### Method 2: Gradle Tool Window
1. Open the **Gradle** tab on the right side of Android Studio.
2. Navigate to: `902BSdkDemo` > `Tasks` > `build`.
3. Double-click `assembleDebug` to generate a debug APK.

### Method 3: Command Line (Terminal)
Run the following command in the Android Studio terminal:
```powershell
./gradlew assembleDebug
```

## Installation
You can install the generated APK using ADB:
```powershell
adb install -r 902BSdkDemo/build/outputs/apk/debug/902BSdkDemo-debug.apk
```
*Note: Use the `-r` flag to replace the existing application if it is already installed.*

## How to Run
### Using Android Studio
- Click the **Run** button (green play icon) in the toolbar.

### Using ADB (Command Line)
To launch the app's main activity manually:
```powershell
adb shell am start -n com.sdk902b.demo/com.sdk902b.demo.MainActivity
```

## APK Location
After building, the APK can be found at:
`902BSdkDemo/build/outputs/apk/debug/902BSdkDemo-debug.apk`

## Key Improvements Made
- **Permissions**: Refactored `BaseActivity` to include centralized, safe Bluetooth permission requests.
- **Threading**: Fixed a bug in `MainActivity` where asset copying was blocking the UI thread.
- **Modernization**: Migrated from a manual/Eclipse-style build to a structured Gradle build system.
- **Clean Structure**: Removed all legacy temporary build folders (`bin`, `gen`, `tmp_build`, etc.).

## Project Structure
- `902BSdkDemo/`: Main application module.
- `libs/`: Contains the Sleepace Nox902B SDK jars.
- `debug.keystore`: Key used for signing the debug APK.
