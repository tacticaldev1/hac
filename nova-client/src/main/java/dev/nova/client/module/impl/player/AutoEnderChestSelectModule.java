package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoEnderChestSelectModule extends ContextualHotbarSelectModule {
 public AutoEnderChestSelectModule(){super("Auto Ender Chest Select","Selects an ender chest when aiming at a storage block.",Items.ENDER_CHEST);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && (c.world.getBlockState(h.getBlockPos()).isOf(Blocks.CHEST)||c.world.getBlockState(h.getBlockPos()).isOf(Blocks.BARREL));}
}