# Stage 23 — PNG decoding and CPU cosmetic atlas composition

## Added
- Added `CosmeticAtlasBaker`, a bounded CPU-side PNG decoding and atlas composition pipeline that consumes validated material-resource PNG byte arrays.
- Validates safe resource IDs, existing 4 MiB/1024 px asset limits, PNG chunk structure, IHDR/IDAT/IEND ordering and per-chunk CRCs before decoding.
- Uses the deterministic Stage 22 atlas layout, scales source textures into padded square slots with aspect ratio preserved, centers the result, and extrudes edge texels into padding to reduce filtering seams.
- Returns the composed ARGB atlas, its deterministic layout and source asset metadata/fingerprints. The result remains renderer-neutral; GPU upload and shader binding are deliberately not attempted here.
- Added `CosmeticAtlasBakerCheck` covering multi-texture composition, expected dimensions/pixel placement, edge extrusion and corrupted-CRC rejection.

## Verification
- `CosmeticAtlasBakerCheck`: PASS.
- `CosmeticAtlasPlannerCheck`: PASS.
- `CapeStudioEditorCheck`: PASS.
- `CosmeticVariantLibraryCheck`: PASS (6 knives, 7 pet species, UVs, normals, finishes, animated variants, bridge routing).
- `CosmeticRenderBridgeCheck`: PASS.
- `CosmeticModelLibraryCheck`: PASS (6 detailed rig families).
- `PetGroupControllerCheck`: PASS.
- `PetStudioAndCapeTimelineCheck`: PASS.
- `PetStudioAssetImportCheck`: PASS.
- Catalogue validator: 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354; 8 labels remain unverified.

## Still pending
- In-game Pet Studio/Cape Studio screens and file-picker integration.
- Upload the composed atlas to Minecraft's GPU texture manager and connect material/shader bindings.
- Verify exact Minecraft 26.3 Fabric player/world rendering callback signatures and integrate cosmetic draw submission.
- Compile both editions using Java 25 and the pinned Gradle/Fabric toolchain; launch in Minecraft and benchmark FPS/effect limits.

This stage adds a tested CPU atlas compositor. It does not claim GPU upload, visible Minecraft rendering, a Fabric/JAR build, runtime compatibility or FPS gains.
