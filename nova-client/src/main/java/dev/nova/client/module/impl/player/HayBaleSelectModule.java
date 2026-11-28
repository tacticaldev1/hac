package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class HayBaleSelectModule extends ContextualHotbarSelectModule {
 public HayBaleSelectModule(){super("Hay Bale Select","Selects a hay bale during a fast fall for a manual clutch.",Items.HAY_BLOCK);}
 @Override protected boolean condition(MinecraftClient c){return c.player.getVelocity().y < -0.65 && !c.player.isOnGround();}
}
