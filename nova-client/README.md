# NOVA Client — staged development build

**Project:** NOVA Client  
**Version:** 1.0.0  
**Target:** Minecraft Java 1.21.4 · Fabric · Java 21 · Windows 10/11

NOVA is an original client-side Fabric project with a black/purple ClickGUI, a module registry, per-module settings, keybind toggles, and JSON persistence. This archive contains the implemented foundation and Stage 2 combat/movement work. It is not yet the full feature list or a verified compiled release.

## Implemented

| Feature | Status | Notes |
|---|---|---|
| Fabric client entrypoint | Implemented | Client-only mod metadata |
| Right Shift ClickGUI | Implemented | Opens/closes through Minecraft key binding |
| Category navigation | Implemented | Combat, Movement, Visual, World, Player, Misc |
| Module toggle UI | Implemented | Enabled state and descriptions |
| Module settings UI | Implemented | Right-click a module; boolean and numeric settings |
| Module keybind polling | Implemented | V = Auto Sprint, B = Fullbright; others unbound |
| Auto Sprint | Implemented | Sprint while moving forward, unless sneaking |
| Fullbright | Implemented | Raises gamma and restores previous value when disabled |
| Coordinates HUD | Implemented | Toggle in Misc category |
| FPS HUD | Implemented | Toggle in Misc category |
| KillAura | Implemented | Nearest visible configured target, within vanilla reach, vanilla attack cooldown |
| Auto Clicker | Implemented | Repeats vanilla crosshair entity attack while physical attack key is held; configurable CPS |
| Aim Assist | Implemented | Bounded rotation toward nearest visible configured target; does not attack |
| Speed | Implemented | Configurable horizontal velocity impulse while movement keys are held |
| Spider | Implemented | Upward nudge while pushing into a wall |
| JSON configuration | Implemented | Module states, key codes, and implemented boolean/numeric settings saved to `.minecraft/config/nova/default.json` |
| Multi-profile manager | Not yet implemented | Planned Stage 5 |
| ESP / X-Ray / rendering modules | Not yet implemented | Planned Stage 3 |
| Full custom HUD editor | Not yet implemented | Planned Stage 4 |
| Windows launcher | Not yet implemented | Planned Stage 6 |

## Requirements

- 64-bit Java Development Kit 21
- Gradle 8.x compatible with Fabric Loom 1.9
- Minecraft Java Edition 1.21.4
- Fabric Loader 0.16.10 or newer for 1.21.4
- Fabric API `0.119.2+1.21.4`

## Build

From this directory run:

```bash
gradle build
```

The remapped Fabric mod should be written to `build/libs/`. This archive does not contain a Gradle wrapper JAR because the preparation environment had no Gradle installation and could not download the wrapper distribution. Fabric Loom and Minecraft dependencies must be resolved from the network on the build machine.

## Install

1. Install Java 21.
2. Install Fabric Loader for Minecraft 1.21.4.
3. Run `gradle build` from this project folder.
4. Copy the remapped NOVA JAR from `build/libs/` into `.minecraft/mods/`.
5. Install Fabric API `0.119.2+1.21.4` into `.minecraft/mods/`.
6. Start the Fabric 1.21.4 profile.
7. Press **Right Shift** to open NOVA.

## Controls

- **Right Shift:** open/close ClickGUI.
- **V:** toggle Auto Sprint.
- **B:** toggle Fullbright.
- **Right-click a module row:** open its settings.
- **Left-click a module row:** toggle it.
- **Left-click a boolean setting:** toggle it.
- **Click the left/right half of a numeric setting:** decrease/increase by one step.
- **Backspace:** return from module settings.

Other modules are unbound by default. Their key codes can be changed in the JSON configuration or source; an in-GUI keybind editor is not included yet.

## Configuration

NOVA loads and saves `default.json` under `.minecraft/config/nova/`. The file is created automatically. Existing Stage 1 configuration files remain readable; missing setting maps are treated as empty. If a file is malformed, NOVA logs a warning and continues with defaults. Back up the file before manual edits.

## Behavior and limitations

- KillAura only selects visible living targets in the configured range. Its default range is 3 blocks and it waits for vanilla attack cooldown. It does not extend reach or bypass server-side checks.
- Auto Clicker only acts while the normal attack key is held and the crosshair is over a visible living entity. It does not synthesize operating-system input.
- Aim Assist only adjusts local view rotation toward a visible target; it does not attack.
- Speed and Spider modify local movement velocity. Server movement rules and collision checks still apply; no anti-cheat bypass is included.
- Modules that are not listed as implemented above are not present as working features. They will be added in later stages rather than represented by nonfunctional buttons.
- No credential storage/collection, anti-cheat bypass, or destructive world functionality is included.

## Troubleshooting

- **Mod does not appear:** confirm Fabric 1.21.4, Java 21, and Fabric API are installed.
- **Missing dependency:** install Fabric API `0.119.2+1.21.4` and restart.
- **GUI does not open:** check Controls for the NOVA key binding; default is Right Shift.
- **Settings do not persist:** inspect `.minecraft/config/nova/default.json` and check the game log for `[NOVA]` warnings.
- **Fullbright does not restore:** disable Fullbright before removing the mod; it restores the gamma value captured on enable.
- **Gradle resolution fails:** verify network access to Fabric Maven and Maven Central, then retry `gradle build --refresh-dependencies`.

## Verification status

The source was reviewed against the published Yarn 1.21.4+build.8 API documentation for the combat interaction method and input bindings. A complete Gradle compile and in-game runtime test have **not** been performed: Java 21 is available in the preparation environment, but Gradle is absent and outbound dependency downloads are blocked. No compiled JAR or Windows EXE is claimed in this archive.

## License

Private testing project. All rights reserved unless a separate license is added.


## Stage 6
See `STAGE6_NOTES.md` for module search, keybind capture, and local profile controls.

## Stage 7 — configuration portability

- Press **F7** to export the current configuration to `config/nova/exported.json`.
- Press **F8** to import that file after basic JSON-object validation.
- See `STAGE7_NOTES.md` for the manual backup/share workflow.

This stage remains source-only and has not been compiled or tested in Minecraft.
\n\n## Stage 8\nSee `STAGE8_NOTES.md` for the Projectile ESP module and its limitations.\n

See `STAGE9_NOTES.md` for Stage 9 ESP label additions and verification status.


## Stage 10
See `STAGE10_NOTES.md` for ESP health bars and renderer fixes.


## NOVA HUD expansion (November 2026)

The HUD now also supports optional ping, armor durability icons, movement keystrokes,
a NOVA-purple custom crosshair, and a target information panel (name, health, and
distance for the entity currently under the crosshair). These options are controlled
from the HUD module settings and persist through the existing configuration manager.

This is a source update only. A Gradle compile and in-game verification have not been
performed in this environment.
