# Fix Warnings in MainActivity.java

This plan addresses the deprecation warning for `overridePendingTransition` in `MainActivity.java` by replacing it with a modern, backward-compatible approach using `ActivityOptionsCompat`.

## Proposed Changes

### [MainActivity.java](file:///C:/Users/oscar/OneDrive/Escritorio/Sistemas Operativo Steam OS/app/src/main/java/com/SOSteamos/androidapp/MainActivity.java)

#### [MODIFY] [MainActivity.java](file:///C:/Users/oscar/OneDrive/Escritorio/Sistemas Operativo Steam OS/app/src/main/java/com/SOSteamos/androidapp/MainActivity.java)
- Add `import androidx.core.app.ActivityOptionsCompat;`.
- Replace `overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);` with `ActivityOptionsCompat.makeCustomAnimation(...)` passed to `startActivity(...)`.

## Verification Plan

### Automated Tests
- Run `gradle_build(commandLine="app:compileDebugJavaWithJavac")` to ensure the project still compiles without warnings in `MainActivity.java`.

### Manual Verification
- Deploy the app and verify that transitions between screens (Integrantes, Fundamentales, Proyecto, and Logout) still have the fade animation.
