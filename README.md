# Foundry Trails

Native Android/OpenGL ES prototype for a third-person factory automation game.

## Controls
- Drag on the left half: move the worker.
- Drag on the right half: orbit the camera.
- **BUILD**: places the next machine (extractor, conveyor, smelter, storage) in front of the worker.

## Build a debug APK

Run:

`./build-debug.sh`

Each successful build publishes the current installable APK here:

`dist/FoundryTrails-debug.apk`

Open that file on the Galaxy S24 and confirm Android's update prompt. It replaces the existing Foundry Trails installation because every debug build uses the same application ID and debug signing key. Android requires this confirmation; a regular app cannot silently update itself.

The original Gradle output remains at `app/build/outputs/apk/debug/app-debug.apk`.
