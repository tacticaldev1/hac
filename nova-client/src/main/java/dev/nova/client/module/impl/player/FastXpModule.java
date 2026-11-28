package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/** Repeatedly uses hotbar experience bottles while enabled. */
public final class FastXpModule extends Module {
    private final NumberSetting interval = addSetting(new NumberSetting(
            "Use Interval", "Ticks between experience bottle throws.", 3, 1, 20, 1));
    private int ticks;

    public FastXpModule() {
        super("Fast XP", "Quickly throws experience bottles from your hotbar while enabled.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;
        if (++ticks < interval.get()) return;
        ticks = 0;
        int slot = findSlot(client, Items.EXPERIENCE_BOTTLE);
        if (slot < 0) return;
        int previous = client.player.getInventory().selectedSlot;
        client.player.getInventory().selectedSlot = slot;
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        client.player.getInventory().selectedSlot = previous;
    }

    private static int findSlot(MinecraftClient client, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }
}
