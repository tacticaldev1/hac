package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class LowRocketAlertModule extends StatusAlertModule {
 public LowRocketAlertModule(){super("Low Rocket Alert","Warns when your firework rocket supply is low.","Firework rockets are running low.",8,0,64,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return count(c,Items.FIREWORK_ROCKET)<=threshold.get();}
}
