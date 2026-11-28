package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoBoatSelectModule extends ContextualHotbarSelectModule {
 public AutoBoatSelectModule(){super("Auto Boat Select","Selects a boat when aiming at water.",Items.OAK_BOAT);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && c.world.getBlockState(h.getBlockPos()).isOf(Blocks.WATER);}
}