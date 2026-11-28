package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class BedSelectModule extends ContextualHotbarSelectModule {
 public BedSelectModule(){super("Bed Select","Selects a bed while targeting a block.",Items.WHITE_BED);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
