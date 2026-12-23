# Foundry Trails

Native Android/OpenGL ES prototype for a third-person factory automation game.

## Controls
- Drag on the left half: move the worker.
- Drag on the right half: orbit the camera.
- **BUILD**: places the next machine (extractor, conveyor, smelter, storage) in front of the worker.

## Download and install

Download the install file directly: [FoundryTrails.apk](https://github.com/dex1988/Game1/raw/refs/heads/main/downloads/FoundryTrails.apk)

Open the downloaded file on your Galaxy S24 and confirm Android's install/update prompt. After every project push, GitHub builds a new `FoundryTrails.apk` and puts it in the repository's `downloads` folder.

The file appears after the next project push finishes building. Android requires you to confirm installation; a normal app cannot silently update itself.

## Build locally

Run `./build-debug.sh`. A successful local build publishes `dist/FoundryTrails-debug.apk`.
