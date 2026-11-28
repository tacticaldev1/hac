package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/** Shared one-shot macro: temporarily selects a matching hotbar item and uses it once. */
public abstract class HotbarItemMacro extends Module {
    private final Item item;
    private boolean pending;

    protected HotbarItemMacro(String name, String description, Item item) {
        super(name, description, Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
        this.item = item;
    }

    @Override public void onEnable() { pending = true; }

    @Override public void onTick() {
        if (!pending) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;
        pending = false;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(item)) {
                slot = i;
                break;
            }
        }
        if (slot >= 0) {
            int previous = client.player.getInventory().selectedSlot;
            client.player.getInventory().selectedSlot = slot;
            client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
            client.player.getInventory().selectedSlot = previous;
        }
        setEnabled(false);
    }

    @Override public void onDisable() { pending = false; }
}
