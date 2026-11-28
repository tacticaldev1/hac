package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Uses an available hotbar axe against a blocking target while attack is held. */
public final class AutoShieldBreakModule extends Module {
    private final NumberSetting delayTicks = addSetting(new NumberSetting(
            "Delay Ticks", "Minimum ticks between axe attacks.", 8, 1, 30, 1));
    private int cooldown;

    public AutoShieldBreakModule() {
        super("Auto Shield Break", "Temporarily selects a hotbar axe to attack a blocking target.",
                Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;
        if (cooldown > 0) cooldown--;
        if (cooldown > 0 || !client.options.attackKey.isPressed()
                || !(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive() || !target.isBlocking()) return;

        int axeSlot = findAxe(client);
        if (axeSlot < 0) return;
        int previous = client.player.getInventory().selectedSlot;
        client.player.getInventory().selectedSlot = axeSlot;
        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        client.player.getInventory().selectedSlot = previous;
        cooldown = delayTicks.get().intValue();
    }

    private static int findAxe(MinecraftClient client) {
        var inv = client.player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            var item = inv.getStack(slot).getItem();
            if (item == Items.NETHERITE_AXE || item == Items.DIAMOND_AXE
                    || item == Items.IRON_AXE || item == Items.GOLDEN_AXE
                    || item == Items.STONE_AXE || item == Items.WOODEN_AXE) return slot;
        }
        return -1;
    }

    @Override public void onDisable() { cooldown = 0; }
}
