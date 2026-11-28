package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
public final class LowDurabilityAlertModule extends StatusAlertModule {
 public LowDurabilityAlertModule(){super("Low Durability Alert","Warns when the held item's remaining durability is low.","Held item durability is low.",15,1,100,1);}
 @Override protected boolean isTriggered(MinecraftClient c){ItemStack s=c.player.getMainHandStack();return s.isDamageable()&&100.0*(s.getMaxDamage()-s.getDamage())/s.getMaxDamage()<=threshold.get();}
}
