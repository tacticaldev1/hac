# NOVA Stage 6 — Search, keybinds, and profiles

## Added
- Live module filtering by module name and description while the ClickGUI module list is open.
- Press Backspace to remove the last search character; category changes clear the search.
- Open a module's settings with right-click, then press `K` to capture a new keyboard keybind. Press Escape to cancel capture.
- `F5` saves the current module/settings/keybind state as the local `slot1` profile.
- `F6` loads `slot1` if it exists. Profiles live under `config/nova/profiles/slot1.json`.
- Profile names are restricted to letters, digits, underscore, and hyphen in the config API.

## Notes
- Profile save/load is local configuration management only; no network or account data is accessed.
- Existing `default.json` remains the active configuration.
- This archive is source-only. A Gradle/Fabric build and in-game test have not been run in this environment.
- Search and keybind interactions are implemented in the existing custom ClickGUI; visual layout/API compatibility still needs testing against the exact Minecraft 1.21.4 Yarn/Fabric toolchain.
