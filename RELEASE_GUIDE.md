# Release & Deployment Guide — Smart Home Manager v1.0.0

## 1. Firebase Backend Setup
1. Place your Firebase Console `google-services.json` at `app/google-services.json`.
2. Update `default_web_client_id` in `app/src/main/res/values/strings.xml`.
3. Deploy Firestore rules, indexes, Storage rules, and Cloud Functions:
   ```bash
   cd firebase/functions && npm install && cd ..
   firebase deploy --only firestore:rules,firestore:indexes,storage:rules,functions
   ```

## 2. Release Keystore & Signing
Generate a release keystore outside version control:
```bash
keytool -genkey -v -keystore smart-home-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias smarthome
```
Configure signing in Android Studio (**Build -> Generate Signed Bundle / APK**) or via Gradle signing environment variables.

## 3. Build Release APK & Play Store AAB
```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
./gradlew bundleRelease
```
Outputs:
- APK: `app/build/outputs/apk/release/app-release.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`
