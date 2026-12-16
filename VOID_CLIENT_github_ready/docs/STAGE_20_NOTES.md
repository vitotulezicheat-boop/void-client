# Stage 20 — Pet Studio presets and animated cape timeline

## Added
- `PetStudioProfileStore` defines immutable, validated Pet Studio profiles with up to 32 companions, species, shoulder/ground slots, animation behaviors, scale, seasonal-outfit flag, formation, spacing and yaw-follow preference.
- Added three starter presets: Penguin Parade, Shoulder Companions and Fox Circle.
- Added a versioned, dependency-free UTF-8/Base64 text codec for profile export/import. Decoding validates format, counts, enum values, IDs and profile constraints; profiles round-trip without losing non-ASCII text.
- `CapeFrameSequence` defines user-authored ordered texture-resource frames with per-frame duration, sway and twist, plus LOOP, ONCE and PING_PONG playback. Sampling is deterministic and allocation-light; no filesystem paths or arbitrary URLs are loaded by this data layer.
- These APIs are renderer-neutral data and timeline foundations. They do not create an actual screen, file picker, texture upload, cape GPU renderer or Minecraft entity attachment.

## Verification
- `PetStudioAndCapeTimelineCheck`: three built-in presets, custom profile round-trip, timeline frame selection, one-shot completion and ping-pong playback.
- Existing checks pass: `CosmeticModelLibraryCheck`, `CosmeticVariantLibraryCheck`, `CosmeticRenderBridgeCheck`, `CosmeticAnimationStudioCheck` and `PetGroupControllerCheck`.
- Catalogue remains 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.
- ZIP integrity and SHA-256 verified.

## Still pending
- Connect Pet Studio and Cape Studio screens to the in-game GUI and persistent config layer.
- Implement user-facing image/texture import and safe resource validation, atlas generation, material/shader integration and actual cape animation rendering.
- Connect pet slots and group positions to verified Minecraft 26.3 player/world render callbacks.
- Java 25/Gradle Fabric compilation, FULL/VISUALS JARs, in-game appearance checks and FPS benchmarks.

Stage 20 does not claim that custom capes or pets are visible in-game. It adds tested profile and timeline source foundations only.
