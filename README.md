# StudyFlow — Smart Student Planner

StudyFlow is a native Android study planner built with **Kotlin**, **Jetpack Compose**, and **Material 3** for the Vibe Coding & AI Agents, Batch 20 — Session 18 assignment.

## Features

- Dashboard with today's date, greeting, task totals, completion progress, and tasks due today.
- Create and edit tasks with title, subject, description, due date, and priority.
- Mark tasks complete or pending; delete tasks with confirmation.
- Search tasks by title or subject and filter by All, Pending, and Completed.
- Manage subjects, view subject-specific tasks, and add tasks directly to a subject.
- Profile screen with task statistics and reset option.
- Offline-first local persistence using Android SharedPreferences.
- Dark navy and purple Material 3 interface with bottom navigation.

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- ViewModel + StateFlow
- SharedPreferences + JSON
- Minimum Android SDK: 24

## Run locally

1. Clone this repository:
   ```bash
   git clone https://github.com/Zoya12-design/Andriod-App.git
   ```
2. Open the cloned folder in Android Studio.
3. Allow Gradle sync to finish.
4. Start an Android emulator (or connect a phone with USB debugging enabled).
5. Select the `app` run configuration and press **Run**.

## Build the debug APK

In Android Studio, choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Or run on Windows:
```powershell
.\gradlew.bat assembleDebug
```

Or on macOS/Linux:
```bash
./gradlew assembleDebug
```

The installable debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

Install it on a connected Android device with:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```


## Latest CI build

The Android debug APK was successfully built by GitHub Actions on the `main` branch.

- **Build status:** Successful
- **Build workflow:** [Android CI](https://github.com/Zoya12-design/Andriod-App/actions/runs/51940792350)
- **Download APK:** Open the successful workflow run above, scroll to **Artifacts**, and download **StudyFlow-debug-apk**. Extract the ZIP to get `app-debug.apk`.
- **Artifact retention:** GitHub Actions artifacts are temporary and expire according to the repository's Actions retention settings. For permanent public distribution, publish the APK as a GitHub Release asset.

## Screenshots

Add the app's real device/emulator screenshots to `docs/screenshots/` and reference them here once committed. Suggested filenames:

- `docs/screenshots/home-dashboard.png`
- `docs/screenshots/profile-screen.png`

## Assignment submission

Submit:
1. Screenshots of StudyFlow running on an Android emulator or phone.
2. The generated `.apk` file (not an AAB).
3. A brief description of the app idea and its core features.

## App description

StudyFlow is an offline student productivity app that helps learners organize study tasks by subject, set due dates and priorities, track completed and pending work, and monitor overall progress. Tasks and subjects are saved locally on the device, so no account or internet connection is required.

---
Created for **Vibe Coding & AI Agents — Batch 20, Session 18**.
