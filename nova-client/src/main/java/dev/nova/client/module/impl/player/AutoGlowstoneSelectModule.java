package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoGlowstoneSelectModule extends ContextualHotbarSelectModule {
 public AutoGlowstoneSelectModule(){super("Auto Glowstone Select","Selects glowstone when aiming at a respawn anchor.",Items.GLOWSTONE);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && c.world.getBlockState(h.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR);}
}