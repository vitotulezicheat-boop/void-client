# Stage 8 — VOID CLIENT rebrand and specification consolidation

## Source changes in this stage

- Rebranded the project display name, module browser title, generated Fabric metadata, mod IDs and archive base name to VOID CLIENT.
- FULL and VISUALS mod IDs are now `void_client_full` and `void_client_visuals`.
- Archive names now use `void-client`.
- Kept the existing Java package and internal `ultimate_larp` resource/settings identifiers stable to avoid unnecessarily breaking old settings and runtime references.
- Added the 2105.mp4 reference-derived GUI, readable module descriptions, CS2 Knife, Atmosphere controls, Cyber/Gray presets and spatial atmosphere behavior to the preserved specification.
- Consolidated the earlier 2079.mp4, 2080.mp4 and 2094.mp4 requirements and the global module-customization contract into `FEATURE_SPECIFICATIONS.md`.
- Added corresponding rows to `project-features.tsv` without changing or deleting the original 562 catalogue rows.

## Validation performed

- Catalogue validation: PASS — all original 562 entries remain; Nova/Bunny BOTH compatibility and 354 FULL-only entries remain intact.
- Block Outline geometry harness: PASS.
- Skeleton geometry harness: PASS.
- ZIP/source package integrity will be checked when the archive is produced.

## Not implemented or verified by this stage

This is a branding/specification integration stage, not completion of the client. The new GUI layout, settings framework, CS2 knife assets/animations, Atmosphere renderer and spatial controls, menu character animation, emote systems, Spotify world-space lyrics, and the remaining module behaviors still require implementation. The full Fabric build and Minecraft 26.3 in-game tests remain pending. The available authoring runtime is Java 21; this project requires Java 25 and Gradle 9.6.0.
