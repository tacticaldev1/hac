package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/** Uses a hotbar splash potion when health falls below the configured threshold. */
public final class AutoPotModule extends Module {
    private final NumberSetting healthThreshold = addSetting(new NumberSetting(
            "Health Threshold", "Use a splash potion at or below this health.", 8, 2, 18, 1));
    private final NumberSetting cooldown = addSetting(new NumberSetting(
            "Cooldown Ticks", "Minimum delay between automatic potion uses.", 40, 10, 200, 5));
    private int cooldownTicks;

    public AutoPotModule() {
        super("Auto Pot", "Uses a hotbar splash potion when your health gets low.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;
        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }
        if (client.player.getHealth() > healthThreshold.get()) return;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.SPLASH_POTION)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;
        int previous = client.player.getInventory().selectedSlot;
        client.player.getInventory().selectedSlot = slot;
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        client.player.getInventory().selectedSlot = previous;
        cooldownTicks = cooldown.get().intValue();
    }

    @Override public void onDisable() { cooldownTicks = 0; }
}
