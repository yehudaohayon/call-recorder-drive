# Call Recorder for Drive (lean build)

A simple Android app that automatically records every phone call — incoming and
outgoing, both sides, with no announcement to the other side — and copies each
recording to a Google Drive folder you choose.

This is a lean, English-only build (version 2.5.3) of
[CallVault](https://github.com/madkongo/CallVault), a fork of
[ShizuCallRecorder](https://github.com/kitsumed/ShizuCallRecorder). Transcription,
AI summaries, updates and translations were removed. What remains is only:
**call recording + Google Drive sync, all on-device.**

## What it does

- **Automatic, silent recording** of incoming and outgoing calls, both sides,
  without the dialer's "recording started" announcement.
- **Meaningful file names**: `date_time_direction_contact-number.m4a`, for example
  `2026-12-20_21-33-05_out_Vardit_0501234567.m4a` (`in` = incoming, `out` = outgoing,
  AAC .m4a audio).
- **Local + Google Drive storage**: the recording is saved on the phone first, then
  copied to your chosen Drive folder through Android's Storage Access Framework (SAF).
  The app never signs in to your Google account — no OAuth, no tokens; the Drive app
  performs the upload.
- **No transcription, no AI, no update checks, no outgoing HTTP.** The only network
  use is the local Wireless-debugging pairing on your own phone.
- **Simple home screen**: one clear status ("Ready to record" / "Not recording yet"),
  a short setup guide, and your latest recordings.

## Requirements

- Android 11 or newer (arm64).
- Developer options and Wireless debugging turned on, and kept on.
- A one-time pairing with the 6-digit code from
  *Settings → Developer options → Wireless debugging → Pair device with pairing code*.
  No Shizuku or other helper app is needed; pairing is built in.
- A Google Drive folder chosen in the app.

## Setup

1. Install the APK. Google Play Protect may block it because of the sensitive
   permissions (call log / contacts) — this is expected for a call recorder that is
   not from the Play Store. If there is no "Install anyway" option, temporarily turn
   off Play Protect app scanning, install, then turn scanning back on.
2. Open the app and follow the short wizard: choose storage (local + Drive folder)
   and automatic recording.
3. Allow the permissions the app asks for (phone, contacts, call log, notifications).
4. Turn on Developer options and Wireless debugging, then pair once with the
   6-digit pairing code.
5. Allow Autostart and set battery usage to "No restrictions" so recording keeps
   working in the background.
6. Make a short test call and check that the file appears in the app and in Drive,
   with both sides audible and no announcement.

## Limitations

- After restarting the phone, connect to Wi-Fi once so recording can resume.
- Wi-Fi Calling (VoWiFi) calls may not be recorded.
- Developer options and Wireless debugging must stay on.
- Recordings are not encrypted beyond Android's device encryption. File names in
  Drive contain the contact name and number.

## Building

You need JDK 21 and the Android SDK (compileSdk 36, NDK 27). Then:

```sh
./gradlew :app:assembleRelease
```

Release signing uses a local keystore at `signing/callvault-signing.keystore`
(not included in this source tree) with the password in the
`CALLVAULT_SIGNING_PASSWORD` environment variable. If you build with your own
key, your APK will not install over an existing install signed with a different
key — uninstall first (note: uninstalling removes the Wireless-debugging pairing).

The build downloads the pinned `scrcpy-server` asset during the build and verifies
its SHA-256.

## Privacy and security

- Recording happens on the device; files go only to the local folder and the Drive
  folder you chose.
- No analytics, no crash reporting, no cloud transcription, no update checks.
- Keeping Wireless debugging on weakens the phone's security posture: never approve
  a pairing request you did not start yourself.

## Credit and license

Based on CallVault (GPL-3.0), a fork of ShizuCallRecorder. See `LICENSE` and
`NOTICE.md`. This lean build removes translations (English only), tests, docs and
unused features from the interface; some disabled feature code remains in the
source where removing it would risk the recording core.
