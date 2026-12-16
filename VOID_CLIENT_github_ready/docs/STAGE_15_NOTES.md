# Stage 15 — Cosmetic render bridge foundation

## Added
- `CosmeticRenderBridge` creates renderer-neutral draw packets from cosmetic requests and attachment anchors.
- Supports first-person hand, third-person hand, back, left/right shoulder, waist, head and world-follow attachment slots.
- Applies enable/visibility/range gates before preparing packets.
- Reuses immutable mesh-part lists through a concurrent cache; supports per-cosmetic invalidation and full cache clearing.
- Animation sampling now produces per-part transforms for the current idle/walk/run/inspect/flutter/hover-style clip families.
- Added a standalone regression check for rig availability, packet preparation, cache behavior, attachment resolution and culling.

## Important boundary
This stage does **not** yet call Minecraft/Fabric renderer APIs. The Stage 13 project has no Gradle wrapper, and this environment has Java 21 but not the required Java 25 toolchain or Gradle installation. Minecraft 26.3 renderer signatures could not be verified against the project's exact resolved mappings. Therefore no unverified Fabric hooks or mixins were added. There is no in-game rendering claim, no compiled FULL/VISUALS JAR, and no FPS benchmark.

## Remaining work
- Replace generic primitive geometry with authored knife-specific, tail, cape, wing, pet and charm meshes plus UV textures/materials.
- Add Minecraft-version-verified render callbacks/adapters and actual player/item/entity attachment transforms.
- Implement real first-person knife viewmodels and third-person cosmetics.
- Connect animation time to entity movement/state and add preview UI.
- Profile in Minecraft; preserve distance/frustum culling, mesh reuse and effect limits.
