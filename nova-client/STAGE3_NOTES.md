# NOVA Stage 3 — Visual foundation

Added and registered:
- Player ESP: configurable distance and RGB outline settings.
- Mob ESP: configurable distance and RGB outline settings.
- Item ESP: configurable distance and RGB outline settings.
- Storage ESP: scans already-loaded chunks only and outlines chests, trapped chests, ender chests, barrels and shulker boxes.

Rendering is client-side through Fabric `WorldRenderEvents.AFTER_ENTITIES` and buffered line rendering.
The entity distance/health settings are stored for a later billboard-label renderer; text labels are not implemented in this stage.
No X-ray, freecam, anti-cheat bypass, or through-wall entity discovery is included.

## Verification status
This source stage has not been compiled against the remote Minecraft/Fabric dependencies in this environment. Treat the build as unverified until `gradlew build` succeeds on a Java 21 machine.
