package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class WaterBucketMacroModule extends HotbarItemMacro {
    public WaterBucketMacroModule() {
        super("Water Bucket Macro", "Quick-uses a Water Bucket from the hotbar.", Items.WATER_BUCKET);
    }
}
