# NOVA Stage 5 — ClickGUI refinement

This stage updates `ClickGuiScreen` with:
- draggable window header and screen-bound clamping;
- scrollable module and setting lists with content clipping;
- continuous mouse-drag number sliders, plus click-to-set;
- a clearer dark/purple header, active category accent, and footer controls;
- config saves after setting and module changes.

Controls:
- Right Shift or Escape: close the GUI
- Left click module: toggle
- Right click module: open its settings
- Left click Boolean setting: toggle
- Click/drag Number setting: adjust
- Mouse wheel: scroll the current list
- Drag the top bar: move the window
- Backspace: return from settings to modules

Verification:
- ZIP integrity is checked when packaged.
- A complete Fabric Loom/Gradle build and in-game test have not been run in this environment. Treat Minecraft API compatibility and runtime behavior as unverified until built against the project's pinned Minecraft 1.21.4/Yarn/Fabric dependencies.
