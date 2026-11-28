package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowArrowAlertModule extends InventoryItemAlertModule {
    public LowArrowAlertModule() {
        super("Low Arrow Alert", "Warns when your arrows supply is low.",
                "Arrow supply is running low.", Items.ARROW, 16);
    }
}
