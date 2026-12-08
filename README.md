# Raskó Beatroom

**An offline beat studio for Android 8.0 and later.** Finger-drum a groove, arrange it into a song, then audition a different take while the original stays in your project library.

## Make your first beat

1. Open **Pads** and tap through the 16 sounds. Enable **Record steps** to capture a performance into the current pattern.
2. Open **Pattern** to move hits, set their strength, or choose notes for the bass. Duplicate a pattern to make a variation.
3. In **Song**, put the patterns in order, set tempo and swing, and switch playback to **Song arrangement**. Use **Export song WAV** to render a stereo mix.

## Learn the groove

Choose **Hat fill** in the offline coach. Listen to the variation, switch to the original, and open **Show changed steps** to see what you heard. The coach uses a small vocabulary of musical edits. **Hand over** applies edits at bar boundaries. Lock a mixer channel to protect its part, or tap **Take control** to cancel pending changes.

## Remix a finished song

Open an editable Beatroom project and choose a remix direction in **Song**. Try **Bigger hook** to vary the final pattern occurrence, or **Sparse hats** to open up the rhythm. Compare both takes and select **Save as Remix** to keep the variation as a separate project.

## Audio and privacy

The instruments synthesize sound on the device. An optional spoken guide trades four-bar turns with the player. Projects save locally, and the user chooses where to write each WAV. The Android app requests no microphone or internet permission.

## Build and verification

The v0.1 test build uses a Java Android activity, a bundled Web Audio sequencer, and a shell build script. From the source distribution, set `JAVA_HOME` to a JDK and `ANDROID_HOME` to an Android SDK with platform 36 and Build Tools 36.0.0. With Node.js, Bash, and zip installed, run:

```sh
node verify.cjs
bash build.sh
```

The build writes a locally signed test APK to `build/Beatroom-test.apk`. Automated checks cover pattern changes, track locks, takeover, Undo, project persistence, and remix isolation. Physical-device latency, sustained playback, and the Android file-picker export flow still need testing.
