# HellyLauncher

Android launcher for Minecraft: Java Edition, with a Helly purple interface and an Amethyst/Pojav game runtime.

## Engine and build

The Android game engine is built from the open-source [Amethyst-Android](https://github.com/AngelAuraMC/Amethyst-Android) project at the pinned revision in `.github/workflows/build-apk.yml`. The Jux APK supplied to the project is used as a behavior/reference target; it does not contain its original editable source project.

GitHub Actions:
1. Checks out HellyLauncher and the pinned Amethyst engine.
2. Applies Helly branding and launcher changes.
3. Downloads Java runtimes used by the game engine.
4. Builds the Android APK and uploads `HellyLauncher-debug-apk`.

Open the **Actions** tab and download the artifact from the latest successful **Build HellyLauncher APK (Amethyst engine)** run.

## Helly changes

- Purple HellyLauncher home screen.
- Release-only Minecraft version list.
- Fabric installer download from Fabric Meta and Maven, then launch through the built-in Java GUI installer.
- JAR mod installer remains available from the same menu.
- Direct access to the active Minecraft game directory (`.minecraft`).
- Touch-control layout editor with add, move, resize, save, load and reset controls.
- Local profiles can access the game directory and install JARs without requiring Microsoft sign-in first.

## Notes

- Install the Java 8 runtime in the launcher before opening the Fabric installer.
- Fabric installation uses the installer's normal client/profile workflow and writes into the launcher's game directory.
- The APK is a debug build for testing, not a Play Store release.
- The engine and bundled components retain their upstream licenses; see the Amethyst repository and its license files.
