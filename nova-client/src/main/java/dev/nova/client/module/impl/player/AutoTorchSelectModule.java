package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoTorchSelectModule extends ContextualHotbarSelectModule {
 public AutoTorchSelectModule(){super("Auto Torch Select","Selects a torch when targeting a dark block.",Items.TORCH);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult h && c.world.getLightLevel(h.getBlockPos().up())<=7;}
}