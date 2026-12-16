# Stage 4 — Crosshair customization

## Implemented in source
- Added an in-game Crosshair Editor reachable from the module browser.
- Persisted crosshair color (HEX), size, gap, thickness and style independently in each edition's config.
- Added cross, dot and circle rendering styles.
- Added range and format validation; invalid input is not saved.
- Kept the existing Nova, Bunny and custom crosshair enable switches independent; any enabled switch activates the shared renderer.

## Not implemented in this stage
- Vanilla crosshair suppression/replacement.
- Block Outline 3D world rendering, Skeleton player rendering, and Sky preset rendering.
- No new modules are marked implemented beyond the crosshair modules already listed in Stage 3.

## Verification
- Catalogue integrity and Nova/Bunny BOTH-edition rules are checked with `python tools/verify_catalogue.py`.
- This package is source-only. It has not been compiled or tested in Minecraft 26.3. Java 25 is required.
