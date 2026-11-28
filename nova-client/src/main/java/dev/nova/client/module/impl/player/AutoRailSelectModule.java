package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoRailSelectModule extends ContextualHotbarSelectModule {
 public AutoRailSelectModule(){super("Auto Rail Select","Selects rails when targeting a solid block while sneaking.",Items.RAIL);}
 @Override protected boolean condition(MinecraftClient c){return c.player.isSneaking() && c.crosshairTarget instanceof BlockHitResult h && c.world.getBlockState(h.getBlockPos()).isSolidBlock(c.world,h.getBlockPos());}
}