package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowXpBottleAlertModule extends InventoryItemAlertModule {
    public LowXpBottleAlertModule() {
        super("Low XP Bottle Alert", "Warns when your experience bottles supply is low.",
                "XP Bottle supply is running low.", Items.EXPERIENCE_BOTTLE, 8);
    }
}
