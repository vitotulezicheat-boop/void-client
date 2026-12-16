# Stage 10 — Atmosphere spatial state engine

## Implemented in source
- Added a renderer-independent spatial Atmosphere controller with explicit frame snapshots for a future render backend.
- Supports Cyber, Gray and Violet Aurora palettes.
- Supports Around Player, Follow Player, World Area and Travel Mode application.
- World Area uses a fixed anchor and computes radius/fade falloff; an explicit anchor setter is exposed for a future in-GUI placement action.
- Travel Mode tracks dimension/world-key changes and smoothly blends the atmosphere state back in.
- Radius, fade distance, blend mode, star amount and bloom are read from persisted module settings.
- Registered a client-tick adapter for the BOTH-edition `void_atmosphere` module.
- Added a dependency-free spatial controller regression harness.

## Verification
- Atmosphere controller checks pass for Cyber palette, fixed world-area fade, follow-player anchoring, and travel transition blending.
- Catalogue validation passes: 564 unique entries; Nova and Bunny remain BOTH; FULL-only boundary remains intact.
- Block Outline and Skeleton geometry harnesses remain part of regression validation.
- ZIP integrity check passes.

## Not yet implemented / not claimed
- No world renderer currently consumes the Atmosphere frame. Therefore Cyber/Gray skies, fog, stars, planets, floating cubes, bloom and other visual pixels are not yet rendered in Minecraft.
- The client-tick adapter and spatial calculations are source-level only until a Java 25 / Gradle / Minecraft 26.3 build is run.
- No FULL or VISUALS JAR has been built or game-tested.
