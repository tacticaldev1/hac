package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class AnchorMacroModule extends HotbarItemMacro {
    public AnchorMacroModule() {
        super("Anchor Macro", "Quick-places a Respawn Anchor from the hotbar.", Items.RESPAWN_ANCHOR);
    }
}
