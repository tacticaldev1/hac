package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class ShieldMacroModule extends HotbarItemMacro {
    public ShieldMacroModule() {
        super("Shield Macro", "Raises a Shield from the hotbar for a quick defensive action.", Items.SHIELD);
    }
}
