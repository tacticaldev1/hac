package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowCobwebAlertModule extends InventoryItemAlertModule {
    public LowCobwebAlertModule() {
        super("Low Cobweb Alert", "Warns when your cobwebs supply is low.",
                "Cobweb supply is running low.", Items.COBWEB, 4);
    }
}
