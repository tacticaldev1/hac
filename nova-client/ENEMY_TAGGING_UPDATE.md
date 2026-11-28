# NOVA Enemy Tagging Update

- Press **F6** while looking at another player to add or remove their enemy tag.
- Enemy tags are stored locally by UUID in `config/nova/enemies.json`.
- Player ESP can render tagged enemies with a red outline/tracer and an `[Enemy]` label.
- Player ESP and Mob ESP settings include **Enemy Highlight** and **Hide Enemies**.
- Existing friend tags take precedence in the label if a player is accidentally present in both lists; remove one tag to avoid overlap.

This is a local client-side marker only. It does not identify hostile intent or infer teams.
