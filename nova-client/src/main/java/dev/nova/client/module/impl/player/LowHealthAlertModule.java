package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
public final class LowHealthAlertModule extends StatusAlertModule {
 public LowHealthAlertModule(){super("Low Health Alert","Warns once when health falls below a threshold.","Health is critical.",8,2,20,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return c.player.getHealth()<=threshold.get();}
}
