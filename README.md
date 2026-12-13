# Smart Home Manager (Android — Java 17)

Centralized multi-home household operations and asset management Android application built in **Java 17**, **Material Design 3**, **MVVM + Clean Architecture**, **Room**, **WorkManager**, and **Firebase** (Auth, Firestore, Storage, FCM, App Check, Crashlytics, Analytics).

## Current Phase
- **Completed**: Phase 1 — Project Foundation & Authentication
- **Next**: Phase 2 — Multi-Home & Family Management

## Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- JDK 17 (configured in Gradle `compileOptions` for Java 17)
- Android SDK 35 (compileSdk/targetSdk 35, minSdk 26)
- Firebase Project with Authentication (Email/Password + Google), Cloud Firestore, and Firebase Storage enabled

## Firebase Setup
1. Create a Firebase project at the Firebase Console and register an Android app with package name `com.smarthomemanager.app` (and `com.smarthomemanager.app.debug` for debug builds).
2. Download `google-services.json` and place it at `app/google-services.json` (use `app/google-services.json.template` as reference).
3. Copy your Web Client ID from Firebase Authentication -> Sign-in method -> Google into `app/src/main/res/values/strings.xml` (`default_web_client_id`).
4. Deploy Firestore & Storage rules and indexes from `firebase/`:
   ```bash
   cd firebase
   firebase deploy --only firestore:rules,firestore:indexes,storage:rules
   ```

## Build & Test Commands
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
