package dev.nova.client.module.impl.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class ArmorDurabilityAlertModule extends StatusAlertModule {
    public ArmorDurabilityAlertModule() {
        super("Armor Durability Alert", "Warns when any equipped armor piece is wearing out.",
                "An equipped armor piece is low on durability.", 20, 1, 100, 1);
    }

    @Override protected boolean isTriggered(MinecraftClient client) {
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isDamageable()) {
                double remaining = 100.0 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
                if (remaining <= threshold.get()) return true;
            }
        }
        return false;
    }
}
