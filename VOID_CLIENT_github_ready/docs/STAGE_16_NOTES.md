# Stage 16 — Detailed cosmetic mesh library

## Added
- `CosmeticModelLibrary` supplies immutable authored low-poly mesh geometry for all six cosmetic families: knife, segmented tail, articulated cape, paired wings, pet and charm.
- Knife geometry has a separate grip, cross-guard and tapered blade; tail and cape use multiple articulated sections; wings use layered membrane geometry; pets have separate body/head/leg/tail parts; charms include a 3D core and torus ring.
- Existing animation clips and stable part names are preserved. `CosmeticRenderBridge.standard(maxDistance)` now constructs the bridge with the detailed model set.
- Mesh validation checks triangle indices, part hierarchy, unique names, nontrivial geometry and animation pose channels.

## Verification
- `CosmeticModelLibraryCheck`: PASS (six detailed rig families).
- `CosmeticRenderBridgeCheck`: PASS (attachment packets, animation transforms, cache reuse/invalidation, visibility and distance culling).
- Catalogue validator: PASS (568 entries; Nova 42 and Bunny 141 remain BOTH; FULL-only 354).

## Important boundary
These are source-level low-poly meshes, not finished artist-authored assets. UV texture atlases, material/shader integration, per-knife model variants, detailed pet species, Minecraft/Fabric render callbacks and live attachment transforms remain outstanding. This stage does not claim visible in-game rendering, JAR builds, runtime compatibility or FPS gains. The required Java 25 + Gradle 9.6 toolchain and Minecraft 26.3 runtime are still needed for those checks.
