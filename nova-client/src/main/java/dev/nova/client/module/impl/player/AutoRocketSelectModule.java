package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class AutoRocketSelectModule extends ContextualHotbarSelectModule {
 public AutoRocketSelectModule(){super("Auto Rocket Select","Selects a firework while elytra-flying at low speed.",Items.FIREWORK_ROCKET);}
 @Override protected boolean condition(MinecraftClient c){return c.player.isFallFlying() && c.player.getVelocity().horizontalLength()<0.35;}
}