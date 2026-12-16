# Source client module audit

## Sources checked

- Meteor Client source registry: https://github.com/MeteorDevelopment/meteor-client/blob/master/src/main/java/meteordevelopment/meteorclient/systems/modules/Modules.java
- Wurst official category inventory: https://wurst.wiki/categories
- Krypton public module catalogue: https://kryptonofficial.org/modules
- Anubis published module catalogue: https://www.anubisclient.cc/features and release overview: https://anubisclient.co.uk/
- Gooba public interactive catalogue: https://goobaaclient.vercel.app/
- 67 Client public module library: https://67clientofficial.com/modules
- Sober Client: public module inventory was not reliably recoverable in this pass.

## Import policy

- Add only names not already represented in the current ULTIMATE LARP / Nova / Bunny catalogue, using punctuation-insensitive name matching to avoid obvious duplicates.
- All imported client-expansion rows are `FULL_ONLY`. Existing Nova and Bunny rows remain `BOTH`.
- Existing feature rows are not deleted, renamed, or rewritten except for the user's requested category move from `World Analysis` and GEEG into `Basefinder`.
- The imported module names are catalogue requirements, not completed implementations. Every item still needs behavior, settings, compatibility review, implementation and testing.
- Old-version-only Wurst entries (Wurst 6 / Minecraft 1.8) are not targeted for Minecraft 26.3.

## Known coverage caveats

The source catalogues vary by release and may contain private or server-specific features. The public Sober inventory was not verifiable, and the latest 67 Client build is partly Discord-gated. Anubis and Gooba public pages expose only the data available in their public catalogues. Do not describe this list as exhaustive until those gaps are resolved.
