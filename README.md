# Foundry Trails

Native Android/OpenGL ES prototype for a third-person factory automation game.

## Controls
- Drag on the left half: move the worker.
- Drag on the right half: orbit the camera.
- **BUILD**: places the next machine (extractor, conveyor, smelter, storage) in front of the worker.

## Download and install

After every push to `main`, GitHub Actions builds an installable debug APK and attaches it to a GitHub Release.

1. Open [Releases](https://github.com/dex1988/Game1/releases).
2. Open the newest **Foundry Trails Debug** release.
3. Download `app-debug.apk`.
4. Open the downloaded file on your Galaxy S24 and confirm Android's install/update prompt.

The first release appears after the next project push finishes building. Android requires you to confirm installation; a normal app cannot silently update itself.

## Build locally

Run `./build-debug.sh`. A successful local build publishes `dist/FoundryTrails-debug.apk`.
