package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class FireResistancePotionSelectModule extends ContextualHotbarSelectModule {
 public FireResistancePotionSelectModule(){super("Fire Resistance Potion Select","Selects a potion while burning or in lava; use remains manual.",Items.POTION);}
 @Override protected boolean condition(MinecraftClient c){return c.player.isOnFire() || c.player.isInLava();}
}
