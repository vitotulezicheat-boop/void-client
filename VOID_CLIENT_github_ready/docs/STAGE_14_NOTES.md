# Stage 14 — 3D cosmetic foundation (reconstructed)

The original Stage 14 ZIP was not available in the Library during Stage 15 recovery; only its SHA-256 sidecar remained. To avoid silently losing the Stage 14 milestone, this source package reconstructs its documented renderer-neutral 3D cosmetic foundation on top of the recovered Stage 13 source.

- Added `CosmeticRig3D`: immutable rig/part/vertex/triangle records, six cosmetic rig families (knife, tail, cape, wings, pet, charm), shared standard rig library and animation sampling.
- Added BOTH-edition catalogue specifications for Tails, Pet Studio and Animated Cape Studio; retained CS2 Knife.
- The generic primitive meshes are scaffolding, not final authored cosmetics. They do not yet provide individual knife models, production UVs/textures, detailed pet species, or complete animation clips.
- This reconstruction is not byte-identical to the missing Stage 14 archive. It preserves the documented feature intent, not the original unavailable implementation details.
