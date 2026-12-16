# Build and implementation status

- Latest source package: Stage 21 — Pet Studio editor operations and bounded cape PNG asset validation.
- Stage 21 and prior cosmetic standalone Java checks pass; Minecraft rendering and Java 25/Gradle Fabric builds remain unverified.

- Source package: Stage 8 — VOID CLIENT rebrand and specification consolidation.
- Branding: VOID CLIENT; generated mod IDs `void_client_full` and `void_client_visuals`; archive base name `void-client`.
- Catalogue: original 562 entries retained; Nova and Bunny entries remain BOTH; original FULL-only entries remain FULL-only.
- Added specifications: readable 2105.mp4 modules and GUI, CS2 Knife, Atmosphere Cyber/Gray presets and spatial controls, earlier menu/emote/effects references, Spotify world-space lyrics and project-wide detailed module settings.
- Verified locally: catalogue validator; Block Outline geometry harness; Skeleton geometry harness.
- Not verified: full Gradle/Fabric build, launch in Minecraft 26.3, either distributable JAR, live world rendering, or new video-derived feature behavior.
- Required build toolchain: JDK 25 and Gradle 9.6.0 with Fabric Loom 1.17.21 and the pinned Minecraft/Fabric dependencies.
- Important: the 562 catalogue entries are not 562 implemented modules. Each feature must pass through specified, implemented and tested states only when its actual behavior exists and has been verified.

## Stage 9 update (2026-11-28)
- Added reusable per-module settings screen and declarative setting catalog.
- Right-click on any module card opens its settings panel; left-click toggle semantics remain unchanged.
- Persistent generic settings and specific Atmosphere, CS2 Knife and Spotify controls are present.
- Atmosphere and CS2 Knife are now explicit BOTH-edition module catalogue rows; total catalogue entries: 564.
- Catalogue, settings schema, Block Outline geometry and Skeleton geometry source-level checks pass.
- No Gradle executable/wrapper or Java 25 runtime is available in this build environment; FULL/VISUALS JAR compilation and Minecraft runtime tests are not claimed.


## Stage 10 update (2026-11-28)
- Added AtmosphereController spatial state engine and client-tick adapter.
- Added dependency-free tests for Cyber palette, world-area radius/fade, follow-player anchoring and travel blending.
- Catalogue count: 564. Nova and Bunny remain BOTH; FULL-only entries remain FULL-only.
- Atmosphere rendering is not connected to Minecraft world rendering yet. No FULL/VISUALS JAR or in-game test is claimed.


## Stage 11 status
- Atmosphere scene geometry source and standalone regression checks are implemented.
- Scene geometry is not yet drawn by Minecraft; do not describe Atmosphere as visually implemented in-game.
- No Gradle/Java 25 build or Minecraft runtime verification was possible.

## Stage 12 status
Atmosphere now has a renderer-neutral triangle packet compiler and a runtime bridge that supplies camera-relative batches. This is not yet a Minecraft renderer: no GPU upload or world-render event is registered, and no in-game visuals are claimed. Java 25 / Gradle remain required for full compilation and JAR builds.

## Stage 13 status
- Added Armor Aura specification/settings and a tested renderer-neutral per-piece planning API for all four armor slots and vanilla/modded material identifiers.
- Standalone planner test passes. This is not yet a Minecraft armor renderer; no visible in-game effect is claimed.
- Catalogue count increases to 565; Nova and Bunny edition rules remain unchanged.


## Stage 15 update
- Standalone Java checks for `CosmeticRig3D` and `CosmeticRenderBridge` pass on Java 21.
- Catalogue validates 568 unique entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- FULL/VISUALS Fabric JARs have not been built. Actual Minecraft rendering is not connected.


## Stage 16 update
- Added `CosmeticModelLibrary` with detailed low-poly mesh geometry for knife, tail, cape, wings, pet and charm rigs.
- Added `CosmeticRenderBridge.standard(maxDistance)` to construct the bridge using these detailed meshes.
- Standalone mesh-library and render-bridge checks pass; catalogue remains at 568 entries and Nova/Bunny remain BOTH.
- UV atlases, final materials, per-knife/per-species asset variants and Minecraft renderer integration remain unfinished. No in-game render, JAR build, or FPS improvement is claimed.

## Stage 17 update — cosmetic variants and materials
- Added six distinct 3D knife silhouettes: Butterfly, Karambit, M9 Bayonet, Bayonet, Gut Knife and Talon.
- Added seven 3D pet species rigs: Penguin, Parrot, Baby Dragon, Cat, Dog, Fox and Rabbit, with separate body features/accessory-ready parts.
- Added reusable material definitions with base/accent RGB, roughness, metallic, emissive and texture-key fields; added Factory, Matte, Chrome, Neon, Holographic, Carbon and Festive finish presets.
- Added planar UV coordinates and per-triangle flat normals to the variant meshes. These are UV-ready source meshes, not finished packed texture atlases or artist-authored texture assets.
- Added variant-aware inspect sampling for Butterfly flips and curved-knife rolls; registered variants and material definitions with the renderer-neutral bridge.
- Standalone checks pass for all variants, non-empty triangle meshes, finite UVs, normalized normals, finish assignment, animation sampling and bridge routing. Existing rig and bridge regression checks also pass.
- Still pending: final texture atlases/material shader hookup, detailed per-species animation clips/accessories, Minecraft 26.3 Fabric render callbacks, live in-game appearance/performance tests, and FULL/VISUALS JAR builds. No visible in-game rendering or FPS gain is claimed.

