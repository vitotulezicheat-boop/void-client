# Stage 9 — shared module settings framework

## Implemented in source
- Declarative `ModuleSettingSpec` and `ModuleSettingsCatalog`.
- Reusable `ModuleSettingsScreen` with persistent per-module setting values.
- Right-click opens a module settings panel; left-click behavior is unchanged.
- Generic appearance controls are available for every catalogue module.
- Dedicated Atmosphere, CS2 Knife and Spotify control groups are included.
- Added Atmosphere and CS2 Knife as BOTH-edition catalogue entries.

## Verification
- Catalogue validation verifies unique IDs, allowed edition flags, and preservation of Nova/Bunny BOTH compatibility.
- A standalone Java test validates Cyber/Gray spatial Atmosphere options and CS2 knife/inspect controls.
- Existing geometry harnesses are rerun as source-level regression checks.
- Full Fabric compilation and Minecraft in-game testing remain pending: the available runtime is Java 21, while this project targets Java 25 and Minecraft 26.3.

## Limitations
This stage implements the shared settings UI and persisted setting values, not the rendering/gameplay behaviors those settings will eventually control. Catalogue entries remain specified unless separately marked implemented.
