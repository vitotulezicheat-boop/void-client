# Implementation roadmap

The 564-row catalogue is a specification index. The order below is an implementation plan, not a claim that the features already work.

1. **Core runtime and UI** — edition-aware registry, persistent state, searchable module browser, settings schema and profile foundation.
2. **Shared HUD and visual client systems** — Nova and Bunny HUD widgets, crosshair, visual toggles, sky/weather, particles, camera and cosmetic effects. These remain present in both editions.
3. **Original visual systems** — Block Outline, Skeleton, Shockwave-linked white step outline, Walking Hands, Totem Customizer, Kill Effects and sky presets, retaining all existing specifications.
4. **FULL-only gameplay and analysis systems** — implement each module behind the FULL registry boundary, with explicit settings and safe disable/restore behavior.
5. **Performance and utility systems** — implement only where the relevant Minecraft/Fabric API supports reliable behavior; report unsupported conditions rather than claiming success.
6. **Verification** — compile with JDK 25, launch Minecraft 26.3, test both JARs, and verify that VISUALS cannot load FULL-only entries while Nova/Bunny stay in both.

Every module should move through `catalogued` → `implemented` → `tested` status only after its behavior is present and verified. Avoid fake toggles that only change their ON/OFF label.

## Completed source stage 2
- Shared HUD renderer for selected Bunny and Nova telemetry widgets.
- Reversible Fullbright binding exposed through the original Bunny/Nova module IDs.
- 26.3 GUI extraction and SDL key-mapping migration in the menu/bootstrap source.
- Remaining Nova/Bunny visuals and HUD modules remain explicitly unimplemented until their own adapters exist.

## Stage 4 update
Crosshair editor added: HEX color, size, gap, thickness, cross/dot/circle styles, validation, and per-edition persistence. Block Outline, Skeleton, Sky presets, and vanilla crosshair suppression remain pending.


## Stage 5 update
- Added Block Outline settings editor and preview; all options persist independently per edition.
- World-space rendering remains pending and is not marked implemented.

## Stage 5 update
- Added Block Outline settings editor and preview; all options persist independently per edition.
- World-space rendering remains pending and is not marked implemented.


## Stage 6 update — Block Outline geometry foundation

The renderer-independent world-space geometry builder is now present in `BlockOutlineGeometry.java`. It generates the requested edge, top-face, dot-grid, diamond, glass-face, bracket, center-dot and arc primitives. A dependency-free Java verification harness is in `tools/BlockOutlineGeometryCheck.java`. Fabric 26.3 render-event integration and in-game validation remain pending; the module is not marked implemented.

## Stage 7 update — Skeleton geometry foundation
- Added a renderer-independent articulated pose model and primitive builder for flat stick and articulated 3D skeleton styles.
- Added independently composited outline/glow layers, opacity, thickness, joint radius and color options.
- Added a passing dependency-free geometry harness.
- Fabric entity pose extraction, render integration and in-game testing remain pending; Skeleton is not marked implemented.

## Stage 9 — shared module settings framework
- Added a declarative per-module setting schema and a reusable settings screen.
- Right-clicking a module opens its settings; left-click still toggles only genuinely implemented modules.
- Setting values persist in the existing per-edition properties store.
- Added Atmosphere controls for Cyber/Gray/Violet Aurora, spatial application, radius, fade, blending, stars and bloom.
- Added CS2 Knife controls for model, finish, inspect animation and viewmodel positioning.
- Added Spotify controls for world/HUD display, block-depth behavior, font, movement and text color.
- Added baseline appearance controls (preset, accent color, opacity, scale, glow, animation speed and position).
- Added Atmosphere and CS2 Knife as BOTH-edition catalogue entries without modifying existing entries.


## Stage 10 update — Atmosphere spatial state engine
- Added renderer-independent spatial state calculations for player-relative, fixed-area and travel modes.
- Added Cyber, Gray and Violet Aurora palette state and smooth radius/fade calculations.
- Added a client-tick adapter reading the persisted Atmosphere settings.
- Visual world rendering remains pending; the engine is not described as a completed sky/fog effect.


## Stage 11 update
- Completed: deterministic Atmosphere scene-data generation for stars, floating cubes and aurora ribbons; immutable snapshot exposed to a renderer backend.
- Next: implement the Minecraft 26.3/Fabric world-render backend using verified target-version rendering APIs, then validate visuals and performance in-game.

