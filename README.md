# SIS Phone 1.2.0

[**Download the project with the APK parts**](https://github.com/Boobathi-V/Phone_dialer/archive/refs/heads/main.zip) · Android 10+ · Test build · 29.9 MB

Extract the ZIP. On Windows, double-click `apk\assemble.bat` to create `apk\SIS-Phone.apk` without Android Studio. You can also run `run.bat apk` to assemble and install over USB. On Linux or macOS run `cat apk/partaa apk/partab apk/partac > apk/SIS-Phone.apk`.

APK SHA-256 `b60ede3cfacf9708e54bc853e9e27f2c8094c800f0870bc4f580eee2525e2799`

If you installed a previous version with `run.bat`, use the same PC and signing key to update it.

Android phone app for Android 10 or newer. It keeps the circular photo buttons for 9 and 0, long-press 0 for +, and the original laughter recording. The light and dark themes use translucent glass, highlighted edges and soft backgrounds.

## Digit sounds

In **Settings → Sound & vibration**, turn on **Keypad sounds** and raise media volume. Tap 1 through 9, then 0, to hear the ten parts of the new recording in sequence. Each new tap cuts off the preceding clip. Tap backspace to silence the sound. Star and hash keep their usual tones. The in-call keypad still sends normal DTMF. The outgoing laughter setting is separate.

The ten mono WAV files are in `app/src/main/res/raw` and are named for their keys.

## Install from Windows over USB

1. Extract the complete ZIP to a short path such as `C:\SIS`. Open the extracted `dialer` folder.
2. Use the same Windows account and computer you used to build the previous version. You need Android SDK platform 36, Build Tools 35.0.0, Platform Tools and JDK 17 or 21. A compatible Android Studio installation can provide the JDK. The included Gradle wrapper downloads dependencies on the first build.
3. On the phone, enable Developer options and USB debugging. Connect one unlocked Android phone with a data cable. Approve the computer on the phone.
4. Double-click `run.bat`. The script builds the smooth variant with your local debug signing key, installs it over USB and opens **Phone**. If you just authorised the computer and the script stopped, run it again.
5. Choose this app as the **default phone app** under **Settings → Default phone role** and allow the permissions for the features you use. The outgoing audio control requires this role.

The script checks `ANDROID_HOME`, `ANDROID_SDK_ROOT`, `%USERPROFILE%\.local\android-sdk`, `%LOCALAPPDATA%\Android\Sdk` and the project’s optional `local.properties`. For a different SDK location set `ANDROID_HOME` to its root folder.

| Command from this folder | Result |
| --- | --- |
| `run.bat` | Builds and installs the non-debuggable smooth variant using USB debugging. |
| `run.bat debug` | Builds and installs the debuggable variant for Android Studio breakpoints. |
| `run.bat test` | Runs local unit tests without installing anything. |
| `run.bat logs` | Shows the app’s clip events over USB. Stop with Ctrl+C. |
| `run.bat apk` | Installs the bundled test APK without running Gradle. This requires ADB and a compatible signing key or a fresh install. |

In PowerShell use `.\run.bat` with the same arguments. Locally built APKs are in `app\build\outputs\apk\smooth\app-smooth.apk` and `app\build\outputs\apk\debug\app-debug.apk`. The prebuilt copy in `apk\SIS-Phone.apk` uses a separate test key. Android requires the same signing key to update an installed app. If you see `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, build with the original signing key. The installer never uninstalls apps or clears their data.

## Check the outgoing audio

- Under **Settings → Sound & vibration**, enable **Outgoing laughter** and tap **Preview laughter**. This plays the original 8.7-second MP3 once at media volume. Previewing verifies the file and decoder only.
- Place a normal outgoing SIM call to someone expecting a test call. When Android reports dialling, the app requests looping playback on the current call audio route. Use **Stop laughter** or **Play laughter** to control it. If preparation fails, tap **Retry**.
- Verify that playback stops on answer, cancellation or disconnection. Incoming calls, emergency calls, SIM selection and simultaneous calls are excluded. Never call an emergency number for testing.
- This is local playback. The app does not send the recording to the other party or change their ringtone. Telecom and the mobile network control the normal ringing tone. Depending on the device and carrier, both sounds may be audible or Android may suppress the clip. The app leaves routing, call volume and microphone state alone.
- If preview works but you only hear the carrier, check the default phone role, the active audio route and the in-call volume. Use `run.bat logs` to see whether preparation failed or playback started. A start event means the player started, not that the device mixed the sound into the call.

## Check scrolling and layout

Use the default smooth build. Scroll quickly through long call history, contacts and blocked-number lists. Drag along the contacts index and switch between search results. Check that the right person opens after a fast scroll. Try both colour themes and the photo keys. Contact searches, grouping and T9 matching run on background workers. Rows are composed individually as they enter view. Static gradients and highlights provide the glass finish without live blur on every row.

## Project

The package is `com.scalablesis.dialer`. Kotlin sources live under `app/src/main/java/com/scalablesis/dialer`. Android Telecom delivers call changes through `SisInCallService`. The playback policy and controller live in `telecom/OutgoingRingbackController.kt`. The local audio resource is `app/src/main/res/raw/outgoing_ringback.mp3` and the two photos are in `app/src/main/res/drawable-nodpi`. Unit tests cover call eligibility, clip session changes, number formatting, T9, call grouping, permissions and SIM selection.

This is a test build. Verify real SIM audio, incoming call handling, Bluetooth routes and scrolling on your own handset before relying on it for daily use.
