package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.AxeItem;
import net.minecraft.util.hit.EntityHitResult;
public final class AutoAxeSelectModule extends ContextualHotbarSelectModule {
 public AutoAxeSelectModule(){super("Auto Axe Select","Selects an axe when aiming at a player holding a shield.",net.minecraft.item.Items.DIAMOND_AXE);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof EntityHitResult h && h.getEntity() instanceof PlayerEntity p && p!=c.player && p.isBlocking();}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.currentScreen!=null||!condition(c))return;for(int i=0;i<9;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.getItem() instanceof AxeItem){c.player.getInventory().selectedSlot=i;return;}}}
}