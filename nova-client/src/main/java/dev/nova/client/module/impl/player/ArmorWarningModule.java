package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/** Sends one action-bar warning per equipment slot when durability gets low. */
public final class ArmorWarningModule extends Module {
    private final NumberSetting threshold = addSetting(new NumberSetting(
            "Threshold %", "Warn when remaining durability reaches this percentage.", 15, 1, 50, 1));
    private final Set<Integer> warnedSlots = new HashSet<>();

    public ArmorWarningModule() {
        super("Armor Warning", "Warns once when equipped armor or the held item is nearly broken.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        check(client, 0, client.player.getMainHandStack(), "Held item");
        for (int i = 0; i < 4; i++) {
            ItemStack stack = client.player.getInventory().armor.get(i);
            check(client, i + 1, stack, "Armor");
        }
    }

    private void check(MinecraftClient client, int slot, ItemStack stack, String label) {
        if (stack.isEmpty() || !stack.isDamageable()) {
            warnedSlots.remove(slot);
            return;
        }
        int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
        int percent = (int) Math.floor(100.0 * remaining / stack.getMaxDamage());
        if (percent > threshold.get()) {
            warnedSlots.remove(slot);
        } else if (warnedSlots.add(slot)) {
            client.player.sendMessage(Text.literal("§dNOVA §7" + label + " durability low: §c"
                    + percent + "% §7(" + stack.getName().getString() + ")"), true);
        }
    }

    @Override
    public void onDisable() {
        warnedSlots.clear();
    }
}
