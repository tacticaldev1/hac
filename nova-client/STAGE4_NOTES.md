# NOVA Stage 4 — Configurable HUD

Added:
- A HUD master module (enabled by default) in the MISC category.
- Right-side active-module list, ordered by label width for a tidy edge alignment.
- Left-side NOVA watermark, FPS readout, and XYZ coordinates.
- ClickGUI settings for each HUD element and optional translucent panel backgrounds.
- HUD preferences use the existing config manager and persist in `config/nova/default.json`.

Also repaired a malformed escaped newline in `NovaClient.java` from the prior archive so the two registration calls are valid separate Java statements.

## Verification status
The archive is source-only. A Fabric/Gradle build could not be run in this environment, so compilation and in-game rendering remain unverified. Build with Java 21 using `gradle build` (or the project's wrapper if one is added) and resolve any mapping/API differences against the selected Fabric 1.21.4 dependencies.

The existing Stage 3 visual renderer is retained unchanged. Its distance/health label text is still not implemented.
