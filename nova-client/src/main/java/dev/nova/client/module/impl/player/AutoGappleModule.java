package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import dev.nova.client.setting.NumberSetting; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import net.minecraft.util.Hand; import org.lwjgl.glfw.GLFW;
/** Uses a golden apple from the hotbar below a configurable health threshold. */
public final class AutoGappleModule extends Module {
 private final NumberSetting health=addSetting(new NumberSetting("Health","Use at or below this health.",10,2,18,1)); private final NumberSetting delay=addSetting(new NumberSetting("Cooldown Ticks","Delay after use.",60,20,200,5)); private int wait;
 public AutoGappleModule(){super("Auto Gapple","Automatically eats a golden apple when health is low.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null)return;if(wait>0){wait--;return;}if(c.player.getHealth()>health.get()||c.player.isUsingItem())return;int slot=-1;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.GOLDEN_APPLE)){slot=i;break;}if(slot<0)return;int prev=c.player.getInventory().selectedSlot;c.player.getInventory().selectedSlot=slot;c.interactionManager.interactItem(c.player,Hand.MAIN_HAND);c.player.getInventory().selectedSlot=prev;wait=delay.get().intValue();}
 @Override public void onDisable(){wait=0;}
}