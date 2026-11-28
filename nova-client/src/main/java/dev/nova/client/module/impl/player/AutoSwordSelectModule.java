package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
public final class AutoSwordSelectModule extends ContextualHotbarSelectModule {
 public AutoSwordSelectModule(){super("Auto Sword Select","Selects a sword when aiming at a living target.",net.minecraft.item.Items.DIAMOND_SWORD);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof EntityHitResult h && h.getEntity() instanceof LivingEntity e && e!=c.player && e.isAlive();}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.currentScreen!=null||!condition(c))return;for(int i=0;i<9;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getItem() instanceof SwordItem){c.player.getInventory().selectedSlot=i;return;}}}
}