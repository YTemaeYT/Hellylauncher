# ETERNITY — Unity prototype

This is the Unity project module for **ETERNITY**, kept alongside the existing HellyLauncher and HellyVisuals projects.

## Open in Unity
- Unity 6 editor with Android Build Support.
- Open the `ETERNITY/` directory as a Unity project.
- In the editor choose **ETERNITY → Generate Prototype Scene**.
- Press Play. PC: WASD, hold RMB and move the mouse to orbit, Space to jump, LMB or J to attack. Android: on-screen movement and action buttons.

## Android APK via GitHub Actions
The workflow at `.github/workflows/eternity-android.yml` builds this project folder and uploads an APK artifact. Configure repository secrets:
- `UNITY_LICENSE`
- `UNITY_EMAIL`
- `UNITY_PASSWORD`

Then run **Actions → Build ETERNITY Android APK**.

## Current scope
This is an early playable prototype: placeholder environment, third-person controller, camera, simple training target, HUD and basic touch controls. It is **not** the complete MMO. Character art, animation, production world, online backend, persistence, multiplayer networking and content still need development and testing.
