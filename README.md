# Car DSP — non-root Android MVP

Features:
- Master DSP power switch
- 10-band EQ UI mapped to the device's available Equalizer bands
- Bass Boost, Virtualizer and Loudness Enhancer
- DynamicsProcessing activation for compression/limiting-capable devices
- Six car-audio presets
- Foreground notification
- Audio output connection listener for Bluetooth/wired route changes
- Persistent settings

## Open and run
1. Extract the ZIP.
2. Open the `CarDSP` folder in Android Studio.
3. Let Gradle sync and install Android SDK 35 if requested.
4. Connect a real Android phone (API 28+) with USB debugging.
5. Run the `app` configuration.
6. Enable DSP, start YouTube or Spotify, and compare sound with DSP on/off.

## Important limitation
This is a non-root MVP. It uses Android's global output session (`audioSession = 0`), which Android deprecates for insert effects. Some OEM phones still apply it globally; others do not. Reliable processing of every app requires root/system integration or cooperation from each playback app.
