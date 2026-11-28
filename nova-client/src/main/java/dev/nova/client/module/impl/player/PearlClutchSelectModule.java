package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class PearlClutchSelectModule extends ContextualHotbarSelectModule {
 public PearlClutchSelectModule(){super("Pearl Clutch Select","Selects an ender pearl during a fast fall; use remains manual.",Items.ENDER_PEARL);}
 @Override protected boolean condition(MinecraftClient c){return c.player.getVelocity().y < -0.65 && !c.player.isOnGround();}
}
