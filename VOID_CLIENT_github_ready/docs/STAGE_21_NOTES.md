# Stage 21 — Pet Studio editing model and bounded cape texture validation

## Added
- `PetStudioEditorModel` supplies immutable editor operations for opening a profile, selecting a pet, adding/removing companions, changing formation/spacing/yaw-follow, exporting a profile and marking it saved. The model enforces the existing 32-pet limit and duplicate-ID rules through the profile store. It is UI-framework-independent and does not claim an in-game screen exists.
- `CapeTextureAsset` validates imported texture bytes as bounded PNG assets, checks the PNG signature/IHDR, dimensions (1–1024), supported RGB/RGBA bit depths and safe resource identifiers, and computes a SHA-256 content fingerprint. It accepts bytes supplied by a future file-picker; it does not read arbitrary paths, follow URLs, write files or upload textures to the GPU.
- Added `PetStudioAssetImportCheck` for editor mutations, profile export round-trip, dirty/saved state, valid PNG metadata, path traversal rejection and non-PNG rejection.

## Verification
- `PetStudioAssetImportCheck`: PASS.
- `PetStudioAndCapeTimelineCheck`: PASS.
- `CosmeticModelLibraryCheck`: PASS.
- `CosmeticVariantLibraryCheck`: PASS.
- `CosmeticRenderBridgeCheck`: PASS.
- `CosmeticAnimationStudioCheck`: PASS.
- `PetGroupControllerCheck`: PASS.
- Catalogue validator: 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- ZIP integrity and SHA-256 verified.

## Still pending
- Connect the editor model to the actual in-game Pet Studio screen and configuration persistence.
- Add a user-facing file picker, full PNG decode/CRC validation, texture atlas generation, material/shader integration and GPU upload.
- Register verified Minecraft 26.3 player/world render callbacks for shoulder pets, ground pets, capes and cosmetic animations.
- Compile both editions using Java 25 and the pinned Gradle/Fabric toolchain; launch and test in Minecraft; benchmark FPS and effect limits.

This stage adds source-level editor and import-validation foundations only. It does not claim visible in-game cosmetics, complete PNG decoding, Fabric compilation, JAR builds or FPS gains.
