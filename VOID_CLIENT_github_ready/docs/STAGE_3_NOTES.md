# Stage 3 implementation notes

## Implemented
- Shared HUD crosshair overlay controlled independently by Nova Crosshair, Bunny Crosshair, or ULTIMATE LARP Custom Crosshair.
- Live attack-strength indicator.
- Attack-strength cooldown progress indicators for Nova and Bunny.
- Critical-health warning at 6 HP or lower.
- Held-item total across inventory slots.
- Bunny ping from the local player's server connection info.

## Known limitations
- The overlay does not yet disable vanilla crosshair rendering.
- Crosshair styling controls (shape, RGB/HEX, size, gap, thickness, dynamic hit color) are not yet wired.
- Cooldown progress is attack-strength based; item-specific cooldown registries remain future work.
- Block Outline's specified 3D edge/face/dot/arc layers, Skeleton player rendering, sky replacement/presets, and Speed Lines are not part of this stage.
- No compile or Minecraft runtime test has been performed. Use a Java 25 environment for the project build.
