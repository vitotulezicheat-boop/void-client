# Stage 17 — Cosmetic variants

## Added
- `CosmeticVariantLibrary`: individual low-poly mesh rigs for Butterfly, Karambit, M9 Bayonet, Bayonet, Gut Knife and Talon.
- Pet rigs for Penguin, Parrot, Baby Dragon, Cat, Dog, Fox and Rabbit, with named geometry parts for beaks, wings, horns, ears, muzzles, tails, belly and limbs where appropriate.
- Material descriptors expose base RGB, accent RGB, roughness, metallic, emissive and texture key.
- Finish presets: Factory, Matte, Chrome, Neon, Holographic, Carbon and Festive.
- Vertex UV coordinates and computed flat normals are generated for the variant geometry.
- Variant-aware animation sampling adds Butterfly handle flips and curved-knife inspect rolls.
- `CosmeticRenderBridge.standardWithVariants(maxDistance)` registers the variants and exposes their material definitions to a future renderer.

## Verification
- `CosmeticVariantLibraryCheck`: six knife models, seven pet species, mesh topology presence, finite UVs, normalized normals, finish assignment, animation sampling and bridge routing.
- `CosmeticModelLibraryCheck` and `CosmeticRenderBridgeCheck`: existing Stage 16/15 regression coverage.
- Catalogue validator: 568 entries; Nova (42) and Bunny (141) remain BOTH; FULL-only count remains 354.

## Not yet implemented
- UV atlas packing, authored texture files, final shader/PBR integration and per-knife imported finish textures.
- Full bespoke animation clips for every pet/knife, seasonal accessory mesh catalogue and pet group/follow behavior.
- Minecraft 26.3 Fabric entity/item/world render callbacks, GPU upload and visible in-game rendering.
- Java 25/Gradle Fabric build, FULL/VISUALS JAR validation and Minecraft runtime/FPS tests.

This stage adds source-level 3D geometry and renderer-neutral data only. It does not claim that these cosmetics are visible in-game yet.
