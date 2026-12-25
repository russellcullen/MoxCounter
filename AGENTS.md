# Agent instructions

Mox Counter is a Magic: The Gathering life counter for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform. Read [README.md](README.md) for the architecture and the reasons behind it, and [CONTRIBUTING.md](CONTRIBUTING.md) for how to propose a change.

## Commands

Needs JDK 21 and the Android SDK.

```bash
./gradlew formatKotlin lintKotlin             # Fix, then check, formatting
./gradlew :shared:jvmTest                     # Shared tests, no device needed
./gradlew :app:lintDebug :shared:lint         # Android lint
./gradlew :shared:compileKotlinIosArm64       # Check that shared code compiles for iOS
./gradlew :app:connectedDebugAndroidTest      # Android tests, needs a device or emulator
```

Run the first two before every pull request. Run the iOS compile too if you change `commonMain` or `iosMain`.

## Rules

- Put code in `shared/src/commonMain` unless it needs a platform API. `app` and `iosApp` only host the shared UI.
- Keep game rules in `game`, free of composables. `Game` is immutable, and all changes to it go through `GameState`.
- The game is saved as text by `Game.encode()`, which includes the `PlayerLayout` entry names. If you change the format or those names, games saved by older versions must still load.
- Always lay out the board as if in portrait, even when the device is rotated, so players keep their seats.
- Put user-facing text in `composeResources/values/strings.xml`, and give every icon button a content description.
- Test shared behavior in `shared/src/commonTest`. Use `app/src/androidTest` only for what needs a real Android device.
- Don't add network access, analytics, ads or accounts.
- Ask before adding a dependency.
- The app's name is "Mox Counter". `MoxCounter` is only for code and file names.
- Never commit secrets. `app/preview.keystore` is public on purpose and must only sign preview builds.
- Keep the existing copyright headers. New files don't need one.

## Pull requests

- Keep each one small and independent, branched from `main`.
- Say what you tested and what still needs a real device. The checks build the iOS app only when `iosApp`, `iosMain` or the build setup changes, and never run it.
