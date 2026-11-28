package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Base for context-aware hotbar selection; never uses the selected item automatically. */
public abstract class ContextualHotbarSelectModule extends Module {
    private final Item item;
    protected ContextualHotbarSelectModule(String name, String description, Item item) {
        super(name, description, Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
        this.item = item;
    }
    protected abstract boolean condition(MinecraftClient client);
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || c.currentScreen != null || !condition(c)) return;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = c.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                c.player.getInventory().selectedSlot = i;
                return;
            }
        }
    }
}