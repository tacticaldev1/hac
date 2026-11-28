package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class GlowstoneMacroModule extends HotbarItemMacro {
    public GlowstoneMacroModule() {
        super("Glowstone Macro", "Quick-uses Glowstone from the hotbar, including charging a Respawn Anchor.", Items.GLOWSTONE);
    }
}
