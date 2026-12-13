# Red Sparrow: Zamooni Slayer Demo

A small portrait space shooter for Android, written in Java with a hand-made OpenGL ES 2.0
engine in 2015 and updated in 2026 to run on current phones (Android 8.0 and up).

## Playing

- **Tilt controls** (default): tilt the phone to fly, touch where you want to shoot, hold to keep
  shooting. However you hold the phone when the game starts or resumes counts as level; the pause
  menu can recalibrate it.
- **Thumb sticks** (choose them in the menu): left thumb flies, right thumb aims and shoots.
- Every 100 points, up to 400, an upgrade button appears at the top left.

The game is in Portuguese or English, following the phone's language.

## Building

Needs JDK 17 or newer and the Android SDK (platform 36, build-tools 36.0.0). The Gradle project is
in the `RedSparrow` folder.

1. Create `RedSparrow/local.properties` pointing at your SDK: `sdk.dir=C\:/path/to/android-sdk`
2. `cd RedSparrow`
3. `./gradlew installDebug` builds and installs on a connected phone;
   `./gradlew testDebugUnitTest` runs the tests

To sign release builds, create `RedSparrow/keystore.properties` with `storeFile`, `storePassword`,
`keyAlias` and `keyPassword`. Git ignores both files. The key of the public build is
`%LOCALAPPDATA%\jpgma\redsparrow-release.keystore`, with its password in `redsparrow-release.pass`.
Keep a backup of both: updates signed with another key don't install over the published game.

Release builds are silent: `app/src/release/res/raw` replaces every sound (see Credits).

## Where things are

| Folder | Contents |
| --- | --- |
| `RedSparrow/app/src/main/java/.../engine` | Engine: world, components, particles, audio, scores |
| `RedSparrow/app/src/main/java/.../game` | This game: ships, weapons, controls, screens |
| `Concepts` | Concept art, logos and the story draft |
| `site` | Landing page and its deploy, live at https://redsparrow.jpgmaraujo.com.br |

The game runs in fixed steps of 1/60 s, so every "per step" value means the same at any screen
refresh rate. The mission, tilemap and messaging code is unfinished and not used yet.
The `Recomeco` branch holds a separate, unfinished rewrite of the engine.

## Credits

- Font: [VT323](https://github.com/google/fonts/tree/main/ofl/vt323) by Peter Hull, under the SIL
  Open Font License (`app/src/main/assets/licenses`).
- The origin and licence of the music and sound effects in `res/raw` are not recorded. So the
  public build leaves them out; delete `app/src/release/res/raw` once they are cleared or replaced.
