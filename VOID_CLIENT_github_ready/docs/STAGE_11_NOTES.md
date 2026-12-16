# Stage 11 — Atmosphere world-space scene geometry

## Implemented in source
- Added `AtmosphereSceneBuilder`, a renderer-neutral scene generator consuming the Stage 10 Atmosphere frame.
- Generates deterministic world-space star positions, floating cube placements and three multi-segment aurora ribbons.
- Applies the selected Cyber, Gray or Violet Aurora RGB palette and the frame's opacity/intensity.
- Applies radius/fade falloff to generated stars and cubes; zero-intensity frames produce an empty scene.
- Star layout remains stable while a player-relative atmosphere follows the player, avoiding per-tick random flicker.
- Publishes an immutable scene snapshot from `AtmosphereRuntimeAdapter.currentScene()` for a future Minecraft renderer.
- Added a dependency-free scene geometry regression harness.

## Verification
- Atmosphere scene builder checks pass: deterministic layout, configured radius, expected star/cube/ribbon counts, Cyber palette propagation and zero-intensity behavior.
- Atmosphere controller checks pass.
- Block Outline geometry checks pass.
- Skeleton geometry checks pass.
- Module settings catalogue checks pass.
- Catalogue validation passes: 564 entries; Nova and Bunny remain BOTH; FULL-only boundary remains intact.
- ZIP integrity check passes.

## Not yet implemented / not claimed
- This stage generates render-ready scene data but does not draw it. No custom sky, fog, stars, floating cubes, aurora ribbons or bloom pixels are yet visible in Minecraft.
- A Minecraft 26.3/Fabric render-event backend still needs to consume the scene snapshot and submit geometry using the target version's actual rendering APIs.
- Java 25 and Gradle are still unavailable in this environment; the full mod source has not been compiled against Minecraft 26.3, and no FULL or VISUALS JAR has been built or game-tested.
