package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import dev.nova.client.setting.NumberSetting; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import net.minecraft.util.Hand; import org.lwjgl.glfw.GLFW;
/** Emergency pearl when falling rapidly, with a long cooldown to prevent repeated throws. */
public final class AutoPearlFallModule extends Module {
 private final NumberSetting fallSpeed=addSetting(new NumberSetting("Fall Speed","Trigger when vertical velocity is at or below this value.",-0.8,-3.0,-0.2,0.1)); private int cooldown;
 public AutoPearlFallModule(){super("Pearl Fall Rescue","Throws a hotbar ender pearl during a fast fall.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null)return;if(cooldown>0){cooldown--;return;}if(c.player.isOnGround()||c.player.getVelocity().y>fallSpeed.get())return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)){int old=c.player.getInventory().selectedSlot;c.player.getInventory().selectedSlot=i;c.interactionManager.interactItem(c.player,Hand.MAIN_HAND);c.player.getInventory().selectedSlot=old;cooldown=100;return;}}
 @Override public void onDisable(){cooldown=0;}
}