# 7xBooster

Android game-profile companion built with Kotlin and Jetpack Compose.

## Current MVP
- Dark Android interface.
- Detects installed Free Fire and Free Fire MAX packages.
- Separate local profile values for each detected game.
- Saves profile values on-device.
- Launches the selected game.

## Important Android limitation
A normal Android app cannot universally change another game's internal sensitivity, alter a specific on-screen control, or tune its aim-drag behavior. The sliders in this MVP are saved reference values only. 7xBooster does not inject touches, automate gameplay, modify game files, or promise an in-game advantage.

## Build
1. Open this repository in Android Studio.
2. Install Android SDK 35 and JDK 17.
3. Let Gradle sync.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

The APK will be created under `app/build/outputs/apk/debug/`.

## Package
`com.sevenxseven.booster`

## Tech
- Kotlin
- Jetpack Compose
- Gradle Kotlin DSL
