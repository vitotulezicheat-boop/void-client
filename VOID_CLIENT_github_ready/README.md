# VOID CLIENT — Minecraft 26.3 source project

This is the initial real source-project foundation for the Fabric client mod. It is **not yet the finished client** and does not claim that the full feature catalogue is implemented.

## Target

- Minecraft Java Edition **26.3**
- Fabric Loader **0.19.5**
- Fabric Loom **1.17.21** (26.3 uses the unobfuscated Loom plugin)
- Gradle **9.6.0**
- Java **25**
- Fabric API **0.161.0+26.3** (pinned baseline; refresh against Fabric Maven before release)

## Two separate builds

The same source tree produces two independent client mod JARs:

- `build/libs/void-client-0.1.0-dev-full.jar`
- `build/libs/void-client-0.1.0-dev-visuals.jar`

They have separate Fabric mod IDs and entrypoints. FULL-only gameplay/analysis entries are filtered out of VISUALS by the registry. Shared visual/cosmetic modules are available to both editions.

**Nova and Bunny are visual-client collections, not cheat collections. Every recovered Nova and Bunny entry is marked `BOTH`, so both editions receive the complete same Nova and Bunny catalogue.**

## Build on Windows

1. Install a 64-bit JDK 25 and make sure `java -version` reports 25 or newer.
2. Extract this ZIP to a normal writable folder.
3. Run `build.bat`.
4. The first run downloads Gradle 9.6.0 to your user Gradle cache. Gradle then downloads Minecraft/Fabric dependencies.
5. If successful, both JARs appear in `build\libs`.

You can build only one edition with `build.bat buildFull` or `build.bat buildVisuals`.

## Module catalogue

The expanded catalogue contains **568 entries**: 42 Nova entries and 141 Bunny entries remain available in **both** editions; 309 additional client-expansion entries are marked **FULL-only**. The catalogue is a recovered index, not proof that every source client inventory is exhaustive or every module is implemented. Run `python tools/verify_catalogue.py` to validate IDs and edition boundaries.

## Current implementation status

Implemented in source in this iteration:

- Separate FULL and VISUALS Fabric entrypoints and metadata generation.
- Edition-aware runtime registry; FULL-only entries are excluded from VISUALS.
- In-game module browser opened with **Right Shift**, with category tabs, search and scrollable rows. Only modules with a real behavior adapter are toggleable; other catalogue entries are clearly read-only as `CATALOGUED`.
- Separate per-edition settings files; module toggles and string settings are saved automatically using an atomic-write fallback.
- Reversible Fullbright adapter for Fullbright catalogue entries; the prior gamma value is restored when disabled or when leaving a world.

Still pending:

- Individual behavior adapters for the remaining catalogue entries. Most entries are still `catalogued`/`specified`, not implemented.
- Complete custom GUI polish, module detail/settings panels, keybind editor, profiles, waypoint manager, HUD editor and import/export.
- Nova/Bunny-specific HUD, visuals, effects, social, performance and cosmetic behavior.
- Full Block Outline and Skeleton renderers, Sky presets, Totem Customizer, Walking Hands and Kill Effects.
- Build, launch and in-game verification on Minecraft 26.3 with JDK 25.

The authoring environment has Java 21 and no installed Gradle, so it cannot compile this Java 25 project here. Source changes are not described as build-tested or game-tested.

## Non-negotiable project rules

- Additive-only: never remove, rename, replace, redesign, reorganize, simplify or change existing specified features without explicit authorization.
- Nova and Bunny stay separate top-level sections and remain available in both editions.
- FULL/VISUALS boundaries apply to the original ULTIMATE LARP systems, not to Nova or Bunny.
- No launcher, website, shop, registration or login product is part of this mod.
- No feature is called implemented until its source behavior exists and has been tested.

## Stage 2 implementation note
The shared HUD extraction layer now provides live Coordinates, Biome, Clock, World Clock, Memory and FPS widgets from Bunny, plus Nova Performance FPS. These widgets render through Fabric's Minecraft 26.3 HUD API and are separately toggleable. The module catalogue distinguishes implemented adapters from entries that remain catalogue-only. Full compilation/runtime verification still requires a Java 25 environment.

### Module settings (Stage 9)
Right-click any module card to open its settings panel. Settings are stored per module and per edition. The current shared framework supplies baseline appearance controls for catalogue modules, plus dedicated Atmosphere, CS2 Knife and Spotify controls. Settings currently persist as configuration values; visual/gameplay adapters must be implemented separately before they affect the live game.

## Latest implementation stage

Stage 11 adds deterministic world-space Atmosphere scene geometry (stars, floating cubes and aurora ribbons) and publishes immutable scene snapshots for a future Minecraft renderer. This is render-data generation, not visible in-game rendering yet. See `docs/STAGE_11_NOTES.md` for checks and limitations.

### Stage 12 Atmosphere rendering foundation
The Atmosphere scene can now be compiled into immutable camera-relative triangle batches for stars, floating cubes and aurora ribbons. A Minecraft 26.3 GPU/world-render backend is still required before these effects appear in-game; this stage does not claim visible rendering or a tested JAR.

