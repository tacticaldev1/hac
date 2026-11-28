package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class WindChargeClutchSelectModule extends ContextualHotbarSelectModule {
 public WindChargeClutchSelectModule(){super("Wind Charge Clutch","Selects a wind charge during a fast fall; use remains manual.",Items.WIND_CHARGE);}
 @Override protected boolean condition(MinecraftClient c){return c.player.getVelocity().y < -0.65 && !c.player.isOnGround();}
}
