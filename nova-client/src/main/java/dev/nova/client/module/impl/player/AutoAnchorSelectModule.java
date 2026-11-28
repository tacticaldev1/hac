package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoAnchorSelectModule extends ContextualHotbarSelectModule {
 public AutoAnchorSelectModule(){super("Auto Anchor Select","Selects a respawn anchor when aiming at one.",Items.RESPAWN_ANCHOR);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && c.world.getBlockState(h.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR);}
}