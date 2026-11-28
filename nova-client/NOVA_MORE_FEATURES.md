# NOVA — additional HUD features

This update adds five individually configurable HUD readouts to the existing HUD module:

- **Biome** — registry identifier for the biome at the player's current block position.
- **Dimension** — current dimension identifier.
- **Speed** — horizontal velocity expressed in blocks per second (Minecraft blocks are metres in the HUD label).
- **Light Level** — combined light level at the player's feet.
- **Held Durability** — remaining durability percentage for a damageable main-hand item.

All five settings are off by default and are controlled from the existing NOVA ClickGUI under **MISC → HUD**. Existing settings and configuration serialization are retained; the configuration manager already serializes registered BooleanSetting values by their setting names.

## Build

Requires Java 21 and the project's Fabric Loom / Gradle dependencies. Run `gradle clean build` from the project root in an environment with Gradle installed. The build has not been run in this environment because Gradle is not installed here.


## Additional client-side features
- Zoom module: configurable camera FOV, default key C; restores the previous FOV when disabled.
- Target Block Info HUD: optional block name and coordinates for the block under the crosshair.
- Combat event feed: records observed nearby player health loss, zero-health downs, and heuristic totem-pop signatures.
- Repaired accidental literal `\\n` sequences in Java source files that would otherwise prevent compilation.
