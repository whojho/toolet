<p align="center">
  <img src="icon.png" alt="Toolet icon" width="120" />
</p>

# Toolet

Toolet is an Android app that performs the simplest functions of a todo list.

Keep several lists in one place: give each one a name, add tasks one by one, and move between lists with a swipe. Everything you type is saved on the device automatically and is there the next time you open the app.

## Screenshots

<p align="center">
  <a href="Screenshot_2026-12-15-23-00-00-575_com.example.todolist.jpg"><img src="Screenshot_2026-12-15-23-00-00-575_com.example.todolist.jpg" alt="Main list screen" width="170" /></a>
  <a href="Screenshot_2026-12-15-23-00-04-430_com.example.todolist.jpg"><img src="Screenshot_2026-12-15-23-00-04-430_com.example.todolist.jpg" alt="Lists panel" width="170" /></a>
  <a href="Screenshot_2026-12-15-23-00-06-649_com.example.todolist.jpg"><img src="Screenshot_2026-12-15-23-00-06-649_com.example.todolist.jpg" alt="Switching between lists" width="170" /></a>
  <a href="Screenshot_2026-12-15-23-00-17-257_com.example.todolist.jpg"><img src="Screenshot_2026-12-15-23-00-17-257_com.example.todolist.jpg" alt="Several lists in the panel" width="170" /></a>
  <a href="Screenshot_2026-12-15-23-00-18-914_com.example.todolist.jpg"><img src="Screenshot_2026-12-15-23-00-18-914_com.example.todolist.jpg" alt="Expanded list view" width="170" /></a>
</p>

The gallery shows the main screen, the bottom panel used to create and switch lists, and the full-screen expanded list view.


## Build and install

Open the project in Android Studio and run the `app` configuration, or build it from a terminal with Gradle and JDK 17+ installed:

```bash
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.
