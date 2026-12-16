# Stage 6 — Block Outline geometry foundation

Added `BlockOutlineGeometry`, a renderer-independent geometry builder for a selected unit block. It produces:

- all 12 cube-edge segments;
- translucent top-face tint quad;
- configurable symmetrical top-face dot grid;
- optional ground-level diamond perimeter;
- selected-face translucent glass quad and border;
- four bold L-shaped corner brackets;
- solid center dot, three purple arc segments, then three white arc segments.

The builder accepts block coordinates and a selected face, emits immutable world-space primitive lists, and keeps each visual layer independently switchable. Coordinates are intentionally world-space; a Minecraft render adapter must convert them to camera-relative coordinates and submit the primitives through the 26.3 render pipeline.

## Verification

`tools/BlockOutlineGeometryCheck.java` is a dependency-free test harness. Compile and run it with Java 21 or newer:

```sh
javac -d build/geometry-check src/main/java/dev/ultimatelarp/client/BlockOutlineGeometry.java tools/BlockOutlineGeometryCheck.java
java -cp build/geometry-check BlockOutlineGeometryCheck
```

Expected output begins `PASS:`. This verifies geometry construction only, not Minecraft rendering.

## Not yet implemented

- Fabric 26.3 world-render event adapter and camera-relative submission;
- actual target-block/selected-face extraction;
- depth, occlusion, transparency and line-width validation in game;
- in-game visual testing and performance profiling.

Accordingly, Block Outline remains catalogue-specified and its runtime toggle remains unavailable. No in-game renderer completion is claimed.
