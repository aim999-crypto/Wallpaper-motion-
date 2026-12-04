# Ziggle Motion Wallpaper

A starter Android Kotlin project for a gyroscope-driven live wallpaper.

## Included
- Import a photo from device storage
- Android live wallpaper service
- Gyroscope-driven parallax movement
- A subtle whole-image wobble response
- GitHub Actions workflow to build a debug APK

## Build on GitHub
1. Create a GitHub repository named `Ziggle-Motion-Wallpaper`.
2. Upload the contents of this folder to the repository root (not the containing folder).
3. Open **Actions** and run **Build Android APK**, or push to `main`.
4. Open the completed workflow run and download the `Ziggle-Motion-Wallpaper-debug` artifact.
5. Extract the artifact ZIP and install `app-debug.apk` on your Android phone.

## Build locally
Requires JDK 17 and Android SDK platform 35:
```bash
gradle :app:assembleDebug
```

## Notes
This is a functional starter, not a finished editor. The current version applies motion to the wallpaper image as a whole. Per-area brush selection, masking, independent depth layers, sensitivity controls, and advanced wobble tuning are not implemented yet. The Android system displays its own wallpaper preview/confirmation screen.
