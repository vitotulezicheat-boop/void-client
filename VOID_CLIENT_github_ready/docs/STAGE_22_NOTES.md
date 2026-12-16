# Stage 22 — Cape Studio timeline editor and cosmetic atlas planning

## Added
- `CapeStudioEditorModel` adds immutable Cape Studio editing operations: open, select, append, replace selected, remove selected, reorder frames, change LOOP/ONCE/PING_PONG playback, preview sampling and mark-saved state. It preserves the 256-frame cap and refuses to delete the final frame.
- `CosmeticAtlasPlanner` creates deterministic alphabetical atlas slots from safe material resource IDs, validates power-of-two slot/atlas dimensions and padding, rejects over-capacity material sets, and maps repeating local UVs into padded atlas regions.
- Added `CapeStudioEditorCheck` and `CosmeticAtlasPlannerCheck`.

## Verification
- `CapeStudioEditorCheck`: PASS.
- `CosmeticAtlasPlannerCheck`: PASS.
- `CosmeticModelLibraryCheck`: PASS (6 detailed rig families).
- `CosmeticVariantLibraryCheck`: PASS (6 knives, 7 pet species, UVs, normals, finishes, animated variants, bridge routing).
- `CosmeticRenderBridgeCheck`: PASS (attachment packets, animation transforms, cache reuse/invalidation, visibility and distance culling).
- `PetGroupControllerCheck`: PASS.
- `PetStudioAndCapeTimelineCheck`: PASS.
- `PetStudioAssetImportCheck`: PASS.
- Catalogue validator: 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354; 8 labels remain unverified.
- ZIP integrity and SHA-256 verified.

## Still pending
- Connect Pet Studio and Cape Studio editor models to actual Minecraft GUI screens and persistent settings.
- Add a user-facing texture file picker, full PNG decoding/CRC validation, atlas pixel composition, GPU texture upload and shader/material rendering.
- Register verified Minecraft 26.3 player/world render callbacks for shoulder pets, ground pets, capes, knives, tails, wings and charms.
- Compile both editions with Java 25 and the pinned Gradle/Fabric toolchain; launch and test in Minecraft; benchmark FPS and effect limits.

This stage adds tested, renderer-neutral editor and atlas-layout foundations. It does not claim an in-game GUI, composed atlas image, GPU upload, Fabric build, visible Minecraft rendering or FPS gains.
