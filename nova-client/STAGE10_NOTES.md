# NOVA Stage 10 — ESP health bars and renderer repair

## Changes
- Added a compact health-ratio bar above living ESP targets when the health option is enabled.
- Bar colour transitions from red at low health to green at full health.
- Repaired malformed newline artifacts in the Stage 9 renderer source.
- Fixed the missing WorldRenderContext parameter used by the entity-label renderer.
- Kept player and mob labels using the existing distance/health settings.

## Verification
The ZIP archive integrity was checked. A Gradle/Fabric build and Minecraft runtime test were not performed; Yarn/Fabric API compatibility remains unverified. This is a source archive, not a compiled mod JAR or Windows executable.
