# Firebase Setup Guide

The repository ships with a **placeholder** `app/google-services.json` so the project opens and
Gradle-syncs out of the box. Replace it with your own before running against real data.

## 1. Create a Firebase project

1. Go to the [Firebase Console](https://console.firebase.google.com/) → **Add project**.
2. Name it (e.g. "Smart E-Learning") and finish the wizard (Google Analytics is optional).

## 2. Register the Android app

1. In the project, click **Add app → Android**.
2. Package name: `com.l2m.elearning` (must match `applicationId` in `app/build.gradle.kts`; note
   the debug build type uses the same id, no `.debug` suffix, so one registered app covers both).
3. Download the generated `google-services.json` and replace
   `app/google-services.json` in this repo with it.

## 3. Enable Firebase products

In the Firebase Console, enable:
- **Authentication** → Sign-in method → **Email/Password**.
- **Firestore Database** → Create database (start in production mode; rules are provided).
- **Cloud Messaging** → no extra setup needed beyond having the app registered; a channel is
  created client-side by `ELearningApp`.
- **Storage** — **optional**. As of late 2024, Cloud Storage for Firebase requires the **Blaze**
  (pay-as-you-go) billing plan, even though its free tier remains generous. Rather than force that
  requirement on every developer trying this project, profile picture uploads are implemented
  device-locally instead (see `data/local/LocalImageStore.kt`) — the picked image is copied into
  the app's private internal storage and its local path is saved on the user's Firestore document.
  This works out of the box with zero billing setup; the trade-off is the photo isn't visible to
  other users (e.g. in review avatars) and doesn't sync across devices. If you'd rather have real
  cloud-hosted avatars, upgrade to Blaze, enable Storage, publish `storage.rules`, and swap
  `LocalImageStore` back for a `StorageSource`-based implementation in `UserRepositoryImpl`.

## 4. Deploy security rules & indexes

With the [Firebase CLI](https://firebase.google.com/docs/cli) installed and authenticated
(`firebase login`), from the repo root:

```bash
firebase use --add            # select your Firebase project once
firebase deploy --only firestore:rules,firestore:indexes
```

This publishes `firestore.rules` and `firestore.indexes.json`. (`storage.rules` is included in the
repo for when/if you enable Storage on Blaze — deploy it with `--only storage` at that point.)

Alternatively, you can paste `firestore.rules` directly into the Firebase Console under
**Firestore Database → Rules** and click **Publish** — no CLI required.

## 5. Seed sample data (optional, recommended for demos)

```bash
cd sample_data
npm install
```

1. In the Firebase Console → Project Settings → Service Accounts → **Generate new private key**,
   save the downloaded file as `sample_data/serviceAccountKey.json` (already gitignored).
2. Register a test account in the running app (Register screen) and copy its `uid` from
   Firebase Console → Authentication.
3. In `sample_data/notifications.json`, replace every `"REPLACE_WITH_TEST_USER_UID"` with that uid
   so the Notifications screen has data for your test login.
4. Run the seed script:
   ```bash
   node seed.js
   ```
   This populates `categories`, `courses`, `lessons`, `reviews`, and `notifications` with the
   sample catalog described in [`docs/FIRESTORE_SCHEMA.md`](FIRESTORE_SCHEMA.md).

## 6. Run the app

Open the project in Android Studio (Iguana/Koala or newer), let Gradle sync, then Run on an
emulator or device with Google Play services (required for Firebase).

## Notes

- The placeholder `google-services.json` has a bogus API key, so any real Firebase call will fail
  with an authentication/permission error until you swap in your own — this is expected and only
  affects runtime behavior, not compilation.
- `Widget.ELearning.*` styles, Room, and DataStore all work fully offline without Firebase — only
  Auth/Firestore/Storage/FCM-backed screens need the real config.
