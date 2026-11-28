package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class SafeAnchorSelectModule extends ContextualHotbarSelectModule {
 public SafeAnchorSelectModule(){super("Safe Anchor Select","Selects a respawn anchor only in the Nether.",Items.RESPAWN_ANCHOR);}
 @Override protected boolean condition(MinecraftClient c){return c.world.getRegistryKey() == net.minecraft.world.World.NETHER && c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
