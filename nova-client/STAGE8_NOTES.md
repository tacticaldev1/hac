# NOVA Stage 8 — Projectile ESP

## Added
- `Projectile ESP` visual module for nearby loaded projectile entities.
- Adjustable render range (8–128 blocks).
- Independent RGB outline controls.
- Render pass uses the same buffered world-outline path as the existing player, mob, item, and storage modules.

## Notes
- The module highlights projectile entities that are already present in the client world; it does not reveal entities that have not been sent to the client.
- The range filter is applied before drawing, and the renderer does not request or load chunks.
- This stage does not add anti-cheat bypasses or server-side behavior.

## Verification
- Source archive integrity checked.
- Fabric/Gradle compilation and in-game testing were not available here. In particular, exact Minecraft 1.21.4 Yarn API compatibility for the projectile entity query remains unverified.
- Source-only delivery; no compiled JAR or Windows EXE is included.
