package dev.nova.client.module.impl;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Master switch and display options for the NOVA overlay. */
public final class HudModule extends Module {
    public final BooleanSetting watermark = addSetting(new BooleanSetting("Watermark", "Show the NOVA title panel.", true));
    public final BooleanSetting activeModules = addSetting(new BooleanSetting("Active Modules", "List enabled modules on the right.", true));
    public final BooleanSetting showFps = addSetting(new BooleanSetting("FPS", "Show current frames per second.", true));
    public final BooleanSetting showCoordinates = addSetting(new BooleanSetting("Coordinates", "Show your current position.", true));
    public final BooleanSetting panelBackground = addSetting(new BooleanSetting("Panel Background", "Draw translucent panel backgrounds.", true));
    public final NumberSetting accentRed = addSetting(new NumberSetting("Accent Red", "HUD theme red channel.", 183, 0, 255, 1));
    public final NumberSetting accentGreen = addSetting(new NumberSetting("Accent Green", "HUD theme green channel.", 122, 0, 255, 1));
    public final NumberSetting accentBlue = addSetting(new NumberSetting("Accent Blue", "HUD theme blue channel.", 255, 0, 255, 1));
    public final BooleanSetting showPing = addSetting(new BooleanSetting("Ping", "Show your network latency.", true));
    public final BooleanSetting showArmor = addSetting(new BooleanSetting("Armor HUD", "Show equipped armor durability icons.", true));
    public final BooleanSetting showKeystrokes = addSetting(new BooleanSetting("Keystrokes", "Show movement key states.", false));
    public final BooleanSetting showCrosshair = addSetting(new BooleanSetting("Custom Crosshair", "Draw a NOVA purple crosshair overlay.", false));
    public final BooleanSetting showTargetInfo = addSetting(new BooleanSetting("Target Info", "Show name, health and distance for the entity under your crosshair.", true));
    public final BooleanSetting showTargetArmor = addSetting(new BooleanSetting("Target Armor", "Show equipped armor for player targets in the target panel.", true));
    public final BooleanSetting showTargetTotems = addSetting(new BooleanSetting("Target Totems", "Show the target player's visible totem count.", true));
    public final BooleanSetting showTargetHeldItem = addSetting(new BooleanSetting("Target Held Item", "Show the target player's main-hand item.", false));
    public final BooleanSetting showCrystalInfo = addSetting(new BooleanSetting("Crystal PvP HUD", "Show crystal count, attack cooldown, nearby crystal and estimated blast info.", false));
    public final BooleanSetting showCombatLog = addSetting(new BooleanSetting("Combat Event Log", "Show observed nearby player damage, downs and totem pops.", false));
    public final BooleanSetting showCombatNotifications = addSetting(new BooleanSetting("Combat Notifications", "Show nearby player totem-pop notifications.", true));
    public final BooleanSetting crystalDamageEstimate = addSetting(new BooleanSetting("Crystal Damage Estimate", "Show an unoccluded raw damage estimate against the entity under your crosshair.", true));
    public final BooleanSetting showClock = addSetting(new BooleanSetting("World Clock", "Show the in-game day time.", false));
    public final BooleanSetting showDirection = addSetting(new BooleanSetting("Direction", "Show the direction you are facing.", false));
    public final BooleanSetting showEffects = addSetting(new BooleanSetting("Status Effects", "Show active potion effects and remaining time.", false));
    public final BooleanSetting effectDurationBars = addSetting(new BooleanSetting("Effect Duration Bars", "Show a remaining-time bar for each active status effect.", true));
    public final NumberSetting effectWarningSeconds = addSetting(new NumberSetting("Effect Warning Seconds", "Highlight effects when their remaining time falls below this many seconds.", 15, 1, 120, 1));
    public final BooleanSetting showBiome = addSetting(new BooleanSetting("Biome", "Show the biome at your current position.", false));
    public final BooleanSetting showDimension = addSetting(new BooleanSetting("Dimension", "Show the current dimension identifier.", false));
    public final BooleanSetting showSpeed = addSetting(new BooleanSetting("Speed", "Show horizontal movement speed in blocks per second.", false));
    public final BooleanSetting showLightLevel = addSetting(new BooleanSetting("Light Level", "Show block light at your feet.", false));
    public final BooleanSetting showBlockInfo = addSetting(new BooleanSetting("Target Block Info", "Show the name and coordinates of the block under your crosshair.", false));
    public final BooleanSetting showHeldDurability = addSetting(new BooleanSetting("Held Durability", "Show remaining durability of the held item.", false));
    public final BooleanSetting showQuickAccess = addSetting(new BooleanSetting("Quick Access HUD", "Show the nine hotbar slots with item counts.", false));
    public final BooleanSetting quickAccessNames = addSetting(new BooleanSetting("Quick Access Names", "Show item names below the hotbar preview.", false));
    public final BooleanSetting quickAccessDurability = addSetting(new BooleanSetting("Quick Access Durability", "Show durability bars for hotbar tools and armour.", true));
    public final BooleanSetting showArmorStatus = addSetting(new BooleanSetting("Armor Status", "Show durability percentage and warning bars for equipped armor.", true));
    public final NumberSetting armorWarningThreshold = addSetting(new NumberSetting("Armor Warning Threshold", "Highlight equipped armor at or below this remaining durability percentage.", 20, 1, 80, 1));
    public final NumberSetting hudX = addSetting(new NumberSetting("HUD X", "Horizontal position of the main HUD stack (screen per-mille).", 8, 0, 1000, 1));
    public final NumberSetting hudY = addSetting(new NumberSetting("HUD Y", "Vertical position of the main HUD stack (screen per-mille).", 8, 0, 1000, 1));
    public final NumberSetting modulesX = addSetting(new NumberSetting("Modules X", "Right edge of the active-module list (screen per-mille).", 992, 0, 1000, 1));
    public final NumberSetting modulesY = addSetting(new NumberSetting("Modules Y", "Vertical position of the active-module list (screen per-mille).", 8, 0, 1000, 1));

    public HudModule() {
        super("HUD", "Configure the NOVA on-screen overlay.", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        setEnabled(true);
    }
}
