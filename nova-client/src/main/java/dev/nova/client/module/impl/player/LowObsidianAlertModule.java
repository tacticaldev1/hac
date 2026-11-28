package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowObsidianAlertModule extends InventoryItemAlertModule {
    public LowObsidianAlertModule() {
        super("Low Obsidian Alert", "Warns when your obsidian supply is low.",
                "Obsidian supply is running low.", Items.OBSIDIAN, 8);
    }
}
