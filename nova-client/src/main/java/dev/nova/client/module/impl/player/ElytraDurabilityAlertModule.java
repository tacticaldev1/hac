package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class ElytraDurabilityAlertModule extends StatusAlertModule {
 public ElytraDurabilityAlertModule(){super("Elytra Durability Alert","Warns when equipped elytra durability is low.","Elytra durability is low.",20,1,100,1);}
 @Override protected boolean isTriggered(MinecraftClient c){var s=c.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);return s.isOf(Items.ELYTRA)&&s.isDamageable()&&100.0*(s.getMaxDamage()-s.getDamage())/s.getMaxDamage()<=threshold.get();}
}
