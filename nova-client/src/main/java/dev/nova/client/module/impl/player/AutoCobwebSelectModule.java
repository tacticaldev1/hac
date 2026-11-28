package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
public final class AutoCobwebSelectModule extends ContextualHotbarSelectModule {
 public AutoCobwebSelectModule(){super("Auto Cobweb Select","Selects cobweb when aiming at a nearby opponent.",Items.COBWEB);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof EntityHitResult h && h.getEntity() instanceof PlayerEntity p && p!=c.player && !p.isSpectator() && c.player.distanceTo(p)<=5.0;}
}