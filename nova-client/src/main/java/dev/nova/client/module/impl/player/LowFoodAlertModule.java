package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
public final class LowFoodAlertModule extends StatusAlertModule {
 public LowFoodAlertModule(){super("Low Food Alert","Warns when hunger becomes low.","Hunger is low.",6,1,20,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return c.player.getHungerManager().getFoodLevel()<=threshold.get();}
}
