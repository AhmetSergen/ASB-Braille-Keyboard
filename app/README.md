# Development

How to build the app, put it on a phone or an emulator, test it and make a release.

Run every command from the **repository root** (the folder above this one), where `gradlew` is.
The commands are written as `./gradlew`. On Windows, type `.\gradlew` in PowerShell or `gradlew` in cmd.

## Requirements

- **Android Studio.** It comes with the Android SDK, the emulator and a JDK.
- **Java for Gradle.** Gradle needs JDK 17 or newer. Point `JAVA_HOME` at the JDK that comes with Android Studio:
  - Windows: `C:\Program Files\Android\Android Studio\jbr`
  - macOS: `/Applications/Android Studio.app/Contents/jbr/Contents/Home`
- **The SDK location.** Android Studio writes it to `local.properties` (`sdk.dir=...`) the first time it opens the project. You can also set `ANDROID_HOME`.
- **`adb` and `emulator` on the `PATH`.** See [Add adb and emulator to the PATH](#add-adb-and-emulator-to-the-path).

## Add adb and emulator to the PATH

Android Studio installs `adb` and `emulator` but does not put them on the `PATH`. Until you add them, PowerShell says:

```text
adb : The term 'adb' is not recognized as the name of a cmdlet, function, script file, or operable program.
```

They are in two folders of the Android SDK:

| System  | SDK folder                   | Folders to add                           |
|---------|------------------------------|------------------------------------------|
| Windows | `%LOCALAPPDATA%\Android\Sdk` | `platform-tools` (adb), `emulator`       |
| macOS   | `~/Library/Android/sdk`      | `platform-tools` (adb), `emulator`       |
| Linux   | `~/Android/Sdk`              | `platform-tools` (adb), `emulator`       |

If Android Studio put the SDK somewhere else, its location is in **Settings > Languages & Frameworks > Android SDK**, and in `sdk.dir` in `local.properties`.

### Windows: only for the open terminal

This lasts until you close the terminal:

```powershell
$env:Path += ";$env:LOCALAPPDATA\Android\Sdk\platform-tools;$env:LOCALAPPDATA\Android\Sdk\emulator"
```

### Windows: for good

Choose one of these ways. Both change only your own account's `Path`, not the whole computer's.

- **With PowerShell.** Run this once:

  ```powershell
  $sdk = "$env:LOCALAPPDATA\Android\Sdk"
  [Environment]::SetEnvironmentVariable('Path', [Environment]::GetEnvironmentVariable('Path', 'User') + ";$sdk\platform-tools;$sdk\emulator", 'User')
  ```

- **By hand.**
  1. Open the Start menu and search for **Edit environment variables for your account**.
  2. Under **User variables**, select **Path** and click **Edit**.
  3. Click **New** and paste `%LOCALAPPDATA%\Android\Sdk\platform-tools`.
  4. Click **New** again and paste `%LOCALAPPDATA%\Android\Sdk\emulator`.
  5. Click **OK** in both windows.

Then **close and reopen VS Code or Android Studio**. Opening a new terminal tab is not enough: their terminals keep the `Path` the program had when it started. A PowerShell window opened from the Start menu sees the change at once.

### macOS and Linux

Add this line to `~/.zshrc` (macOS) or `~/.bashrc` (Linux), then open a new terminal:

```sh
export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator"
```

If `ANDROID_HOME` is not set, write the SDK folder from the table instead, for example `$HOME/Library/Android/sdk`.

### Check that it worked

```sh
adb version
emulator -version
```

Both should print a version number. `adb devices` should then list your connected phone.

## Build

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install on a phone over USB

1. Turn on developer options: **Settings > About phone**, then tap **Build number** 7 times. On Samsung phones it is under **About phone > Software information**.
2. In **Settings > Developer options**, turn on **USB debugging**.
3. Connect the phone with a USB cable, unlock it and accept **Allow USB debugging?**.
4. Check that the phone is listed as `device`, not `unauthorized`:

   ```sh
   adb devices
   ```

5. Build and install:

   ```sh
   ./gradlew installDebug
   ```

6. Open the app setup screen:

   ```sh
   adb shell am start -n com.asb.asbkeyboard/.settings.SettingsActivity
   ```

After a code change, run `./gradlew installDebug` again. An update keeps the app's settings, and the keyboard stays turned on.

To install an APK you already built: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

### Several devices connected

`installDebug` installs on every connected phone and emulator. To use only one, set `ANDROID_SERIAL` to its serial number from `adb devices`. Gradle and `adb` both follow it:

```powershell
$env:ANDROID_SERIAL = "emulator-5554"   # PowerShell
```

```sh
export ANDROID_SERIAL=emulator-5554     # macOS / Linux
```

For a single `adb` command, use `adb -s <serial> ...` instead.

### Without a cable (Android 11 and newer)

The phone and the computer must be on the same Wi-Fi network.

1. In **Developer options > Wireless debugging**, choose **Pair device with pairing code**.
2. Pair once with the address and port shown in that dialog, and enter the code:

   ```sh
   adb pair 192.168.1.20:37000
   ```

3. Connect with the address and port shown on the **Wireless debugging** screen itself. This is a different port from step 2:

   ```sh
   adb connect 192.168.1.20:41000
   ```

`./gradlew installDebug` then works as it does over USB.

## Run on the emulator

1. Create a virtual device in **Android Studio > Device Manager > Create device**. Choose a system image **with Google Play**. It includes Google's speech engine, which the keyboard needs in order to speak.
2. List the virtual devices and start one:

   ```sh
   emulator -list-avds
   emulator -avd Medium_Phone_API_36.1
   ```

   `emulator` keeps the terminal busy, so run the next steps in a second terminal. Useful options: `-no-snapshot-load` for a cold boot, `-wipe-data` for a factory reset.
3. Wait for it to start, then install and open the app:

   ```sh
   adb wait-for-device
   ./gradlew installDebug
   adb shell am start -n com.asb.asbkeyboard/.settings.SettingsActivity
   ```

You can also pick the emulator in Android Studio's device menu and press **Run**.

**Typing with a mouse.** A click is one touch. Click the dots of a character one after another: the order does not matter, and each click restarts the typing delay (1 second by default). If that is too short, raise **Typing delay** on the setup screen. A drag is a swipe. Holding the mouse button still for 6 seconds is the options shortcut. The two-finger swipe needs a real phone.

## Turn the keyboard on from the command line

This skips the two setup steps, which is handy on a fresh emulator:

```sh
adb shell ime enable com.asb.asbkeyboard/.ASBKeyboard
adb shell ime set com.asb.asbkeyboard/.ASBKeyboard
```

To switch back to another keyboard, find its ID, then set it:

```sh
adb shell ime list -s --user current
adb shell ime set <id>
```

`--user current` keeps `ime list` quiet on phones with extra profiles, such as Samsung's Secure Folder. Without it, the command prints `SecurityException` lines for those profiles.

## Tests and lint

The unit tests are plain JVM tests: they need no phone or emulator.

```sh
./gradlew testDebugUnitTest
./gradlew testDebugUnitTest --tests "com.asb.asbkeyboard.braille.BrailleInterpreterTest"
./gradlew lintDebug
```

Reports:

- Tests: `app/build/reports/tests/testDebugUnitTest/index.html`
- Lint: `app/build/reports/lint-results-debug.html`

There are no instrumented tests (`src/androidTest`) yet, so `connectedAndroidTest` has nothing to run.

## Logs

The keyboard runs in the app's process, so one log shows both. The app must be running, so open the keyboard first:

```sh
adb logcat --pid=$(adb shell pidof com.asb.asbkeyboard)
```

This works in PowerShell and in sh. For crashes only: `adb logcat -b crash`.

## Uninstall

```sh
./gradlew uninstallDebug
# or
adb uninstall com.asb.asbkeyboard
```

Uninstalling deletes the app's settings, and Android forgets that the keyboard was turned on.

## Release

1. Raise `versionCode` and set `versionName` in [build.gradle.kts](build.gradle.kts).
2. Sign the release in Android Studio: **Build > Generate Signed App Bundle or APK**, variant `release`. Gradle has no signing config on purpose, so the keystore and its passwords stay out of the repository. The output goes to `app/release/`, which git ignores.
3. Install the signed APK on a phone and try it. Release builds are shrunk with R8 (`isMinifyEnabled`), which can break things that work in debug.
4. Publish the APK or AAB, with `mapping.txt`, on GitHub Releases.

Without signing, these commands check that the release build still compiles. Their outputs cannot be installed:

```sh
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release-unsigned.apk
./gradlew bundleRelease     # app/build/outputs/bundle/release/app-release.aab
```

## Troubleshooting

- **`The term 'adb' is not recognized`** (or `adb: command not found`): the SDK's tools are not on the `PATH`. See [Add adb and emulator to the PATH](#add-adb-and-emulator-to-the-path).
- **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`**: the phone has a copy signed with a different key, for example the GitHub release, or a debug build from another computer. Uninstall it first (`adb uninstall com.asb.asbkeyboard`). This deletes its settings, and the keyboard has to be turned on again.
- **`unauthorized` in `adb devices`**: unlock the phone and accept the prompt. If no prompt appears, use **Revoke USB debugging authorizations** in Developer options and plug the cable in again.
- **Phone not listed on Windows**: use a cable that carries data, not just power, and set the phone's USB mode to **File transfer**. Install the phone maker's USB driver: Samsung USB Driver, or the Google USB Driver from Android Studio's SDK Manager.
- **No speech**: open **Text-to-speech output** in the phone's accessibility or language settings. Check that an engine is chosen and that it has voice data for English and Turkish.
- **`JAVA_HOME is not set` or "unsupported Java"**: point `JAVA_HOME` at Android Studio's JDK (see [Requirements](#requirements)).
