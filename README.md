# Glassboard

A Kotlin and Jetpack Compose keyboard for Android with multilingual layouts, clipboard history and text expansion.

[Try the interactive demo](https://glassboard-android.vercel.app) · [Download the signed Android APK](https://github.com/aaryaninvincible/Glassboard/releases/latest)

## New in 1.4.1

Liquid Glass, Hanami and Mooncat use the lake backgrounds from the [interactive demo](https://glassboard-android.vercel.app), with rounded glass keys and matching accent colors. Select the theme again to load its font and spacing preset. The Android keyboard retains its toolbar, predictions and optional emoji key.

Studio opens with a compact typing bar. Use **Hide** to browse more settings and **Show** to try your changes. [View the Android screenshots](https://glassboard-android.vercel.app/#gallery) or [browse the full theme list](https://glassboard-android.vercel.app/#palettes).

## Interactive themes

In **Themes**, choose Liquid Glass for rippling water, Hanami for petals and a fox, or Mooncat for stars and a kitten. Tap keys to wake the companion on the spacebar. Turn off **Scene motion** for a still backdrop. Selecting an interactive theme switches on key boxes and replaces the active background without deleting saved media.

Try Droplet, Crystal, Bamboo or Velvet in the sound picker. In landscape the toolbar starts collapsed to leave room for your keys. Tap the chevron to expand it.

## First typing session

After enabling Glassboard in Android settings, open a notes app. Switch layouts, long-press a letter for accents and try a snippet with sample text. Review the clipboard settings before copying sensitive information.

<p align="center">
  <img src="screenshots/01-main.png" width="280" alt="Glassboard Android custom keyboard">
</p>

## Highlights

- Animated custom keyboard UI with glass, mechanical, and ambient visual styles
- 14+ language layouts plus symbol and emoji panels
- Clipboard history with text and image clips
- Personal dictionary and learned words
- Text snippets and quick expansion tools
- Accent selection, cursor controls, and resizable keyboard geometry
- Wallpaper and live animated keyboard backgrounds
- Light, dark, AMOLED, application-aware, and RGB themes

## Tech Stack

- Kotlin
- Jetpack Compose
- Android Input Method Framework
- Coroutines
- SharedPreferences-backed local settings

## Requirements

- Android 7.0+ (API 24)
- Android Studio with Android SDK 36
- JDK 17

## Build

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

## Install

Enable **Settings → System → Languages & input → On-screen keyboard → Manage on-screen keyboards**, then activate Glassboard and choose it while typing.

## Roadmap

- Cloud-backed dictionaries
- Custom layout editor
- Backup and restore
- Android 16 personalization improvements

## License

License not yet specified. Contributions and reuse should be discussed before commercial use.

## Author

**Aaryan**
