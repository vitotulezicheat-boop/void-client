# Stage 19 — pet groups and cosmetic attachment anchors

## Added
- `PetGroupController` computes deterministic local cosmetic positions for pet groups of 1–32 members.
- Formation presets: LINE, TRIANGLE, CIRCLE and stable per-pet RANDOM. Layout rotates with player yaw, clamps spacing, returns pet-facing yaw and a subtle per-pet bob offset.
- `createGroup` supports species cycling for requested counts, including the 1–5 presets and custom counts up to 32.
- `CosmeticAttachmentResolver` resolves first-person hand, third-person hand, back, left/right shoulder, waist, head and world-follow anchors from a player frame, including yaw and model scale.
- Both APIs are immutable-output, renderer-neutral calculations. They do not move Minecraft entities, interact with servers, or submit GPU geometry.

## Verification
- `PetGroupControllerCheck`: all four formations, deterministic output, custom group limits, duplicate-ID rejection, yaw rotation, complete attachment set and shoulder separation.
- Existing checks: `CosmeticModelLibraryCheck`, `CosmeticVariantLibraryCheck`, `CosmeticRenderBridgeCheck` and `CosmeticAnimationStudioCheck`.
- Catalogue remains 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.

## Not yet implemented
- Pet Studio/Locker UI integration and persistent group presets.
- Live Minecraft player pose extraction, entity/world render callbacks, shoulder/world attachment drawing, GPU upload, textures and shaders.
- Network/shared visibility, Java 25/Gradle Fabric build, FULL/VISUALS JARs, in-game visual verification and FPS benchmarks.

Stage 19 completes renderer-neutral group and anchor calculations only. It does not claim that pets are visible or follow the player in Minecraft yet.
