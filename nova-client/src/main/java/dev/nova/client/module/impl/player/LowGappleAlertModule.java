package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class LowGappleAlertModule extends StatusAlertModule {
 public LowGappleAlertModule(){super("Low Gapple Alert","Warns when your golden apple supply is low.","Golden apples are running low.",2,0,16,1);}
 @Override protected boolean isTriggered(MinecraftClient c){return count(c,Items.GOLDEN_APPLE)<=threshold.get();}
}
