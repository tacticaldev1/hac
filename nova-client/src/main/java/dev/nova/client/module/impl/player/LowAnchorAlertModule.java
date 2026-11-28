package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowAnchorAlertModule extends InventoryItemAlertModule {
    public LowAnchorAlertModule() {
        super("Low Respawn Anchor Alert", "Warns when your respawn anchors supply is low.",
                "Respawn Anchor supply is running low.", Items.RESPAWN_ANCHOR, 2);
    }
}
