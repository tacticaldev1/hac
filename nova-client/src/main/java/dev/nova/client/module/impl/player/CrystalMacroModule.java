package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class CrystalMacroModule extends HotbarItemMacro {
    public CrystalMacroModule() {
        super("Crystal Macro", "Quick-uses an End Crystal from the hotbar.", Items.END_CRYSTAL);
    }
}