## Stage 18 update — cosmetic animation and seasonal accessories
- Added deterministic pet animation sampling for seven species and six behavior states, plus cape wind response and articulated tail motion.
- Added seven 3D seasonal accessory meshes across Christmas, Easter, Halloween, Valentine's, summer and winter; Christmas hat has animated bob/tilt and dangling-tip pose channels.
- Four standalone cosmetic source checks pass, including the new Stage 18 animation/accessory harness.
- Catalogue remains 568; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- Minecraft/Fabric render callbacks, GPU upload, final texture/shader assets, Java 25/Gradle build, JARs and in-game/FPS testing remain pending.


## Stage 19 update — pet formations and attachment anchors
- Added `PetGroupController` for local cosmetic-only groups of 1–32 pets, including LINE, TRIANGLE, CIRCLE and stable per-pet RANDOM formations. Layout rotates with player yaw, clamps spacing and produces deterministic bob/facing data. It does not move Minecraft entities or issue network/server actions.
- Added `CosmeticAttachmentResolver` for renderer-neutral first-person/third-person hand, back, left/right shoulder, waist, head and world-follow anchors, including player yaw and model scale.
- Added `PetGroupControllerCheck`; formation determinism, group limits, duplicate IDs, yaw rotation, all attachment slots and separate shoulder anchors pass. Existing cosmetic model, variant, animation and render-bridge regression checks also pass.
- These are local source-level placement calculations. A pet UI/locker integration, actual player pose extraction, Minecraft entity/world render callbacks, networking/shared visibility, GPU upload, final texture/shader assets, Java 25/Gradle Fabric build, FULL/VISUALS JARs and in-game/FPS tests remain pending. No in-game rendering or performance gain is claimed.


## Stage 20 update — Pet Studio profiles and cape timeline
- Added immutable Pet Studio profiles for up to 32 pets, including species, shoulder/ground placement, behavior, scale, seasonal outfit, formation and spacing.
- Added Penguin Parade, Shoulder Companions and Fox Circle starter presets, plus a versioned dependency-free import/export codec.
- Added custom cape frame-sequence data with per-frame duration/sway/twist and LOOP, ONCE and PING_PONG playback sampling.
- New profile/timeline check and five existing cosmetic regression checks pass. Catalogue remains 568; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- GUI/file-picker integration, actual texture import/upload, Minecraft render callbacks, Java 25/Gradle build, FULL/VISUALS JARs and in-game/FPS tests remain pending. No visible in-game rendering or performance gain is claimed.


## Stage 21 update — Pet Studio editing and cape texture validation
- Added immutable editor operations for pet selection, add/remove, formation, spacing, yaw-follow, export and saved-state handling.
- Added bounded PNG header/dimension/color validation, safe resource IDs and SHA-256 asset fingerprints for future cape texture imports.
- New asset/editor check and six prior cosmetic regression checks pass. Catalogue remains 568; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- Actual GUI/file picker, full PNG decoding, atlas/GPU upload, Minecraft render callbacks, Java 25/Gradle Fabric build, FULL/VISUALS JARs and in-game/FPS tests remain pending.

## Stage 22 update — Cape Studio editor and cosmetic atlas planning
- Added immutable Cape Studio timeline operations for frame selection, insertion, replacement, removal, reordering, playback mode and preview; the 256-frame cap and last-frame guard are enforced.
- Added deterministic material atlas slot planning with resource-ID validation, power-of-two sizing, padding and repeat-safe UV mapping.
- Both new checks and eight existing cosmetic regression checks pass. Catalogue remains 568; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- Atlas pixel composition, PNG decode/file picker, GPU upload/shaders, Minecraft 26.3 render callbacks, Java 25/Gradle Fabric build, FULL/VISUALS JARs and in-game/FPS tests remain pending.


## Stage 23 update — PNG decoding and CPU atlas composition
- Added `CosmeticAtlasBaker` to validate PNG chunk structure and CRCs, decode bounded PNG assets, compose deterministic ARGB atlases using Stage 22 slots, preserve aspect ratio and extrude edge pixels into padding.
- New atlas-baker check and eight prior cosmetic/editor regression checks pass (nine checks total). Catalogue remains 568; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354; 8 labels remain unverified.
- GPU texture upload, shader/material binding, in-game studio screens, Minecraft 26.3 render callbacks, Java 25/Gradle Fabric builds, FULL/VISUALS JARs and in-game/FPS tests remain pending.
