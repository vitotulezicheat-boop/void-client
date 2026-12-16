# Preserved feature specifications

This file records important user-confirmed requirements. These are requirements, not claims of completed implementation.

## Project-wide rules

- Deliver a Fabric in-game client mod, not a standalone launcher/client.
- Keep FULL and VISUALS as separate installable editions.
- Additive-only: do not remove, rename, replace, redesign, reorganize, simplify or change an existing specified feature without explicit permission.
- Nova and Bunny are visual-client collections, not cheat collections. Every recovered Nova and Bunny module is available in both FULL and VISUALS. Keep Nova and Bunny as separate top-level navigation sections.
- Preserve the existing FULL/VISUALS boundary for original ULTIMATE LARP features.

## Visual design

- Dark black/deep-purple interface with neon purple/magenta accents, translucent rounded panels, subtle glow and shadow.
- Shared GUI foundation for both editions, with separate edition metadata and feature availability.
- Nova and Bunny retain their own distinct navigation, category organization, module cards, settings and visual identity.

## Block Outline

Keep every existing layer and setting independently configurable:

1. Full 3D outline around all 12 block edges.
2. Translucent tinted top-face surface.
3. Symmetrical glowing dot grid.
4. Optional ground-level diamond perimeter.
5. Selectable purple/magenta glass-like rectangular face highlight with a bright neon-purple perimeter and translucent fill.
6. On the targeted block face, preserve the exact center-outward order: small solid purple center dot; larger purple circle split into 3 separate arcs; larger white circle split into 3 separate arcs; bold purple L-shaped corner brackets at the face corners.
7. Recreate the additional outline variants from the supplied GIF without replacing the layers above.

## Other confirmed visual/cosmetic requirements

- Skeleton exists in both editions as player-rendering/cosmetic rendering, not detection or scanning. Include flat stick-figure and glowing articulated 3D styles, configurable glow, RGB/HEX color, opacity, thickness, outline, fill and animation.
- Walking Hands animation.
- Dedicated Totem Customizer.
- Purple camo pickaxe cosmetic in a purple tone coordinated with Block Outline.
- White block outline on stepping onto a block belongs to Shockwave, not Block Outline.
- Floating white glowing player/skin effect from the final GIF frame is a Kill Effects option.
- Additional sky reference (`2023.mp4`) is an additive selectable preset inside the existing Sky module. Preserve Bunny Sky, Nova Custom Sky, Majestic Skies and all existing presets. Its exact visual/animation details still require inspection.

## Nova and Bunny

- All recovered Nova and Bunny visual-client modules are marked BOTH in `modules.tsv`. They must not be excluded from VISUALS merely because the original ULTIMATE LARP gameplay modules have edition restrictions.
- Nova's HUD editor, profile manager, waypoint manager, Dynamic Island, stat slots and hotkeys are tracked in `project-features.tsv`.
- Bunny's left navigation, module search/filter, HUD editor, Locker, Texture Packs, presets and Borderless Fullscreen behavior are tracked in `project-features.tsv`.
- Borderless Fullscreen must preserve the entire game view without cropping or cutting HUD/content and restore previous display settings when disabled.

## Bunny performance descriptions recovered from the video

- Background FPS: cap window rendering to 30 FPS.
- Block Faces: cache partial-block face visibility checks.
- HUD Geometry: reuse rounded shapes rather than rebuilding paths.
- Smooth Chunk Uploads: spread queued terrain uploads across frames.
- Hidden Chests: skip closed chests sealed inside solid blocks.
- Dropped Items: hide items and XP fully behind solid blocks.
- Entity Culling: hide mobs fully behind solid blocks.
- Bunny Terrain Renderer: Bunny's batched chunk drawing; turn it off if FPS is lower with it enabled.

These descriptions still need implementation-level validation against the original reference and Minecraft 26.3 APIs.


## FULL-only client expansion and staff live tracking

- Add all recovered missing module names from Meteor, Wurst, Sober, Krypton, Anubis, Gooba and 67 Client to the FULL-only catalogue.
- All imported entries remain FULL-only; Nova and Bunny remain compatible with both editions.
- All analysis, scanning, chunk, region, ESP-for-finding, and GEEG investigation modules are categorized under Basefinder.
- Add Staff Live Tracker to FULL: configurable staff roster, YouTube/TikTok channel handles, live-status detection where public platform interfaces permit, in-game alerts, optional sound, and live roster. Platform availability and API restrictions must be handled honestly.
- Catalogue entries are specifications only until their code is implemented and tested.

