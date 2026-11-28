# NOVA Player Utility Update

Added two player-side utility modules:

- **Auto Tool** (PLAYER): while the attack key is held on a block, selects the hotbar item with the highest vanilla mining-speed multiplier. Optional Restore Slot returns to the previously selected slot when mining stops. It does not target entities, change reach, or alter packets.
- **Armor Warning** (PLAYER): sends a one-time action-bar warning when the held item or an equipped armor piece reaches the configurable remaining-durability threshold. The warning can trigger again after the item is repaired or replaced.

Both modules are registered with the existing module manager and use existing settings/config persistence.

Validation: source archive integrity checked. Gradle compilation and in-game testing have not been run in this environment.
