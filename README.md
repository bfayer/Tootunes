# Tootunes

Whistle Circle 5.0 is a local multiplayer rhythm game for Android. Put the phone in the middle of the table and arrange eight numbered whistles clockwise. Players can share the eight parts.

## Play

1. Open **Setup and tune**. Select Custom for the original whistles or C major (Ionian) for a diatonic set. The octave arrows change the range.
2. Tap a note, listen to the reference tone and blow steadily when prompted. The app saves measured pitches separately for each scale and octave.
3. Choose a carol, Easy or Hard, and a tempo from 60% to 140%. **Preview** plays the selected arrangement. **Stop preview** ends playback.
4. Tap **Play**. Blow as your note reaches the ring. Sustain through the solid bar and blow again for the double arrows.

The game analyzes microphone audio on the device. It saves tuning preferences locally and requests no network access.

## Build

Use JDK 17, Gradle 8.9 and Android SDK Platform 35. Set `ANDROID_HOME` to the SDK directory or configure the SDK in Android Studio. Run these commands from the project root with Gradle on your PATH.

```sh
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug application ID ends in `.debug` so it can coexist with the signed game. The release application ID is `games.whistle.circle`. An in-place update requires the original signing key. Keep signing credentials outside the repository.

## Tests

Run `bash tests/run.sh` with a JDK on your PATH. These standalone Java checks exercise tuning, simultaneous pitch detection, repeated attacks, holds, scoring, all 20 arrangements, slider speeds and preview synthesis. For microphone testing, try overlapping whistles on a physical Android device.

## Song charts

Edit `tools/catalog.py` and run `python3 tools/catalog.py` to regenerate `Carols.java`. Each pair of phrases contains the Easy and Hard whistle parts. Digits 1 through 8 start notes, a dash extends a note by one eighth-note step, and a period denotes a rest. The generator checks phrase lengths and coverage of all eight whistles.
