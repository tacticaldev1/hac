# NOVA HUD Editor

- Press **F10** to open the HUD editor.
- Drag the main HUD preview to reposition the left-side HUD stack.
- Drag the modules preview to reposition the active-module list.
- Positions are stored as normalized screen coordinates in the HUD module settings and saved to `config/nova/default.json` when dragging ends or the editor closes.
- The existing ClickGUI remains on Right Shift.

The editor uses preview panels so it can be laid out even when individual HUD elements are disabled.

## Verification

Source-level inspection completed. A Gradle build and in-game test were not run in this environment because no Gradle executable or Gradle wrapper is present in the supplied project.
