# Installation Guide

## Prerequisites

- Android Studio Iguana (2023.2.1) or newer
- JDK 17 (bundled with recent Android Studio)
- Android SDK Platform 34, Build-Tools 34+
- A physical device or emulator running Android 7.0 (API 24) or higher, with Google Play services
  (required for Firebase Auth/Firestore/Storage/Messaging)
- (Optional, for sample data) Node.js 18+ and the [Firebase CLI](https://firebase.google.com/docs/cli)

## Steps

1. **Open the project**
   - Android Studio → *Open* → select the `E-Learning Mobile Application` folder (the one
     containing `settings.gradle.kts`).
   - Let Gradle sync finish on first open (downloads AGP, Kotlin, and all listed dependencies).

2. **Firebase configuration**
   - A placeholder `app/google-services.json` is already present so sync/build succeeds without
     any setup. For real functionality, follow [`FIREBASE_SETUP.md`](FIREBASE_SETUP.md) to swap in
     your own project's config, enable Auth/Firestore/Storage/Messaging, and deploy the provided
     security rules (`firestore.rules`, `firestore.indexes.json`, `storage.rules`).

3. **(Optional) Seed sample data**
   - See [`FIREBASE_SETUP.md`](FIREBASE_SETUP.md) → *Seed sample data*. This gives you ~15 sample
     courses, categories, lessons, reviews, and notifications to browse without manually entering
     data in Firestore.

4. **Build & run**
   - Select the `app` run configuration, choose a device/emulator, and click Run.
   - First launch shows the animated splash, then routes to Login/Register (or straight to Home if
     a session is already cached by Firebase Auth).

5. **Run tests**
   - Unit tests: `./gradlew testDebugUnitTest` (or right-click `app/src/test` → Run in Android
     Studio).
   - Instrumented tests (needs a connected device/emulator): `./gradlew connectedDebugAndroidTest`.

6. **Build a release APK/AAB** (optional)
   - `./gradlew assembleRelease` or `./gradlew bundleRelease`.
   - You'll need to configure your own signing config (`app/build.gradle.kts` → `signingConfigs`)
     before shipping — none is included by default, so an unsigned/debug-signed build is produced
     as-is.

## Troubleshooting

- **"File google-services.json is missing"** — you deleted/moved it; restore the placeholder from
  version control or add your own per `FIREBASE_SETUP.md`.
- **Firebase calls fail at runtime with permission/auth errors** — expected with the placeholder
  config; swap in a real `google-services.json` and enable the corresponding Firebase products.
- **Gradle sync fails on first open** — check your internet connection (Gradle needs to download
  dependencies) and that you're using JDK 17 (Android Studio → Settings → Build Tools → Gradle →
  Gradle JDK).
