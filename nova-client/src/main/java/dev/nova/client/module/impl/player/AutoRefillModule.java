package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

/**
 * Refills a hotbar slot only with the same item that was in that slot before
 * it became empty. This avoids silently replacing a used stack with junk.
 */
public final class AutoRefillModule extends Module {
    private final ItemStack[] previousHotbar = new ItemStack[9];

    public AutoRefillModule() {
        super("Auto Refill", "Refills emptied hotbar slots from matching inventory stacks.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
        for (int i = 0; i < previousHotbar.length; i++) previousHotbar[i] = ItemStack.EMPTY;
    }

    @Override
    public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.interactionManager == null || c.currentScreen != null) {
            snapshot(c);
            return;
        }

        for (int hot = 0; hot < 9; hot++) {
            ItemStack current = c.player.getInventory().getStack(hot);
            ItemStack previous = previousHotbar[hot];

            if (!current.isEmpty()) {
                previousHotbar[hot] = current.copy();
                continue;
            }
            if (previous.isEmpty()) continue;

            for (int inv = 9; inv < 36; inv++) {
                ItemStack candidate = c.player.getInventory().getStack(inv);
                if (!candidate.isEmpty() && candidate.isOf(previous.getItem())) {
                    c.interactionManager.clickSlot(c.player.playerScreenHandler.syncId,
                            inv, hot, SlotActionType.SWAP, c.player);
                    previousHotbar[hot] = ItemStack.EMPTY;
                    return;
                }
            }
        }
    }

    private void snapshot(MinecraftClient c) {
        if (c.player == null) return;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = c.player.getInventory().getStack(i);
            previousHotbar[i] = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        }
    }

    @Override
    public void onDisable() {
        for (int i = 0; i < previousHotbar.length; i++) previousHotbar[i] = ItemStack.EMPTY;
    }
}
