package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowGlowstoneAlertModule extends InventoryItemAlertModule {
    public LowGlowstoneAlertModule() {
        super("Low Glowstone Alert", "Warns when your glowstone supply is low.",
                "Glowstone supply is running low.", Items.GLOWSTONE, 8);
    }
}