## Stage 12 update — Atmosphere render-packet compiler
- [x] Convert stars, cubes and aurora ribbons into immutable camera-relative triangle batches.
- [x] Expose the compiled packet through the Atmosphere runtime adapter for a future version-specific GPU backend.
- [ ] Implement and verify Minecraft 26.3 world-render callback and GPU submission.
- [ ] Validate visible Cyber, Gray and Violet Aurora effects in-game.

## Stage 13 — Armor Aura
- Added a BOTH-edition Armor Aura catalogue entry and per-piece renderer-neutral planning.
- Supports all four armor slots and arbitrary material IDs, including modded armor.
- Actual Minecraft armor model rendering remains a later integration task.


## Stage 16 — Detailed cosmetic meshes (source complete)
Detailed low-poly geometry now exists for all six cosmetic rig families and is selectable through the standard render bridge factory. Next: author UV texture atlases and material definitions, expand the knife catalogue into individual models, add pet species variants, then connect verified Minecraft 26.3 renderer callbacks and profile in-game performance.

## Stage 17 — cosmetic variant source library
- Added six individually shaped 3D knife variants and seven pet species rigs, each with named mesh parts.
- Added UV-ready vertex coordinates, computed flat normals, reusable PBR-style material descriptors and seven finish presets.
- Added variant-specific inspect motion and wired variant lookup/material access into the renderer-neutral cosmetic bridge.
- Next: final UV texture atlases and shader/material backend, richer pet-specific animation and seasonal accessory models, then verified Minecraft 26.3 Fabric rendering integration.

## Stage 18 — pet animation and seasonal cosmetics
- Added species-aware idle, walk, run, sleep, look and play pose sampling for the seven pet rigs.
- Added cape wind simulation and damped articulated tail response for idle/movement/jump/fall/glide states.
- Added seven 3D seasonal accessories, including an animated dangling Christmas hat, plus winter antlers, Easter ears, Halloween cap, Valentine's heart and summer/winter headwear.
- Next: build UV texture atlases and shader/material backend, then implement version-verified Minecraft 26.3 Fabric render callbacks and validate actual in-game appearance/performance.


## Stage 19 — pet groups and attachment placement
- Added deterministic pet group placement for line, triangle, circle and stable-random formations, with 1–32 pet capacity and yaw-aware follow positions.
- Added player-relative anchors for both shoulders, head, back, waist, hands and world-follow cosmetics.
- Next: connect the placement data to the client-side cosmetic UI/locker and verified Minecraft 26.3 render callbacks; then add actual mesh/material GPU submission and in-game validation.


## Stage 20 — Pet Studio profiles and Cape Studio timeline
- Added validated, serializable companion profiles and starter formations.
- Added user-authored cape texture-frame timeline with three playback modes and per-frame motion values.
- Next: wire profile/timeline data into in-game screens and config storage, then implement verified Minecraft 26.3 render callbacks and texture/material upload.

## Stage 21 — Pet Studio editing and cape asset validation
- Added immutable Pet Studio editing operations and profile export/save-state handling.
- Added bounded PNG metadata validation and safe resource-ID checks for future cape texture imports.
- Standalone editor/import check and six cosmetic regression checks pass.
- Next: actual GUI/file picker, full image decoding/atlas upload, verified Minecraft 26.3 render callbacks and Java 25 FULL/VISUALS builds.

## Stage 22 — Cape Studio editor and cosmetic atlas planning
- Added immutable Cape Studio timeline editing operations and preview sampling.
- Added deterministic material atlas layout planning with padded UV remapping and resource validation.
- New editor/atlas checks and eight cosmetic regression checks pass.
- Next: actual GUI screens, full PNG decoding and atlas pixel composition, GPU texture/shader integration, verified Minecraft 26.3 render callbacks, then Java 25 FULL/VISUALS builds and in-game performance testing.


## Stage 23 — PNG decoding and CPU atlas composition
- Added bounded PNG chunk/CRC validation and deterministic CPU-side PNG decoding.
- Added atlas pixel composition using the planned padded slots, aspect-preserving scaling and edge-texel extrusion.
- Added standalone coverage for composed pixels, layout dimensions, padding and corrupt PNG rejection; all cosmetic regression checks pass.
- Next: connect the CPU atlas to Minecraft's texture manager and material/shader bindings, build the Pet Studio/Cape Studio screens, verify exact 26.3 Fabric render callbacks, then compile/test both editions with Java 25.
