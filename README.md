# Mox Counter

[![PR checks](https://github.com/russellcullen/MoxCounter/actions/workflows/pr-checks.yml/badge.svg?branch=main)](https://github.com/russellcullen/MoxCounter/actions/workflows/pr-checks.yml?query=branch%3Amain)

A life counter for **Magic: The Gathering** on Android and iOS. Put one phone in the middle of the table and it tracks life and commander damage for 2–6 players.

Both apps share a single codebase, UI included, built with [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/).

<p align="center">
  <img src="docs/images/board.png" width="30%" alt="A four-player game, with each tile turned to face its player">
  <img src="docs/images/commander-damage.png" width="30%" alt="A player's tile turned into commander damage counters, with a block for each player's color">
  <img src="docs/images/six-players.png" width="30%" alt="A six-player game with one player at zero life, shown as an outlined tile with a skull">
</p>

## Features

**Life tracking**
- Tap the right or left half of your tile for ±1. Hold for repeated steps of ±5.
- A running total (such as `-7`) shows your recent change, then clears after a short pause.
- At zero life, a tile is visibly marked as dead. You can still add life to undo a mistake.

**Commander damage**
- Tap the crowned skull to turn your tile into a counter for each commander, including your own if someone takes control of it. Everyone else can keep playing.
- Tap a color to add 1 or hold it for 5. The minus button switches to removing.
- Damage comes off your life total automatically, and color-coded badges on your tile show who dealt it.

**Table setup**
- Tap the gem on the board to start a new game or roll dice.
- 2–6 players, with each tile rotated to face the person using it.
- With 4 or 6 players, choose between everyone along the sides or a seat at each end of the table.
- While the menu is open, tap the palette on your tile to pick its color. If someone already has that color, you trade.
- Start at 20, 30, 40 or 60 life. The app opens ready for a four-player Commander game at 40.

**Extras**
- Starting a new game sweeps a highlight around the table and stops on a random player, which is handy for deciding who goes first.
- Roll a d2, d4, d6, d8, d10, d12 or d20 with one tap.
- The game continues where you left off when you reopen the app.
- The screen stays on while the app is open.
- No accounts, ads or network access.

### Current limitations

- The app does not apply the 21 commander damage rule. It outlines a commander that has dealt you 21 or more, and players make the call.

## Platform support

| Platform | Minimum version |
|----------|-----------------|
| Android  | 7.0 (API 24)    |
| iOS      | 16.0            |

## Getting started

You need JDK 21 and the Android SDK. Building for iOS also requires a Mac with Xcode.

**Android:** open the project in Android Studio and run the `app` configuration, or install a debug build on a connected device:

```bash
./gradlew :app:installDebug
```

If a pull request can affect the Android app, you can try it without building it: use the download link in its comments or, for a pull request from a fork, on its workflow run's page. You need to be signed in to GitHub, and builds are kept for 14 days. The build installs next to the store version as "Mox Preview".

**iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme. An Xcode build phase calls Gradle to compile the shared framework, so there is no separate step. To run on a physical device, select your own development team under Signing & Capabilities.

## Architecture

Nearly all of the code is in `shared`. The two apps are thin hosts that open a window, keep the screen awake and display the same root composable, `MoxCounterApp`.

```mermaid
flowchart TD
    android["app<br/>MainActivity"] --> root
    ios["iosApp<br/>SwiftUI + MainViewController"] --> root
    subgraph shared["shared (commonMain)"]
        root["MoxCounterApp"] --> screen["GameScreen"]
        screen --> board["GameBoard"]
        state["GameState"] -- "state" --> board
        board -- "events" --> state
        board --> grid["LayoutGrid + PlayerView"]
        board --> dialogs["Dialogs"]
    end
```

| Path | Contents |
|------|----------|
| `shared/src/commonMain` | Game rules, all UI, theme, icons and strings |
| `shared/src/{android,ios,jvm}Main` | Platform-specific implementations |
| `shared/src/commonTest` | Shared tests, including UI tests |
| `app` | Android host app and instrumented tests |
| `iosApp` | iOS host app and Xcode project |

Inside `commonMain`, `game` holds the rules, players and layouts. `ui/board` holds the table, screen state and dialogs, `ui/player` holds a single player's tile, and `ui/theme` holds the theme and dimensions.

### How state flows

[`GameState`](shared/src/commonMain/kotlin/dev/russellcullen/moxcounter/ui/board/GameState.kt) is the single source of truth for the current game and the open dialog. Its properties are Compose state with private setters, so every change goes through a method such as `changeLife` or `startNewGame`. The game itself is an immutable [`Game`](shared/src/commonMain/kotlin/dev/russellcullen/moxcounter/game/Game.kt) with the players, the layout and the rules for changing them.

State goes down to composables as immutable values, and events come back up as callbacks. When a player taps their tile, `PlayerView` reports only the change, such as -1. `GameState` applies it to the latest `Game`, so quick changes can't overwrite each other.

## Technical decisions

**Share the UI as well as the logic.** Most of a life counter is its interface: rotated tiles, custom gestures and animation. Sharing only the logic would have meant building the hard part twice. The cost is that the iOS app uses Material components instead of native iOS controls.

**Use a plain state holder.** With one screen and no data layer, `GameState` is an ordinary class kept with `rememberSaveable`. There is no ViewModel, navigation library or dependency injection framework. Earlier Android-only versions used Hilt and Jetpack Navigation. The move to multiplatform dropped both: Hilt had nothing to inject, and the Navigation library in use had no iOS support. A small `Saver` lets the game survive Android recreating the activity. That state is lost once the app is closed, so both apps also write the game to storage through the `GameStore` interface: `SharedPreferences` on Android and `NSUserDefaults` on iOS.

**Derive life totals.** `Player` stores life and commander damage separately and calculates the displayed total from them. Correcting a commander damage entry therefore corrects the life total too, and the two can't drift apart.

**Rotate during layout.** Rotating a composable only when it is drawn leaves it measured for its original shape. [`LayoutGrid`](shared/src/commonMain/kotlin/dev/russellcullen/moxcounter/ui/board/LayoutGrid.kt) uses a custom layout modifier that swaps the width and height constraints before measuring side-facing tiles. `PlayerView` can then be written as if it were always upright.

**Handle tap and hold in a custom modifier.** [`CounterButtonOverlay`](shared/src/commonMain/kotlin/dev/russellcullen/moxcounter/ui/player/CounterButtonOverlay.kt) pairs the standard `clickable` with a small `Modifier.Node` that repeats while held. It sees pointer events before `clickable` does and consumes the release after a hold, so letting go never adds an extra ±1.

**Keep the board in portrait.** Android ignores an app's portrait setting on large screens. In a landscape window the board is laid out as if in portrait and then turned, so tiles keep their shape and players keep their seats.

**Keep platform code small.** The shared code has two `expect`/`actual` declarations: Android 12's dynamic color, and which way to turn the board in landscape. Other platforms use the standard Material color scheme and a fixed direction. The theme is always dark, and player colors are fixed so they look the same on every device.

**Include a JVM target for tests.** `shared` also compiles for the desktop JVM. No desktop app ships from it. It lets the shared unit tests run without an emulator or simulator.

## Testing

```bash
# Shared tests (no device needed)
./gradlew :shared:jvmTest

# Android tests (needs a device or emulator)
./gradlew :app:connectedDebugAndroidTest

# Check formatting (use formatKotlin to fix it)
./gradlew lintKotlin
```

The shared tests cover the game rules as well as the board, dialogs and controls. They run on the desktop JVM, so they need no emulator. The Android tests cover what only a device can show: that the app launches, and that a game is still there after a relaunch.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Coding agents should also read [AGENTS.md](AGENTS.md).

## Privacy

Mox Counter collects no data. See the [privacy policy](PRIVACY.md).

## License

Mox Counter is available under the [Apache License 2.0](LICENSE).

## Disclaimer

Mox Counter is an unofficial fan project. It is not affiliated with or endorsed by Wizards of the Coast. Magic: The Gathering is a trademark of Wizards of the Coast LLC.