### Stage 13 — Armor Aura
Armor Aura is a BOTH-edition cosmetic module specification with a per-piece planning foundation. It is designed to support helmets, chestplates, leggings and boots across vanilla and modded armor materials, with selectable cosmic/cyber/violet/ice/custom palettes, glow, particles, animation, opacity and vanilla enchantment-glint preservation. The Minecraft armor renderer is not connected yet.


### Stage 14 — 3D cosmetic foundation (reconstructed)
The Stage 14 archive was unavailable during recovery, so its documented 3D rig foundation was reconstructed on top of the recovered Stage 13 source. It adds shared renderer-neutral rig types for knives, tails, capes, wings, pets and charms, plus BOTH-edition catalogue/settings entries for Tails, Pet Studio and Animated Cape Studio. These are scaffolding and specifications, not finished in-game models. See `docs/STAGE_14_NOTES.md`.

### Stage 15 — Cosmetic render bridge foundation
Adds attachment-aware render packets, animation pose sampling, shared mesh caching, cache invalidation and visibility/distance culling. This is still renderer-neutral: Minecraft/Fabric render callbacks and actual in-game models are not connected. See `docs/STAGE_15_NOTES.md`.


### Stage 16 cosmetic mesh update
Stage 16 adds immutable low-poly 3D mesh source for knives, tails, capes, wings, pets and charms. The geometry is validated by standalone Java checks and can be supplied to the renderer-neutral cosmetic bridge. These are not yet final textured assets or Minecraft-connected in-game renderers.

### Stage 17 — knife and pet variants
Stage 17 adds six distinct renderer-neutral 3D knife models (Butterfly, Karambit, M9 Bayonet, Bayonet, Gut Knife and Talon), seven pet species rigs (Penguin, Parrot, Baby Dragon, Cat, Dog, Fox and Rabbit), UV-ready vertex data, flat normals, material descriptors and finish presets. Butterfly inspect flips and curved-knife rolls are sampled by the cosmetic bridge. These are source geometry/material definitions only: texture atlases, final shaders, Minecraft render callbacks, in-game appearance tests and JAR builds remain pending. See `docs/STAGE_17_NOTES.md`.

### Stage 18 — pet animation and seasonal cosmetics
Stage 18 adds source-level animation sampling for seven pet species (idle, follow walk/run, sleep, look and play), wind-responsive capes, articulated tails, and seven 3D seasonal accessories including an animated dangling Christmas hat. The geometry and animation checks pass. Minecraft/Fabric render integration, texture/shader assets, Java 25/Gradle build, JARs and in-game testing remain pending. See `docs/STAGE_18_NOTES.md`.


### Stage 19 — pet groups and attachment anchors
Stage 19 adds renderer-neutral pet group positioning (line, triangle, circle and stable-random formations; 1–32 pets) and player-relative cosmetic anchors for shoulders, head, back, waist, hands and world-follow placement. These calculations are source-level foundations, not live Minecraft rendering or entity movement. See `docs/STAGE_19_NOTES.md`.


### Stage 20 — Pet Studio and Cape Studio data foundations
Stage 20 adds three reusable Pet Studio presets, validated profile export/import data for up to 32 pets, and an animated cape frame timeline supporting loop, one-shot and ping-pong playback. The profile/timeline code is tested independently. The in-game GUI, file picker/texture upload, Minecraft render callbacks, FULL/VISUALS JARs and runtime testing are still pending. See `docs/STAGE_20_NOTES.md`.

### Stage 21 — Pet Studio editing and cape asset validation
Stage 21 adds a UI-independent Pet Studio editor model (pet selection, add/remove, formation/spacing controls, profile export and save-state) and bounded PNG metadata validation for future cape imports, including safe resource IDs and SHA-256 fingerprints. These are source foundations, not an actual in-game editor or GPU texture importer. Full PNG decoding, file-picker/atlas integration, Minecraft render callbacks, Java 25 Fabric builds, JARs and runtime/FPS tests remain pending. See `docs/STAGE_21_NOTES.md`.

### Stage 22 — Cape Studio editor and cosmetic atlas planning
Stage 22 adds a UI-independent Cape Studio timeline editor model (add, replace, remove, reorder, playback and preview) and deterministic material-atlas slot/UV planning with safe resource IDs and padding. Source checks pass. This does not yet compose atlas pixels, upload GPU textures or connect to Minecraft rendering. In-game Pet/Cape Studio screens, Fabric render callbacks, Java 25 builds, JARs and runtime/FPS tests remain pending. See `docs/STAGE_22_NOTES.md`.


### Stage 23 — PNG decoding and CPU atlas composition
Stage 23 adds bounded PNG chunk/CRC validation, deterministic CPU-side texture decoding and composition into the Stage 22 material atlas layout. It preserves aspect ratio, fills padded slots and extrudes edge texels to reduce filtering seams. The composed ARGB image is ready for a future renderer adapter, but GPU texture upload, shader/material binding, in-game studio screens, Minecraft render callbacks, Java 25 Fabric builds and runtime/FPS tests remain pending. See `docs/STAGE_23_NOTES.md`.
