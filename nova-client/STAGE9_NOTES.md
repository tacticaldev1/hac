# Stage 9 — ESP labels

- Added billboard labels above player and mob ESP targets.
- Distance and health toggles from the shared ESP settings now control label content.
- Distance is displayed in blocks (m suffix); health is shown to one decimal place.
- Fixed two malformed escaped newline sequences in the Stage 8 VisualRenderer source.
- Labels are client-rendered and only appear for entities already present in the client world.

## Verification
The archive is ZIP-integrity checked. A Gradle/Fabric compile and in-game test were not run in this environment; exact Minecraft 1.21.4 Yarn/Fabric API compatibility remains unverified.
