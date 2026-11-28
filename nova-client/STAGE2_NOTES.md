# NOVA Stage 2 — Combat and movement

Stage 2 adds the shared setting model, a settings editor inside the ClickGUI, persistence for boolean/numeric setting values, and five functional modules:

- **KillAura:** nearest visible player/mob filtering, adjustable 2–3 block range, optional rotation, vanilla cooldown.
- **Auto Clicker:** user must hold the normal attack key; attacks the visible living entity under the crosshair at a configurable 1–15 CPS.
- **Aim Assist:** bounded camera correction toward a visible target; does not attack.
- **Speed:** adjustable horizontal movement impulse while movement input is active.
- **Spider:** configurable upward velocity while pressing into a wall.

## GUI usage

- Right-click a module row to open its settings.
- Click a boolean setting to toggle it.
- Click the left or right half of a numeric setting to decrease/increase by one configured step.
- Press Backspace or click the settings header to return to the module list.

## Scope boundaries

This stage does not implement reach modification, critical-hit packet manipulation, anti-knockback, or anti-cheat evasion. Movement changes are ordinary client-side velocity updates and remain subject to server validation. The ClickGUI search field, colour editor, keybind editor, profile manager, and the remaining module families are future stages.

## Verification

- Java 21 compiler check passed for the standalone settings package.
- `DEFAULT_CONFIG.json` and `fabric.mod.json` parse successfully.
- Combat calls and key binding names were checked against Yarn 1.21.4+build.8 Javadocs.
- Full Gradle compilation and in-game test remain unverified because Gradle is not installed and the environment cannot resolve external hosts.
