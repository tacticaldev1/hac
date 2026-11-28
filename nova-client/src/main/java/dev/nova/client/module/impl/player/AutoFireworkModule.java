package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import dev.nova.client.setting.NumberSetting; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import net.minecraft.util.Hand; import org.lwjgl.glfw.GLFW;
/** Uses a firework rocket while elytra-flying when forward flight speed drops below threshold. */
public final class AutoFireworkModule extends Module {
 private final NumberSetting speed=addSetting(new NumberSetting("Minimum Speed","Use a rocket below this horizontal speed.",0.65,0.1,2.0,0.05)); private int cooldown;
 public AutoFireworkModule(){super("Auto Firework","Boosts elytra flight with a hotbar rocket when speed is low.",Category.MOVEMENT,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.interactionManager==null||c.currentScreen!=null)return;if(cooldown>0){cooldown--;return;}if(!c.player.isFallFlying())return;var v=c.player.getVelocity();if(Math.sqrt(v.x*v.x+v.z*v.z)>speed.get())return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.FIREWORK_ROCKET)){int old=c.player.getInventory().selectedSlot;c.player.getInventory().selectedSlot=i;c.interactionManager.interactItem(c.player,Hand.MAIN_HAND);c.player.getInventory().selectedSlot=old;cooldown=30;return;}}
 @Override public void onDisable(){cooldown=0;}
}