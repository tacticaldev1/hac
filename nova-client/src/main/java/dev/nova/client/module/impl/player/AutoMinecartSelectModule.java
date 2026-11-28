package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.BlockState;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoMinecartSelectModule extends ContextualHotbarSelectModule {
 public AutoMinecartSelectModule(){super("Auto Minecart Select","Selects a minecart when aiming at a rail.",Items.MINECART);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && c.world.getBlockState(h.getBlockPos()).getBlock() instanceof AbstractRailBlock;}
}