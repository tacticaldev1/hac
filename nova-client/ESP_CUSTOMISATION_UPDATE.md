# NOVA ESP customisation update

This update adds two independent display controls to the shared Player ESP and Mob ESP settings:

- **Box**: enable or disable the entity outline box while retaining labels.
- **Name**: enable or disable the entity name in the billboard label.

Existing **Distance** and **Health** settings remain available. Health continues to control the health value and health bar. The controls are registered through the existing module settings system and therefore use the existing configuration persistence.

## Verification
- Source files updated: `EntityEspModule.java`, `VisualRenderer.java`.
- ZIP integrity is checked when packaging.
- A Gradle build was not run because Gradle is not installed in this environment.
