package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class FurnaceSelectModule extends ContextualHotbarSelectModule {
 public FurnaceSelectModule(){super("Furnace Select","Selects a furnace while targeting a block.",Items.FURNACE);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
