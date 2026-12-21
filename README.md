# Parma SPD-20Pro — Android starter project

This is an early native Android prototype project targeting Android 12+ (min SDK 26). It is landscape-first, ad-free, and works offline. It includes 10 touch pads, up to 4 WAV layers per pad, ZIP import (first 40 WAV files assigned in order), manual WAV layer assignment, pitch, master volume and three basic themes.

## Build
1. Open this folder in Android Studio (Giraffe or newer; Android Gradle Plugin 8.6.1).
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Connect an Android 12 phone with USB debugging, or choose Build > Build Bundle(s) / APK(s) > Build APK(s).
4. The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Important limitations of this alpha
- This is source code, not a compiled APK. A compatible Android SDK/Gradle build environment is required to produce the installable APK.
- The current SoundPool engine is a functional prototype, not a pro low-latency engine. True velocity layers, advanced per-pad pan/decay/FX send, reverb/delay DSP, patch persistence/editor, robust huge-ZIP handling, and exhaustive device testing remain to be implemented.
- ZIP import extracts WAV files and assigns up to 40 in order; it does not parse proprietary Roland patch formats.
- Unlimited patches means limited only by device storage in the final design; this prototype keeps patch state only for the current app session.
- The design is inspired by percussion-pad hardware but does not use Roland logos or proprietary graphics.
