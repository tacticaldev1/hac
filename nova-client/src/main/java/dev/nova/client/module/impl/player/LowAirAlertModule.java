package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
public final class LowAirAlertModule extends StatusAlertModule {
 public LowAirAlertModule(){super("Low Air Alert","Warns before the underwater air supply runs out.","Air supply is running low.",60,1,300,5);}
 @Override protected boolean isTriggered(MinecraftClient c){return c.player.getAir()<=threshold.get();}
}
