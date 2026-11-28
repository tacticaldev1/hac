package dev.nova.client.module.impl.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

public final class ShieldDurabilityAlertModule extends StatusAlertModule {
    public ShieldDurabilityAlertModule() {
        super("Shield Durability Alert", "Warns when a held shield is close to breaking.",
                "Your shield is low on durability.", 20, 1, 100, 1);
    }

    @Override protected boolean isTriggered(MinecraftClient client) {
        var main = client.player.getMainHandStack();
        var off = client.player.getOffHandStack();
        return (main.isOf(Items.SHIELD) && low(main))
                || (off.isOf(Items.SHIELD) && low(off));
    }

    private boolean low(net.minecraft.item.ItemStack stack) {
        if (!stack.isDamageable()) return false;
        return 100.0 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage()
                <= threshold.get();
    }
}
