package dev.nova.client.module.impl.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;

/** Shared count-based alert for important inventory supplies. */
public abstract class InventoryItemAlertModule extends StatusAlertModule {
    private final Item item;

    protected InventoryItemAlertModule(String name, String description, String message,
                                        Item item, double threshold) {
        super(name, description, message, threshold, 0, 128, 1);
        this.item = item;
    }

    @Override protected final boolean isTriggered(MinecraftClient client) {
        return count(client, item) <= threshold.get();
    }
}
