# Stage 13 — Armor Aura foundation

- Added the new BOTH-edition `Armor Aura` cosmetic module catalogue entry.
- Added a renderer-neutral per-piece planner for helmet, chestplate, leggings and boots.
- Slot selection is independent; the default configuration supports all four pieces.
- Material identifiers are data-driven, so the planner supports leather, chainmail, iron, gold, diamond, netherite and modded armor without a Netherite-only branch.
- Added Cosmic, Cyber, Violet Flame, Ice and Custom palettes, opacity, glow, particle density, animation phase, and optional preservation of vanilla enchantment glint.
- Added module settings for material scope, per-slot selection, palette, animation, glow, particles and opacity.
- Added `ArmorAuraPlannerCheck` covering all four slots, leather and modded armor, enchantment glint, slot filtering and disabled behavior.

This stage creates the configuration and render-planning foundation only. It does not yet register an armor feature renderer or draw the effect in Minecraft. The catalogue status remains `specified` until that renderer is implemented and tested in-game.
