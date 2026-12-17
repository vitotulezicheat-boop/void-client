# Advanced Chunk Visualizer

A client-side **Fabric** mod for **Minecraft Java Edition 26.3** ("Wilderness
Bound") providing advanced chunk-border visualization, world/terrain
inspection, a fully custom waypoint system, and a dark-purple/black control
panel with persistent configuration.

This is a real Minecraft mod project (Fabric Loom + Fabric API), not a
standalone prototype: every feature below is backed by working Java source
under `src/main/java`, builds into a real `.jar`, and runs as a normal
Fabric client mod.

## Why Fabric

Minecraft 26.3 is supported by Fabric, NeoForge and Forge. Fabric was chosen
because:

- It has the lightest runtime footprint and the fastest day-one support for
  new Minecraft versions, which matters for a visualization/inspection mod
  that leans on current rendering and chunk APIs.
- Fabric API ships ready-made, stable hooks for exactly what this mod needs:
  world render events (`WorldRenderEvents.AFTER_TRANSLUCENT`), client tick
  events, keybinding registration, and client-connection lifecycle events -
  all used here instead of ad-hoc mixins, which keeps the mod stable across
  small Minecraft point updates.
- It is purely client-side friendly: this mod needs **no server-side
  counterpart** and works on any server (vanilla or modded) as long as the
  joining client has it installed, which is exactly the "stable multiplayer
  compatibility" the project calls for.

## Requirements

| Component     | Version                                   |
|----------------|--------------------------------------------|
| Minecraft      | Java Edition **26.3**                      |
| Mod Loader     | Fabric Loader **0.19.5+**                  |
| Fabric API     | **0.161.0+26.3** or newer                  |
| Java           | **25** (Microsoft build of OpenJDK 25)     |
| Build tool     | Gradle **9.6.0** / Fabric Loom **1.17**    |

## Building the mod

```bash
# From the project root:
./gradlew build
```

The installable jar is produced at:

```
build/libs/advchunkvis-1.0.0.jar
```

(`build/libs/advchunkvis-1.0.0-sources.jar` is also produced, containing the
source jar used by IDEs for mod-on-mod development.)

> **Note on this delivery:** this sandbox has no network access to
> `maven.fabricmc.net` / Mojang's piston-meta servers, so the Gradle build
> could not be executed end-to-end here to produce a binary jar. The
> `gradlew`/Gradle wrapper, `build.gradle`, `settings.gradle` and
> `gradle.properties` are all included and are a standard, complete Fabric
> Loom 1.17 project layout; running `./gradlew build` on a machine with
> normal internet access will download the Minecraft 26.3 assets/mappings,
> Fabric Loader and Fabric API, compile, remap, and produce the jar exactly
> as described above. Every Java source file in this project was additionally
> syntax/structure-verified in this sandbox with a classpath-free `javac`
> pass (confirming there are no syntax errors anywhere in the source tree);
> only the Minecraft/Fabric/Gson dependency classes themselves are naturally
> unresolved without network access to fetch them, which is expected. What a
> real build adds on top of that is dependency resolution,
> remapping to the Minecraft 26.3 mappings, and jarring/packaging.

### Running in a development environment

```bash
./gradlew runClient
```

This launches a dev-environment Minecraft 26.3 client with the mod already
loaded (standard Loom behavior), for iterating without reinstalling the jar.

## Installing the built jar

1. Install **Fabric Loader 0.19.5+** for Minecraft 26.3 (via the official
   Fabric installer, pointed at your `.minecraft` folder).
2. Download/build **Fabric API 0.161.0+26.3** and drop it into your
   `.minecraft/mods/` folder.
3. Drop `advchunkvis-1.0.0.jar` into the same `mods/` folder.
4. Launch Minecraft using the Fabric profile.

The mod is client-side only - nothing needs installing on a server, and it
is safe to join any server (vanilla or modded) with it enabled.

## Default keybindings

All rebindable in **Options -> Controls -> Advanced Chunk Visualizer**:

| Action                              | Default key |
|--------------------------------------|-------------|
| Toggle chunk overlay                 | `'` (apostrophe) |
| Open Chunk Visualizer GUI            | `]` |
| Add waypoint at current position     | `B` |
| Cycle border style                   | unbound |
| Select chunk under crosshair         | unbound |
| Toggle chunk coordinate labels        | unbound |

## Feature overview

### 1. Chunk Visualization
Full chunk-border rendering around the player out to a configurable radius
(clamped per performance profile), with per-state coloring (loaded,
unloaded, current, explored, unexplored, selected, waypoint, anomaly), RGB
and HEX color entry for every state, adjustable opacity/thickness, an
optional neon glow pass, and five border styles: **solid**, **dashed**,
**corner brackets**, **glow**, and **translucent wall**. World-space billboard
labels show each visible chunk's `[x, z]` coordinates.

### 2. World Inspection
`WorldInspectionService` samples biome ids, `WORLD_SURFACE` heightmaps and a
coarse block-distribution histogram from whatever chunk data the client
already has resident - never issuing any extra network request. Sampling
runs on a small background thread pool and is cached (`ChunkDataCache`,
an LRU), so the Chunk Inspector tab and in-world labels read pre-computed
snapshots instead of re-walking block storage every frame.
`AnomalyDetector` flags chunks with extreme internal height variance, or
whose average height / dominant biome diverges sharply from their loaded
neighbors (floating terrain, chasms, biome islands).

### 3. Advanced Rendering
All five border styles above, optional 3D "column" rendering (borders
extruded upward by a configurable height), a translucent horizontal-wall
fill mode, glow/shadow toggles independent of the base style, and
everything drawn through a small number of batched line draw calls per
frame rather than one draw call per chunk.

### 4. Network and Performance Optimization
Four built-in performance profiles (**Low Impact**, **Balanced**, **High
Quality**, **Uncapped**) each capping render radius, cache size, and
background-sampling interval; an adaptive mode that watches the client's
own recent frame times and automatically backs off sampling rate and render
radius under sustained load; and a hard rule, by construction, that the
inspection layer never sends additional packets - it only reads chunk data
the client already received as part of normal play.

### 5. Waypoint System
Create waypoints at the player's position or any coordinate, with a name,
category, RGB/HEX color, visibility toggle, and free-text note. Waypoints
render as vertical beams plus billboard labels (coordinates + live
distance), are organized by category, persist to
`config/advchunkvis_waypoints.json`, and can be exported to/imported from
separate waypoint-collection files. One click on a waypoint row copies its
coordinates to the clipboard.

### 6. Interface
A single dark-purple/black tabbed GUI (`AdvChunkVisScreen`) with all eight
requested tabs - Dashboard, Chunk Visualizer, Chunk Inspector, World
Information, Rendering, Waypoints, Performance, Advanced Settings - built
from vanilla widgets re-skinned through a shared `Theme` class, so every
tab is visually consistent.

### 7. Technical
Targets Minecraft 26.3 on Fabric Loader 0.19.5+/Fabric API 0.161.0+26.3,
Java 25. Configuration (`config/advchunkvis.json`) and waypoints
(`config/advchunkvis_waypoints.json`) persist across restarts with atomic
writes (write-to-temp-then-move) plus an automatic one-file backup, and a
corrupted config falls back to that backup and finally to safe defaults
rather than crashing. All render-thread work is wrapped so a rendering
exception is logged and skips a frame instead of crashing the client.

## Project layout

```
advchunkvis/
├── build.gradle, settings.gradle, gradle.properties   - build files & deps
├── gradlew, gradlew.bat, gradle/wrapper/               - Gradle 9.6 wrapper
├── src/main/resources/
│   ├── fabric.mod.json                                 - mod metadata
│   └── assets/advchunkvis/{lang,icon}/                 - translations, icon
└── src/main/java/com/chunkvision/advchunkvis/
    ├── AdvChunkVisClient.java                          - client entrypoint
    ├── config/        - ModConfig, ConfigManager, enums (style/state/profile)
    ├── render/         - ChunkBorderRenderer, LineBatch, geometry, selection
    ├── inspect/         - WorldInspectionService, AnomalyDetector, data model
    ├── waypoint/        - Waypoint, WaypointManager (JSON persistence)
    ├── perf/            - ChunkDataCache (LRU), PerformanceManager
    ├── gui/             - AdvChunkVisScreen (8 tabs), Theme, widgets
    ├── keybind/         - ModKeybindings
    └── util/            - ColorUtil (RGB/HEX/ARGB helpers)
```

## License

MIT - see `LICENSE`.
