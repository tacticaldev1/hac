package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class LowCrystalAlertModule extends StatusAlertModule {
 public LowCrystalAlertModule(){super("Low Crystal Alert","Warns when your end crystal supply is low.","End crystals are running low.",4,0,32,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return count(c,Items.END_CRYSTAL)<=threshold.get();}
}
