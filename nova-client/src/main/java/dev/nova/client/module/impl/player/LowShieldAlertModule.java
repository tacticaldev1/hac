package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowShieldAlertModule extends InventoryItemAlertModule {
    public LowShieldAlertModule() {
        super("Low Shield Alert", "Warns when your shields supply is low.",
                "Shield supply is running low.", Items.SHIELD, 1);
    }
}
