# Stage 7 — Skeleton geometry foundation

Added `SkeletonGeometry`, a renderer-independent pose-to-primitive builder for the existing Skeleton module. It supports both specified styles:

- `FLAT_STICK`: 15 connected bones plus a head marker.
- `ARTICULATED_3D`: the same bone structure with 16 articulated joints, including a larger head joint.

The options model exposes RGB/ARGB colors, opacity, line thickness, joint radius, glow, outline and fill configuration. Glow and outline are emitted as separate render layers so a future renderer can composite them independently. The pose adapter must supply the 16 world-space joint positions; no player detection, scanning, or anti-cheat behavior is involved.

## Verification

Dependency-free Java check:

```sh
javac -d build/skeleton-check src/main/java/dev/ultimatelarp/client/SkeletonGeometry.java tools/SkeletonGeometryCheck.java
java -cp build/skeleton-check SkeletonGeometryCheck
```

Expected output: `PASS: 15 articulated bones, optional outline/glow layers, 16 joints, flat stick style, and opacity.`

The check passed on the available Java runtime.

## Not yet implemented

- Fabric entity-render integration and live player pose extraction;
- camera-relative conversion and line/joint submission;
- depth/occlusion behavior and in-game performance validation;
- in-game verification of both skeleton styles and animation.

Therefore Skeleton remains `specified` in the catalogue and cannot be enabled as a completed in-game feature. This stage adds the geometry foundation only. Both editions retain the module entry and its original visual-only classification.
