package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoCrystalSelectModule extends ContextualHotbarSelectModule {
 public AutoCrystalSelectModule(){super("Auto Crystal Select","Selects an end crystal when aiming at obsidian or bedrock.",Items.END_CRYSTAL);}
 @Override protected boolean condition(MinecraftClient c){if(!(c.crosshairTarget instanceof BlockHitResult h))return false;var s=c.world.getBlockState(h.getBlockPos());return s.isOf(Blocks.OBSIDIAN)||s.isOf(Blocks.BEDROCK);}
}