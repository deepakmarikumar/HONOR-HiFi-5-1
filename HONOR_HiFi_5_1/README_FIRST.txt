HONOR HiFi 5.1 — START HERE
Version 0.1.0 source project
Target: Android 7.0 (API 24) or later

WHAT THIS FIRST VERSION DOES
- Custom dark HONOR HiFi-style player screen
- Lets you select audio files using Android's file picker
- Supports a basic playlist of selected files
- Play, pause, previous, next and seek controls
- Uses Android's standard audio playback path

IMPORTANT LIMITATIONS
- This is source code, not a compiled APK.
- It does NOT yet provide verified 5.1 output, bit-perfect playback,
  a spectrum analyser, online streaming, or DAC control.
- Android's standard MediaPlayer output is not proof of discrete 6-channel output.
- Do not connect amplifier boards until their power supply, inputs, grounds,
  and speaker outputs have been checked.
- The app is a normal app, not a replacement system launcher.

HOW TO BUILD WITHOUT ANDROID STUDIO (GITHUB ACTIONS)
1. On your Windows PC, extract the ZIP.
2. Sign in to https://github.com or create an account.
3. Create a new repository named HONOR-HiFi-5-1.
   For a first test, choose Public so GitHub Actions is available without
   extra repository configuration. Do not upload private music files.
4. On the new repository page choose "Add file" > "Upload files".
5. Open the extracted HONOR_HiFi_5_1 folder and upload its CONTENTS
   (including the .github folder, app folder, build.gradle,
   settings.gradle and gradle.properties). Do not upload the outer ZIP.
6. Commit the files to the main branch.
7. Open the repository's Actions tab. Select "Build HONOR HiFi APK".
8. Click "Run workflow" if it has not started automatically.
9. Wait for the green successful run. Open that run and find Artifacts.
10. Download "HONOR-HiFi-5.1-debug", extract it, and copy app-debug.apk
    to the tablet.
11. On the tablet, open the APK using Files and follow Android's prompt
    to allow installation from that source if asked.

If GitHub's screens look different, send a screenshot and I will guide you.

INSTALLATION TEST
- Install the APK on the HONOR MediaPad T3.
- Open HONOR HiFi 5.1.
- Tap ADD MUSIC and choose one audio file first.
- Test play/pause and track navigation.
- Then try selecting several audio files together.

NEXT DEVELOPMENT PHASE
After this first build works, we can add:
- Better album/artist metadata and artwork
- Background playback and notification controls
- A proper library screen and playlists
- Spectrum visualizer
- USB DAC detection/status
- Multichannel output only after the exact DAC model and Android support are confirmed

BUILD DETAILS
Android Gradle Plugin 8.6.1
Gradle 8.7
Java 17
compileSdk 35
minSdk 24
targetSdk 28
