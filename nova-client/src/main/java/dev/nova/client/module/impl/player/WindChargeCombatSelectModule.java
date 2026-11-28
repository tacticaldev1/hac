package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class WindChargeCombatSelectModule extends ContextualHotbarSelectModule {
 public WindChargeCombatSelectModule(){super("Wind Charge Combat","Selects a wind charge while aiming at a living target.",Items.WIND_CHARGE);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult h && h.getEntity() instanceof net.minecraft.entity.LivingEntity;}
}
