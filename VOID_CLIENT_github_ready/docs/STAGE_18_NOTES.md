# Stage 18 — cosmetic animation and seasonal accessory source

## Added
- `CosmeticAnimationStudio` provides deterministic species-aware pet poses for idle, follow-walk, follow-run, sleep, look-at-player and play behaviors. It animates the named limbs, head, wings, ears and tails present in the variant rigs.
- Added motion sampling for articulated capes with bounded wind response across root/mid/tip panels, and five-segment tails with damped response to movement, turns and vertical impulses.
- `SeasonalCosmeticLibrary` adds seven immutable 3D accessory meshes: animated Christmas hat, winter antlers, Easter bunny ears, Halloween pumpkin cap, Valentine's heart, summer sun hat and winter earmuffs.
- Accessories expose season, attachment anchor, base/accent colors, triangle mesh, UV coordinates and animation availability. The Christmas hat includes a bob/tilt and dangling-tip pose channel.
- All additions are renderer-neutral and share immutable source geometry; no per-frame mesh rebuilding is required by these sampling APIs.

## Verification
- `CosmeticAnimationStudioCheck`: pet species pose channels, cape wind response, tail motion, accessory mesh/UV presence, seasonal filtering and animated Christmas hat pose changes.
- Existing `CosmeticVariantLibraryCheck`, `CosmeticModelLibraryCheck` and `CosmeticRenderBridgeCheck` remain passing.
- Catalogue remains 568 entries; no module catalogue rows or FULL/VISUALS boundaries were changed. Nova and Bunny remain available in BOTH editions.

## Not yet implemented
- Minecraft 26.3 Fabric player/pet/cape render callbacks, GPU upload, texture atlas packing, authored textures and shader/material hookup.
- Actual pet path-following/group formations, network/shared visibility, shoulder/world placement and in-game accessory attachment.
- Full JDK 25/Gradle Fabric build, FULL/VISUALS JARs, in-game visual verification and FPS benchmarks.

This stage adds tested source-level animation sampling and 3D accessory meshes. It does not claim that these cosmetics are visible in Minecraft yet.
