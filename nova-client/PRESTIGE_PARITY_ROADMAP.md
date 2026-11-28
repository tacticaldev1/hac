# NOVA feature parity roadmap

This is an original NOVA implementation plan informed by the public Prestige Client feature catalogue. It does not copy Prestige source code, assets, or branding.

## Existing NOVA foundations
- Combat category: existing Aim Assist, Auto Clicker, KillAura modules (their use is not endorsed on public servers).
- Movement category: Sprint, Speed, Spider.
- Visual category: Player/Mob/Item/Storage/Projectile ESP.
- HUD: watermark, active module list, FPS, coordinates, translucent panels, ping, armor durability, keystrokes, custom crosshair, and crosshair target information.
- Configuration: JSON persistence, import/export, named local profiles.
- GUI: category tabs, search, per-module settings, numeric sliders, keybind capture, draggable main panel, and scrolling.

## Implemented in this update
- World clock HUD with in-game HH:MM time.
- Facing HUD with cardinal direction and yaw.
- Active status-effect list with amplifier and remaining duration.
- New HUD options are regular settings and are persisted by the existing config manager.

## Next NOVA development stages
1. HUD editor with draggable individual widgets, scale, opacity, and layout persistence.
2. Visual improvements: ESP style presets, friend highlighting, entity filters, and distance/health labels.
3. Cosmetic hit particles and configurable sound/notification feedback.
4. Motion/trajectory visualisations and private-world damage calculators.
5. Performance diagnostics for NOVA's own render and tick costs.
6. Additional config slots, import validation, and reset-to-default controls.

## Not included
Features designed to automate attacks against other players, manipulate hit registration, extend reach, evade anti-cheat or screen capture, spoof player/network state, or exploit public servers are outside this project scope. Comparable training/visualisation tools can be built for private worlds without automating unfair multiplayer actions.

## Validation
The new Java changes have been source-reviewed but have not been compiled or tested in Minecraft in this environment. Build with Java 21 and Gradle 8.x using `gradle --no-daemon clean build`, then test each new HUD option in a clean 1.21.4 Fabric instance before distributing the JAR.


## Added in the latest NOVA update
- Client-side configurable Zoom module (camera FOV only).
- Target Block Info HUD (block name and coordinates).
- Combat event feed now records observed nearby player health loss, zero-health downs, and heuristic totem-pop signatures.

These are original NOVA implementations, not a complete Prestige feature clone. Anti-cheat bypasses, reach manipulation, hit-registration manipulation, and automated attacks against other players remain excluded.
