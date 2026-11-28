package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
public final class AutoPearlSelectModule extends ContextualHotbarSelectModule {
 public AutoPearlSelectModule(){super("Auto Pearl Select","Selects an ender pearl when a nearby player is targeted and health is low.",Items.ENDER_PEARL);}
 @Override protected boolean condition(MinecraftClient c){return c.player.getHealth()<=8.0f && c.crosshairTarget instanceof EntityHitResult h && h.getEntity() instanceof PlayerEntity p && p!=c.player && c.player.distanceTo(p)<=12.0;}
}