# NOVA Stage 7 — Configuration Import / Export

## Added
- `F7` writes the current live module state and settings to `.minecraft/config/nova/exported.json`.
- `F8` imports `.minecraft/config/nova/exported.json` into the active config and applies it.
- Import checks that the file parses as a JSON object before replacing `default.json`.
- Existing named profiles remain available through the Stage 6 profile manager.

## Manual workflow
1. Launch Minecraft with NOVA.
2. Press `F7` to export the current setup.
3. Copy `config/nova/exported.json` to back it up or share it.
4. Place a trusted NOVA JSON export at that path and press `F8` to import it.

Do not import configuration files from untrusted sources. JSON parsing validation is basic structural validation, not a security audit.

## Verification
The source archive was checked for ZIP integrity. A Gradle/Fabric build and in-game test were not run in this environment. Stage 7 is source-only; it does not include a compiled JAR or Windows EXE.
