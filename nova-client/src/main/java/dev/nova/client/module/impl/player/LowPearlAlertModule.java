package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class LowPearlAlertModule extends StatusAlertModule {
 public LowPearlAlertModule(){super("Low Pearl Alert","Warns when your ender pearl supply is low.","Ender pearls are running low.",2,0,16,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return count(c,Items.ENDER_PEARL)<=threshold.get();}
}
