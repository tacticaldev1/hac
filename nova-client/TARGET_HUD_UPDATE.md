# NOVA Target HUD Update

Added configurable player-target details to the existing HUD target panel:

- Target Armor: renders the target player's equipped armor icons.
- Target Totems: counts totems visible in the target player's inventory and offhand.
- Target Held Item: optionally displays the target player's main-hand item.
- Health now displays current and maximum health, alongside target distance.

The three display options are in the HUD module settings and use the existing configuration system.

Note: totem counts are limited to inventory/offhand contents exposed by the client; hidden storage or server-side state cannot be inspected. Build and in-game verification were not available in this environment.
