package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoLadderSelectModule extends ContextualHotbarSelectModule {
 public AutoLadderSelectModule(){super("Auto Ladder Select","Selects ladders when aiming at a block face while climbing.",Items.LADDER);}
 @Override protected boolean condition(MinecraftClient c){return c.player.isClimbing() && c.crosshairTarget instanceof BlockHitResult;}
}