# HellyLauncher

Android Minecraft launcher project, purple theme.

## Current prototype
- Jetpack Compose interface with Home, Versions, Mods, Files and Settings pages
- Fabric / Vanilla selector
- Fetches game version names from Fabric Meta API
- Android system folder picker for a user-selected .minecraft directory
- Layout editor toggle placeholder

## Build
GitHub Actions builds a debug APK on every push to main and on manual workflow dispatch.
Open Actions, select "Build HellyLauncher APK", and download the "HellyLauncher-debug-apk" artifact after the run succeeds.

## Current limitations
This is an early UI prototype, not yet a full Minecraft runtime launcher. It does not install Vanilla/Fabric game files, download Java runtime, manage mod JARs, or launch Minecraft. The layout editor toggle is a placeholder.
