# Build Installable Android APK for PUZZLEVERSE

## Option 1 — Free Cloud Build (No Android Studio Needed)
1. Create a new GitHub repository and upload the contents of this folder.
2. Open the **Actions** tab on GitHub and wait ~2 minutes for **Build PUZZLEVERSE Android APK** to finish.
3. Download the **PUZZLEVERSE-debug-apk** artifact, unzip `app-debug.apk`, and install it on your Android phone.

## Option 2 — Local Build in Android Studio
1. Open this folder in **Android Studio**.
2. Wait for Gradle Sync to finish.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Copy `app/build/outputs/apk/debug/app-debug.apk` to your Android device and install.
