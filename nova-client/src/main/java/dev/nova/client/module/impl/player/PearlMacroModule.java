package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/** One-shot hotbar ender pearl macro, activated by toggling the module. */
public final class PearlMacroModule extends Module {
    private boolean pending;

    public PearlMacroModule() {
        super("Pearl Macro", "Quick-throws an ender pearl from the hotbar when toggled on.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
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
            if (client.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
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
