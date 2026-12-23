# Foundry Trails — Android 3D Factory Automation (Plan)

## Product boundary
Create an original, legally distinct Android game: **Foundry Trails**. It is not a port or recreation of *Schedule I* and uses no names, story, assets, interfaces, or proprietary mechanics from it.

## First playable vertical slice
**Format:** third-person 3D, landscape Android.

**Player goal:** turn raw ore into alloy bars through a small automated production line, then bank the bars to complete a short objective.

### Loop
1. Walk around a small factory yard.
2. Choose a buildable grid cell and place an extractor, conveyor, smelter, or storage crate.
3. The extractor creates ore every few seconds.
4. Correctly connected conveyors transfer ore to the smelter.
5. The smelter turns ore into alloy bars; the crate records delivered bars.
6. Deliver 10 bars to finish the prototype objective and unlock a second pad.

### Scope limits for v0.1
- One map, one resource type, four machine types, and one objective.
- Primitive low-poly meshes and generated materials only.
- No online features, ads, account system, combat, NPCs, vehicles, quests, or copied content.

## Technical direction
Use a Kotlin-based Android project with **libGDX** for the game loop and 3D rendering. It keeps Android integration native while supplying a scene, input, asset, camera, and render abstraction suitable for a small real-time 3D game.

- Android module: lifecycle, immersive landscape mode, Android launch configuration.
- Shared `core` module: simulation and game rendering code.
- Rendering: perspective camera, directional light, simple shadows when device quality allows, instanced-looking primitive meshes.
- World: grid-backed simulation; rendered positions are derived from grid coordinates.
- Save: local JSON snapshot after the core loop is stable.
- Primary test device: Samsung Galaxy S24. Start with a 60 FPS target, then add a 30 FPS quality mode for thermal stability on longer sessions.
- Profile on the S24's 1080 × 2340, high-refresh display; do not assume 120 FPS is sustainable for this first 3D build.

## Input and camera
- Left-side virtual stick: player movement relative to camera direction.
- Right-side drag: orbit camera; pinch: zoom.
- Center reticle / tap: select a build cell or machine.
- Bottom build bar: select machine type; confirm/cancel placement.
- Interact button: open a selected machine's compact status panel.

## System design

### Core data model
- `GridPos(x, z)`, `Direction`, and `MachineType`.
- `ItemType`: `ORE`, `ALLOY_BAR`.
- `Machine`: id, type, grid position, facing, input/output buffers, operating state.
- `WorldState`: grid occupancy, machines, loose items, objective progress, currency.

### Simulation
Run fixed simulation ticks independently of rendering.

- **Extractor:** adds ore to its output buffer on a timer.
- **Conveyor:** advances one item toward its facing neighbor when that neighbor can accept it.
- **Smelter:** accepts ore, processes it on a timer, emits alloy bars.
- **Storage:** accepts alloy bars and increments objective progress.

A single item-transfer phase per tick prevents two machines from claiming the same item. Initial implementation uses buffers and logical links, rather than physics objects moving on belts; a small animated item mesh can visually interpolate the transfer.

### Code layout
```
core/src/.../
  FoundryGame.kt
  screen/FactoryScreen.kt
  world/{WorldState,Grid,Machine,Item}.kt
  sim/{Simulation,ExtractorSystem,ConveyorSystem,SmelterSystem}.kt
  render/{WorldRenderer,MachineRenderer,PlayerRenderer}.kt
  input/{TouchControls,BuildController}.kt
  ui/{Hud,BuildBar,MachinePanel}.kt
android/src/.../
  AndroidLauncher.kt
  AndroidManifest.xml
```

## Milestones
1. **Foundation** — create Gradle project, Kotlin/libGDX modules, Android launcher, landscape configuration, and an empty test scene.
2. **Traversal** — player capsule, terrain, follow/orbit camera, virtual stick, and Android touch calibration.
3. **Building** — grid highlight, placement validation, build bar, four placeholder machines, and remove mode.
4. **Automation** — fixed tick simulation, directional connections, item buffers, visual item transfer, and machine status panels.
5. **Objective and persistence** — storage counter, completion state, simple unlock, save/load snapshot.
6. **Polish and device test** — pause/resume handling, graphics-quality tier, S24 profiling, APK build, and touch/UI tuning.

## APK preview workflow
Every playable milestone will produce an installable **debug APK** for your Galaxy S24:

1. Build with the Gradle `assembleDebug` task after each feature batch.
2. The APK will be at `android/build/outputs/apk/debug/android-debug.apk`.
3. Install that file on the phone to immediately test the current build; debug signing is automatic.
4. Keep release APK/AAB signing out of the prototype phase. It is only needed for distribution.

The project will include a simple build command/script so this repeatable APK step does not require Android Studio.

## Acceptance criteria for the first build
- Installs and starts on an Android device in landscape orientation.
- Player can move and aim the camera using touch controls.
- Player can place and rotate all four machine types only on valid grid cells.
- A valid extractor → conveyor → smelter → storage chain produces 10 alloy bars without manual item movement.
- Invalid or disconnected builds clearly show why production is stopped.
- The objective completes and state is retained after restarting the app.

## Open decisions before implementation
- Final game title and visual theme (industrial sci-fi, cozy workshop, or frontier mining).
- Minimum Android API level: start at API 26 (Android 8) unless the selected libraries require a newer baseline.
- Galaxy S24 is the primary test device; later test a lower-end Android device before release.
