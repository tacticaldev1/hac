package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

/** Holds use on the best available hotbar food until hunger is restored. */
public final class AutoEatModule extends Module {
    private final NumberSetting hunger = addSetting(new NumberSetting(
            "Hunger Level", "Start eating at or below this food level.", 14, 1, 20, 1));
    private int previousSlot = -1;

    public AutoEatModule() {
        super("Auto Eat", "Automatically eats food from the hotbar when hungry.", Category.PLAYER,
                GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) {
            release(client);
            return;
        }
        if (client.player.getHungerManager().getFoodLevel() > hunger.get()) {
            release(client);
            return;
        }
        if (previousSlot < 0) {
            int slot = findFood(client);
            if (slot < 0) return;
            previousSlot = client.player.getInventory().selectedSlot;
            client.player.getInventory().selectedSlot = slot;
        }
        client.options.useKey.setPressed(true);
    }

    private static int findFood(MinecraftClient client) {
        int best = -1;
        float bestNutrition = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            var food = stack.get(DataComponentTypes.FOOD);
            if (food == null) continue;
            float nutrition = food.nutrition();
            if (nutrition > bestNutrition) { bestNutrition = nutrition; best = i; }
        }
        return best;
    }

    private void release(MinecraftClient client) {
        if (client.options != null) client.options.useKey.setPressed(false);
        if (previousSlot >= 0 && client.player != null) {
            client.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
    }

    @Override public void onDisable() { release(MinecraftClient.getInstance()); }
}
