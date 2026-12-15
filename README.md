<p align="center">
  <img src="icon.png" alt="Toolet icon" width="120" />
</p>

# Toolet

Toolet is an Android app that performs the simplest functions of a todo list.

Keep several lists in one place: give each one a name, add tasks one by one, and move between lists with a swipe. Everything you type is saved on the device automatically and is there the next time you open the app.

## Screenshots

| | |
|:---:|:---:|
| <img src="Screenshot_2026-12-15-23-00-00-575_com.example.todolist.jpg" alt="Main list screen" width="260" /> | <img src="Screenshot_2026-12-15-23-00-04-430_com.example.todolist.jpg" alt="Lists panel" width="260" /> |
| <img src="Screenshot_2026-12-15-23-00-06-649_com.example.todolist.jpg" alt="Switching between lists" width="260" /> | <img src="Screenshot_2026-12-15-23-00-17-257_com.example.todolist.jpg" alt="Several lists in the panel" width="260" /> |
| <img src="Screenshot_2026-12-15-23-00-18-914_com.example.todolist.jpg" alt="Expanded list view" width="260" /> | |

The gallery shows the main screen, the bottom panel used to create and switch lists, and the full-screen expanded list view.

## Features

- Multiple named lists; rename a list in the expanded view.
- A new task row appears only after the previous one has text, so the screen stays tidy.
- Delete a task row with the `X` button; delete a whole list from the bottom panel.
- Swipe left or right to switch lists; pull up the bottom panel to create a new one.
- Tap a list to expand it to the full screen. Close it with the close button, the Back button, or a double tap.
- Automatic local saving with DataStore Preferences, with smooth animations throughout.
- Material 3 design with dynamic color on Android 12+ and support for the system dark theme.

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- AndroidX DataStore Preferences for local storage
- Minimum SDK: 21 (Android 5.0); target SDK: 35
- AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01

## Build and install

Open the project in Android Studio and run the `app` configuration, or build it from a terminal with Gradle and JDK 17+ installed:

```bash
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
