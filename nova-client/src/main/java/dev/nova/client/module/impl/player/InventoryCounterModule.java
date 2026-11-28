package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import org.lwjgl.glfw.GLFW;

/** Configurable compact inventory item counter. */
public final class InventoryCounterModule extends Module {
    public final BooleanSetting showTotems = addSetting(new BooleanSetting("Totems", "Show Totem of Undying count.", true));
    public final BooleanSetting showCrystals = addSetting(new BooleanSetting("End Crystals", "Show End Crystal count.", true));
    public final BooleanSetting showPearls = addSetting(new BooleanSetting("Ender Pearls", "Show Ender Pearl count.", true));
    public final BooleanSetting showGoldenApples = addSetting(new BooleanSetting("Golden Apples", "Show Golden Apple count.", true));
    public final BooleanSetting showObsidian = addSetting(new BooleanSetting("Obsidian", "Show Obsidian count.", true));
    public final BooleanSetting showAnchors = addSetting(new BooleanSetting("Respawn Anchors", "Show Respawn Anchor count.", true));
    public final BooleanSetting showGlowstone = addSetting(new BooleanSetting("Glowstone", "Show Glowstone count.", true));
    public final BooleanSetting showCobwebs = addSetting(new BooleanSetting("Cobwebs", "Show Cobweb count.", true));
    public final BooleanSetting showWindCharges = addSetting(new BooleanSetting("Wind Charges", "Show Wind Charge count.", true));
    public final BooleanSetting showRockets = addSetting(new BooleanSetting("Firework Rockets", "Show Firework Rocket count.", true));

    public InventoryCounterModule() {
        super("Inventory Counter", "Shows configurable counts of useful items carried in your inventory.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }
}
