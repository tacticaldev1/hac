# NOVA — Tracers update

## Added
- Player ESP and Mob ESP now include a **Tracers** toggle.
- Tracers use the module's existing RGB values, so each ESP module can have its own tracer colour.
- Tracers are off by default and are limited to the module's configured range.
- Rendering uses bounded, camera-relative dotted markers rather than relying on raw line-vertex APIs.

## Notes
This update modifies the Fabric source only. A Gradle build and in-game rendering test were not available in the packaging environment.

## HUD theme controls
- The HUD module now exposes **Accent Red**, **Accent Green**, and **Accent Blue** sliders.
- These RGB controls recolour the HUD accent strip, target panel, active-module markers, and custom crosshair.
- Values are stored by NOVA's existing config system.
