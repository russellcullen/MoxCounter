# MoxCounter

[![Build Status](https://app.bitrise.io/app/c897bd7a-4846-4fb3-881c-b3c8f033fc78/status.svg?token=nJAxJmpTXb1WeVq83Zw_cw&branch=main)](https://app.bitrise.io/app/c897bd7a-4846-4fb3-881c-b3c8f033fc78)

A life counter app for **Magic: The Gathering**, built with [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html) and [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/). One shared codebase, native apps on Android and iOS.

---

## Features

- **2–6 players** with flexible board layouts (4 and 6 player layouts with/out endcap)
- **Commander damage tracking** — record damage dealt per opponent per player
- **Dice roller** — d2, d4, d6, d8, d10, d12, and d20
- **Tap to adjust life** — tap for ±1, hold for pulses of ±5
- **Per-player color coding** for quick identification across the table
- **Screen stays on** during play on both platforms

## Platform Support

| Platform | Min Version |
|----------|-------------|
| Android  | 6.0 (API 23) |
| iOS      | 16.0 |

## Tech Stack

- **Kotlin Multiplatform** — shared business logic and UI
- **Compose Multiplatform** — shared Compose UI across Android and iOS
- **Material 3** — theming and components

## Building

**Android** — open in Android Studio and run the `:app` target.

**iOS** — open `iosApp/iosApp.xcodeproj` in Xcode. The shared Kotlin framework is compiled automatically via a Gradle build phase before each Xcode build.