## VOID CLIENT rebrand and 2105.mp4 reference additions

- Official product name is **VOID CLIENT**. Apply this to title screen, in-game GUI, module browser, notifications, documentation, metadata and FULL/VISUALS distributable filenames.
- Preserve existing internal setting keys/resource identifiers where possible so existing per-edition settings remain readable during the rebrand.
- Recreate the reference module-browser structure: left category navigation, searchable two-column module cards, short descriptions, enabled-state indicators, individual settings panels, scrollable lists, and a blurred/dimmed gameplay backdrop. Keep the established black/deep-purple/neon-purple brand rather than copying another client's exact branding.
- Add the readable modules from 2105.mp4 to the appropriate catalogue categories. FULL-only gameplay/server automation remains FULL-only; visual/cosmetic modules remain BOTH. The video counter says 175, but only legible names/descriptions are treated as recovered; do not fabricate the unreadable remainder.
- New shared CS2 Knife module: available in BOTH. Provide a selectable library of every CS2 knife type, per-knife inspect/idle/return animations, Butterfly flip/inspect behavior, Karambit spin/inspect behavior, animation speed, keybind, first-person position/scale/rotation, and selectable finishes/camos. Use original/recreated mod assets; do not require CS2 to be installed. The catalogue must be maintainable as CS2 adds knife types/finishes; do not claim literal completeness until the asset inventory is verified.
- New Atmosphere module settings from 2105.mp4: world/colour modes, colour radius, planet, sky-light world, sky grid, shooting stars, star amount, floating cubes and bloom. Preserve all previously specified atmosphere and sky presets.
- Add Cyber and Gray atmosphere presets, alongside Violet Aurora and prior sky presets. Spatial application modes: around player, follow player, fixed/world area, and travel-through-world/regions. Include radius, fade/transition distance and blending. Allow atmosphere to follow the player or remain anchored to world coordinates; transitions must be smooth and configurable.

## Project-wide module settings contract

Every module should have a dedicated settings panel containing all controls relevant to its behavior. Do not add meaningless settings to modules that cannot use them. Supported setting types include toggles, dropdowns, numeric sliders/inputs, RGB/HEX colors, keybinds, position/scale, opacity, animation timing/speed/direction/easing, glow/outline/shadow, depth behavior, presets, save/duplicate/reset. Settings must persist independently in FULL and VISUALS, and unsupported options must be clearly marked rather than presented as working.

Examples:
- Spotify Lyrics: world-space lyrics that can render in front of blocks; font family/style, color, size, spacing, placement, movement, animation, opacity, glow, outline and background.
- HUD widgets/keybinds: drag position, scale, layout, font, colors, opacity, panel background, border, glow, compact/expanded mode, visibility and key assignment.
- Emotes/character cosmetics: animation selection, speed, pose, movement, return/flip timing, wings, particles, trails and colors.

## Earlier video-derived additions retained

- VOID CLIENT main menu from 2094.mp4: animated starry/forest/moon background, VOID CLIENT logo, floating animated object, movable animated player model using the user's skin, drag rotation, idle poses and acrobatic flip on return to the original position. Preserve all normal Minecraft menu actions.
- Keybinds/HUD widgets: draggable active-module keybind panel, live key labels, independent widget visibility, layouts and customizable appearance.
- Emotes and effects from 2079.mp4 and 2080.mp4: retain the reviewed emote/animation references, group poses, character effects, storm/aurora skies, blue flame/orbit effects, energy effects, afterimages, trails, ground auras and slash effects as separately selectable options. Do not merge these into one fixed preset.
- Global customization: font, RGB/HEX color, position, size, spacing, opacity, glow, shadows, outline, animation speed/direction/timing, background and presets wherever each feature supports them.
- All above visual/menu/cosmetic systems are BOTH unless a specific behavior is explicitly gameplay automation. Existing Nova and Bunny collections remain BOTH and separate.
