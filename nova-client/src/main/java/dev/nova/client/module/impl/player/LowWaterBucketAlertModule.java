package dev.nova.client.module.impl.player;

import net.minecraft.item.Items;

public final class LowWaterBucketAlertModule extends InventoryItemAlertModule {
    public LowWaterBucketAlertModule() {
        super("Low Water Bucket Alert", "Warns when your water buckets supply is low.",
                "Water Bucket supply is running low.", Items.WATER_BUCKET, 1);
    }
}
