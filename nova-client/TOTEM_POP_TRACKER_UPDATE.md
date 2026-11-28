# NOVA Totem Pop Tracker Update

- Added a configurable Combat Notifications HUD setting.
- Added client-side detection of the common totem activation effect signature (Regeneration, Absorption and Fire Resistance) on nearby player entities.
- Displays short-lived NOVA notifications with the detected player's name.

Detection is heuristic, not authoritative: servers can change or suppress effects, and other mechanics may produce similar effects. It observes only player entities and status effects visible to the client. Compilation and in-game testing have not been run in this environment.
